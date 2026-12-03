package com.onlinestore.service.dto;

import com.onlinestore.model.address.AddressDetails;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.util.List;
import java.util.Optional;

/**
 * Details of an order: items, quantities, amount, address and status (BR-41).
 *
 * @param orderId         order identifier
 * @param status          payment status
 * @param items           rows
 * @param finalAmount     final amount once known
 * @param shippingAddress shipping address snapshot once chosen
 * @param payments        payments (only filled for administrators, with masked data)
 */
public record OrderDetails(Id<Order> orderId, OrderStatus status, List<OrderItemView> items,
                           Optional<Money> finalAmount,
                           Optional<AddressDetails> shippingAddress,
                           List<PaymentView> payments) {

    /**
     * Builds the customer's view of an order (no payment data).
     *
     * @param order the order
     * @return the details
     */
    public static OrderDetails forCustomer(Order order) {
        return build(order, List.of());
    }

    /**
     * Builds the administrator's view of an order (payments with masked references).
     *
     * @param order the order
     * @return the details
     */
    public static OrderDetails forAdministrator(Order order) {
        return build(order, order.getPayments().stream().map(PaymentView::masked).toList());
    }

    private static OrderDetails build(Order order, List<PaymentView> payments) {
        return new OrderDetails(order.getId(), order.getStatus(),
                order.getItems().stream().map(OrderItemView::from).toList(),
                order.getFinalAmount(), order.getShippingAddress(), payments);
    }
}
