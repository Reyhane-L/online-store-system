package com.onlinestore.service;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.service.dto.PaymentInstruction;

/** External payment gateway actor. */
public interface PaymentGateway {

    /**
     * Starts a payment attempt for an order; the amount is fixed by the system (BR-38).
     *
     * @param orderId order to pay
     * @param amount  amount the customer has to pay
     * @return what the customer pays at the gateway
     */
    PaymentInstruction initiate(Id<Order> orderId, Money amount);
}
