package com.onlinestore.model.cart;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.model.shared.Quantity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Shopping cart of one customer (aggregate root). Enforces quantity and stock rules, one row
 * per product and ownership (BR-25 to BR-32). Products are passed in by the caller because the
 * cart refers to them only by identifier.
 *
 * <p>Abstraction function: AF(this) = the rows the customer {@code ownerId} wants to buy.
 *
 * <p>Representation invariant: id, ownerId, items non-null; no two items share a product;
 * every row quantity is at least 1.
 */
public class Cart {

    private final Id<Cart> id;
    private final Id<Account> ownerId;
    private final List<CartItem> items = new ArrayList<>();

    private Cart(Id<Cart> id, Id<Account> ownerId) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
    }

    /**
     * Creates an empty cart.
     *
     * @param id      identity
     * @param ownerId owning account
     * @return the cart
     */
    public static Cart createFor(Id<Cart> id, Id<Account> ownerId) {
        Cart cart = new Cart(id, ownerId);
        cart.checkRep();
        return cart;
    }

    /**
     * Adds a product. If the product is already in the cart its row grows instead of a duplicate
     * row being created (BR-26).
     *
     * <p>MODIFIES: this. EFFECTS: the product's total quantity increases by {@code quantity};
     * nothing changes when an exception is thrown.
     *
     * @param newItemId identity used if a new row is needed
     * @param product   the product
     * @param quantity  quantity to add (at least 1)
     * @return the affected row
     * @throws UnavailableProductException if the product is inactive
     * @throws InsufficientStockException  if the resulting quantity exceeds the stock (BR-25)
     */
    public CartItem addProduct(Id<CartItem> newItemId, Product product, Quantity quantity) {
        requirePurchasable(product);
        CartItem.requirePositive(quantity);
        Optional<CartItem> existing = findItemByProduct(product.getId());
        Quantity wanted = existing.map(item -> item.getQuantity().plus(quantity))
                .orElse(quantity);
        requireStock(product, wanted);
        CartItem result;
        if (existing.isPresent()) {
            result = existing.get();
            result.increaseBy(quantity);
        } else {
            result = CartItem.create(newItemId, product.getId(), quantity);
            items.add(result);
        }
        checkRep();
        return result;
    }

    /**
     * Sets the quantity of a row.
     *
     * @param itemId      row to change
     * @param product     the product of that row
     * @param newQuantity new quantity (at least 1)
     * @return the changed row
     * @throws NotFoundException          if the row does not exist
     * @throws InsufficientStockException if the quantity exceeds the stock
     */
    public CartItem changeItemQuantity(Id<CartItem> itemId, Product product,
                                       Quantity newQuantity) {
        CartItem item = requireItem(itemId);
        CartItem.requirePositive(newQuantity);
        requireStock(product, newQuantity);
        item.changeQuantity(newQuantity);
        checkRep();
        return item;
    }

    /**
     * Removes a row.
     *
     * @param itemId row to remove
     * @throws NotFoundException if the row does not exist
     */
    public void removeItem(Id<CartItem> itemId) {
        items.remove(requireItem(itemId));
        checkRep();
    }

    /** Removes all rows (BR-30). */
    public void clear() {
        items.clear();
        checkRep();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Counts the rows of the cart.
     *
     * @return number of distinct rows
     */
    public int itemCount() {
        return items.size();
    }

    public Optional<CartItem> findItem(Id<CartItem> itemId) {
        return items.stream().filter(item -> item.getId().equals(itemId)).findFirst();
    }

    public Optional<CartItem> findItemByProduct(Id<Product> productId) {
        return items.stream().filter(item -> item.getProductId().equals(productId)).findFirst();
    }

    /**
     * Computes the total from the current prices (BR-28).
     *
     * @param products lookup returning the current product for an identifier
     * @param currency currency of the result
     * @return the total, zero for an empty cart
     */
    public Money calculateTotal(Function<Id<Product>, Product> products, Currency currency) {
        Money total = Money.zero(currency);
        for (CartItem item : items) {
            Money price = products.apply(item.getProductId()).getPrice();
            total = total.plus(price.times(item.getQuantity().value()));
        }
        return total;
    }

    /**
     * Checks that the cart can become an order.
     *
     * @param products lookup returning the current product for an identifier
     * @throws EmptyCartException          if the cart is empty (BR-31)
     * @throws UnavailableProductException if a product is inactive or has too little stock
     *                                     (BR-32)
     */
    public void ensureReadyForCheckout(Function<Id<Product>, Product> products) {
        if (items.isEmpty()) {
            throw new EmptyCartException();
        }
        for (CartItem item : items) {
            Product product = products.apply(item.getProductId());
            if (!product.isPurchasable() || !product.hasStockFor(item.getQuantity())) {
                throw new UnavailableProductException(product.getId());
            }
        }
    }

    public boolean isOwnedBy(Id<Account> accountId) {
        return ownerId.equals(accountId);
    }

    public Id<Cart> getId() {
        return id;
    }

    public Id<Account> getOwnerId() {
        return ownerId;
    }

    /**
     * Returns the rows.
     *
     * @return an unmodifiable snapshot of the list
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    private CartItem requireItem(Id<CartItem> itemId) {
        return findItem(itemId)
                .orElseThrow(() -> new NotFoundException("CartItem", itemId.toString()));
    }

    private static void requirePurchasable(Product product) {
        if (!product.isPurchasable()) {
            throw new UnavailableProductException(product.getId());
        }
    }

    private static void requireStock(Product product, Quantity wanted) {
        if (!product.hasStockFor(wanted)) {
            throw new InsufficientStockException(product.getId(), wanted, product.getStock());
        }
    }

    private void checkRep() {
        assert items.stream().map(CartItem::getProductId).distinct().count() == items.size()
                : "two rows for the same product";
        assert items.stream().allMatch(item -> item.getQuantity().isPositive())
                : "row quantity below one";
    }
}
