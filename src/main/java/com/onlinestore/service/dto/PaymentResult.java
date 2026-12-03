package com.onlinestore.service.dto;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.model.shared.Id;

/**
 * Output of processing a gateway message.
 *
 * @param orderId     order concerned
 * @param outcome     paid or failed
 * @param orderStatus status of the order afterwards
 */
public record PaymentResult(Id<Order> orderId, PaymentOutcome outcome,
                            OrderStatus orderStatus) {
}
