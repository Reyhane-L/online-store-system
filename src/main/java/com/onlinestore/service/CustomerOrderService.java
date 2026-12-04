package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.OrderRepository;
import com.onlinestore.service.dto.OrderDetails;
import com.onlinestore.service.dto.OrderSummary;
import java.util.Comparator;
import java.util.List;

/** The customer's own order history and details (DS-34, DS-35). */
public class CustomerOrderService {

    private final OrderRepository orders;
    private final AccessPolicy access;

    /**
     * Creates the service.
     *
     * @param orders Order storage
     * @param access   access checks
     */
    public CustomerOrderService(OrderRepository orders, AccessPolicy access) {
        this.orders = orders;
        this.access = access;
    }

    /**
     * Lists the customer's orders, newest first (BR-40).
     *
     * @param actorId customer
     * @return order summaries
     */
    public List<OrderSummary> listMyOrders(Id<Account> actorId) {
        access.requireCustomer(actorId);
        return orders.findAll().stream()
                .filter(order -> order.isOwnedBy(actorId))
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .map(OrderSummary::from).toList();
    }

    /**
     * Shows one of the customer's own orders (BR-40, BR-41).
     *
     * @param actorId customer
     * @param orderId order identifier
     * @return the order details
     * @throws com.onlinestore.model.shared.AccessDeniedException if the order is someone else's
     */
    public OrderDetails viewMyOrder(Id<Account> actorId, Id<Order> orderId) {
        access.requireCustomer(actorId);
        Order order = orders.require(orderId);
        access.requireOwner(actorId, order.getOwnerId());
        return OrderDetails.forCustomer(order);
    }
}
