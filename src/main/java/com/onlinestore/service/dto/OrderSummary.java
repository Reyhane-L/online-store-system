package com.onlinestore.service.dto;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.time.Instant;
import java.util.Optional;

/**
 * Row of an order list.
 *
 * @param orderId     order identifier
 * @param createdAt   creation time
 * @param status      payment status
 * @param finalAmount final amount once known
 * @param itemCount   number of rows
 */
public record OrderSummary(Id<Order> orderId, Instant createdAt, OrderStatus status,
                           Optional<Money> finalAmount, int itemCount) {

    /**
     * Builds the summary of an order.
     *
     * @param order the order
     * @return the summary
     */
    public static OrderSummary from(Order order) {
        return new OrderSummary(order.getId(), order.getCreatedAt(), order.getStatus(),
                order.getFinalAmount(), order.getItems().size());
    }
}
