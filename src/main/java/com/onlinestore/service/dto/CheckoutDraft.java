package com.onlinestore.service.dto;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import java.util.List;

/**
 * Result of starting a checkout: the new unpaid order and the addresses to choose from.
 *
 * @param orderId   created unpaid order
 * @param addresses addresses of the customer
 */
public record CheckoutDraft(Id<Order> orderId, List<AddressView> addresses) {
}
