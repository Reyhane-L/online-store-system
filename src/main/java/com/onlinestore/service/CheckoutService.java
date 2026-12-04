package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.address.Address;
import com.onlinestore.model.address.AddressBook;
import com.onlinestore.model.cart.Cart;
import com.onlinestore.model.cart.EmptyCartException;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderItem;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.repository.AddressBookRepository;
import com.onlinestore.repository.CartRepository;
import com.onlinestore.repository.OrderRepository;
import com.onlinestore.repository.ProductRepository;
import com.onlinestore.service.dto.AddressView;
import com.onlinestore.service.dto.CheckoutDraft;
import com.onlinestore.service.dto.OrderDetails;
import java.time.Clock;
import java.util.List;

/** Starting a checkout and choosing the shipping address (DS-27 to DS-29). */
public class CheckoutService {

    private final CartRepository carts;
    private final ProductRepository products;
    private final OrderRepository orders;
    private final AddressBookRepository addressBooks;
    private final AccessPolicy access;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param carts Cart storage
     * @param products Product storage
     * @param orders Order storage
     * @param addressBooks AddressBook storage
     * @param access   access checks
     * @param clock    time source
     */
    public CheckoutService(CartRepository carts, ProductRepository products,
        OrderRepository orders, AddressBookRepository addressBooks, AccessPolicy access,
        Clock clock) {
        this.carts = carts;
        this.products = products;
        this.orders = orders;
        this.addressBooks = addressBooks;
        this.access = access;
        this.clock = clock;
    }

    /**
     * Turns the cart into an unpaid order (BR-31, BR-32, BR-34). The cart itself stays
     * unchanged (Q10 / Q11).
     *
     * @param actorId customer
     * @return the new order and the addresses to choose from
     * @throws EmptyCartException if the cart is empty
     * @throws com.onlinestore.model.cart.UnavailableProductException if a product is gone
     */
    public CheckoutDraft startCheckout(Id<Account> actorId) {
        access.requireCustomer(actorId);
        Cart cart = carts.findByOwner(actorId).orElseThrow(EmptyCartException::new);
        cart.ensureReadyForCheckout(products::require);
        List<OrderItem> items = cart.getItems().stream().map(item -> {
            Product product = products.require(item.getProductId());
            return OrderItem.of(product.getId(), product.getName(), product.getPrice(),
                    item.getQuantity());
        }).toList();
        Order order = Order.create(Id.newId(), actorId, items, clock.instant());
        orders.save(order);
        return new CheckoutDraft(order.getId(), listShippingAddresses(actorId));
    }

    /**
     * Lists the addresses the customer can ship to.
     *
     * @param actorId customer
     * @return address views, possibly empty
     */
    public List<AddressView> listShippingAddresses(Id<Account> actorId) {
        access.requireCustomer(actorId);
        return addressBooks.findByOwner(actorId)
                .map(book -> book.getAddresses().stream().map(AddressView::from).toList())
                .orElse(List.of());
    }

    /**
     * Attaches one of the customer's own addresses to an unpaid order (BR-16).
     *
     * @param actorId   customer
     * @param orderId   order to ship
     * @param addressId chosen address
     * @return the updated order details
     * @throws NotFoundException if the address is not in the customer's address book
     */
    public OrderDetails selectShippingAddress(Id<Account> actorId, Id<Order> orderId,
                                              Id<Address> addressId) {
        access.requireCustomer(actorId);
        Order order = orders.require(orderId);
        access.requireOwner(actorId, order.getOwnerId());
        AddressBook book = addressBooks.findByOwner(actorId).orElseThrow(
                () -> new NotFoundException("Address", addressId.toString()));
        order.attachShippingAddress(book.requireAddress(addressId).getDetails());
        orders.save(order);
        return OrderDetails.forCustomer(order);
    }
}
