package com.onlinestore.service.dto;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;

/**
 * What the customer pays at the gateway. The amount is fixed by the system (BR-38).
 *
 * @param orderId          order being paid
 * @param amount           amount to pay
 * @param gatewayReference gateway reference of this payment attempt
 */
public record PaymentInstruction(Id<Order> orderId, Money amount, String gatewayReference) {
}
