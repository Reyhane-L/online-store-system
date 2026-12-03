package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.cart.Cart;
import com.onlinestore.model.cart.CartItem;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.model.shared.Quantity;
import com.onlinestore.service.dto.CartItemView;
import com.onlinestore.service.dto.CartView;
import java.util.Currency;
import java.util.List;

/** Shopping cart scenarios (DS-21 to DS-26). */
public class CartService {

    private final InMemoryDatabase database;
    private final AccessPolicy access;
    private final Currency currency;

    /**
     * Creates the service.
     *
     * @param database storage
     * @param access   access checks
     * @param currency currency of cart totals
     */
    public CartService(InMemoryDatabase database, AccessPolicy access, Currency currency) {
        this.database = database;
        this.access = access;
        this.currency = currency;
    }

    /**
     * Adds a product to the cart (BR-25, BR-26).
     *
     * @param actorId   customer
     * @param productId product to add
     * @param quantity  quantity to add
     * @return the updated cart
     */
    public CartView addToCart(Id<Account> actorId, Id<Product> productId, int quantity) {
        Cart cart = ownCart(actorId);
        Product product = database.requireProduct(productId);
        cart.addProduct(Id.newId(), product, Quantity.of(quantity));
        return toView(cart);
    }

    /**
     * Shows the cart with its calculated total (BR-28, BR-29).
     *
     * @param actorId customer
     * @return the cart
     */
    public CartView viewCart(Id<Account> actorId) {
        return toView(ownCart(actorId));
    }

    /**
     * Changes the quantity of a cart row (BR-25, BR-27).
     *
     * @param actorId  customer
     * @param itemId   row to change
     * @param quantity new quantity
     * @return the updated cart
     */
    public CartView changeItemQuantity(Id<Account> actorId, Id<CartItem> itemId, int quantity) {
        Cart cart = ownCart(actorId);
        CartItem item = cart.findItem(itemId)
                .orElseThrow(() -> new NotFoundException("CartItem", itemId.toString()));
        Product product = database.requireProduct(item.getProductId());
        cart.changeItemQuantity(itemId, product, Quantity.of(quantity));
        return toView(cart);
    }

    /**
     * Removes a row from the cart.
     *
     * @param actorId customer
     * @param itemId  row to remove
     * @return the updated cart
     */
    public CartView removeItem(Id<Account> actorId, Id<CartItem> itemId) {
        Cart cart = ownCart(actorId);
        cart.removeItem(itemId);
        return toView(cart);
    }

    /**
     * Empties the cart (BR-30).
     *
     * @param actorId customer
     * @return the empty cart
     */
    public CartView clearCart(Id<Account> actorId) {
        Cart cart = ownCart(actorId);
        cart.clear();
        return toView(cart);
    }

    private Cart ownCart(Id<Account> actorId) {
        access.requireCustomer(actorId);
        Cart cart = loadOrCreateCart(actorId);
        access.requireOwner(actorId, cart.getOwnerId());
        return cart;
    }

    private Cart loadOrCreateCart(Id<Account> actorId) {
        return database.carts().computeIfAbsent(actorId,
                owner -> Cart.createFor(Id.newId(), owner));
    }

    private CartView toView(Cart cart) {
        List<CartItemView> rows = cart.getItems().stream().map(this::toRow).toList();
        Money total = cart.calculateTotal(database::requireProduct, currency);
        return new CartView(cart.getId(), rows, total, cart.itemCount(), cart.isEmpty());
    }

    private CartItemView toRow(CartItem item) {
        Product product = database.requireProduct(item.getProductId());
        int quantity = item.getQuantity().value();
        return new CartItemView(item.getId(), product.getId(), product.getName(),
                product.getPrice(), quantity, product.getPrice().times(quantity));
    }
}
