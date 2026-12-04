package com.onlinestore.service;

import com.onlinestore.model.shared.Money;
import com.onlinestore.service.dto.GatewayNotification;
import com.onlinestore.service.dto.GatewayStatus;

/** Plays the gateway's side of a payment, for running the store without a real gateway. */
public interface GatewaySimulator {

    /**
     * Produces the message the gateway would send back.
     *
     * @param gatewayReference reference of a started payment
     * @param status           confirmed or declined
     * @param paidAmount       amount the customer paid
     * @return the gateway notification
     * @throws com.onlinestore.model.shared.NotFoundException if the reference is unknown
     */
    GatewayNotification simulateNotification(String gatewayReference, GatewayStatus status,
                                             Money paidAmount);
}
