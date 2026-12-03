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
import com.onlinestore.service.dto.AddressView;
import com.onlinestore.service.dto.CheckoutDraft;
import com.onlinestore.service.dto.OrderDetails;
import java.time.Clock;
import java.util.List;

/** Starting a checkout and choosing the shipping address (DS-27 to DS-29). */
public class CheckoutService {

    private final InMemoryDatabase database;
    private final AccessPolicy access;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param database storage
     * @param access   access checks
     * @param clock    time source
     */
    public CheckoutService(InMemoryDatabase database, AccessPolicy access, Clock clock) {
        this.database = database;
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
        Cart cart = database.carts().get(actorId);
        if (cart == null) {
            throw new EmptyCartException();
        }
        cart.ensureReadyForCheckout(database::requireProduct);
        List<OrderItem> items = cart.getItems().stream().map(item -> {
            Product product = database.requireProduct(item.getProductId());
            return OrderItem.of(product.getId(), product.getName(), product.getPrice(),
                    item.getQuantity());
        }).toList();
        Order order = Order.create(Id.newId(), actorId, items, clock.instant());
        database.orders().put(order.getId(), order);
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
        AddressBook book = database.addressBooks().get(actorId);
        return book == null ? List.of()
                : book.getAddresses().stream().map(AddressView::from).toList();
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
        Order order = database.requireOrder(orderId);
        access.requireOwner(actorId, order.getOwnerId());
        AddressBook book = database.addressBooks().get(actorId);
        if (book == null) {
            throw new NotFoundException("Address", addressId.toString());
        }
        order.attachShippingAddress(book.requireAddress(addressId).getDetails());
        return OrderDetails.forCustomer(order);
    }
}
