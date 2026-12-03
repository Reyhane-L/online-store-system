package com.onlinestore.service.dto;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;

/**
 * Message sent back by the payment gateway (confirmation, decline and the paid amount).
 *
 * @param orderId          order concerned
 * @param gatewayReference gateway reference
 * @param reportedAmount   amount the customer actually paid
 * @param status           result of the payment
 */
public record GatewayNotification(Id<Order> orderId, String gatewayReference,
                                  Money reportedAmount, GatewayStatus status) {
}
