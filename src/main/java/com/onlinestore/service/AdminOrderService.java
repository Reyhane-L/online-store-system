package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.OrderRepository;
import com.onlinestore.service.dto.OrderDetails;
import com.onlinestore.service.dto.OrderSummary;
import java.util.Comparator;
import java.util.List;

/** The administrator's view of all orders (DS-44). */
public class AdminOrderService {

    private final OrderRepository orders;
    private final AccessPolicy access;

    /**
     * Creates the service.
     *
     * @param orders Order storage
     * @param access   access checks
     */
    public AdminOrderService(OrderRepository orders, AccessPolicy access) {
        this.orders = orders;
        this.access = access;
    }

    /**
     * Lists all orders, optionally filtered by status (BR-42).
     *
     * @param adminId administrator
     * @param status  status filter or null for all
     * @return order summaries, newest first
     */
    public List<OrderSummary> listOrders(Id<Account> adminId, OrderStatus status) {
        access.requireAdministrator(adminId);
        return orders.findAll().stream()
                .filter(order -> status == null || order.getStatus() == status)
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .map(OrderSummary::from).toList();
    }

    /**
     * Shows any order with masked payment data.
     *
     * @param adminId administrator
     * @param orderId order identifier
     * @return the order details
     */
    public OrderDetails viewOrder(Id<Account> adminId, Id<Order> orderId) {
        access.requireAdministrator(adminId);
        return OrderDetails.forAdministrator(orders.require(orderId));
    }
}
