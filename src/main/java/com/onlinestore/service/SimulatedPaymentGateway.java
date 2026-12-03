package com.onlinestore.service;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.service.dto.GatewayNotification;
import com.onlinestore.service.dto.GatewayStatus;
import com.onlinestore.service.dto.PaymentInstruction;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Gateway simulator used to run the confirmed, declined and amount-mismatch scenarios without
 * a real gateway.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final String REFERENCE_PREFIX = "GW-";
    private static final int REFERENCE_LENGTH = 8;

    private final Map<String, PaymentInstruction> issued = new LinkedHashMap<>();

    @Override
    public PaymentInstruction initiate(Id<Order> orderId, Money amount) {
        String reference = REFERENCE_PREFIX + UUID.randomUUID().toString()
                .replace("-", "").substring(0, REFERENCE_LENGTH).toUpperCase(Locale.ROOT);
        PaymentInstruction instruction = new PaymentInstruction(orderId, amount, reference);
        issued.put(reference, instruction);
        return instruction;
    }

    /**
     * Produces the message the gateway would send back.
     *
     * @param gatewayReference reference returned by {@link #initiate}
     * @param status           confirmed or declined
     * @param paidAmount       amount the customer paid
     * @return the gateway notification
     * @throws NotFoundException if the reference was never issued
     */
    public GatewayNotification simulateNotification(String gatewayReference,
                                                    GatewayStatus status, Money paidAmount) {
        PaymentInstruction instruction = issued.get(gatewayReference);
        if (instruction == null) {
            throw new NotFoundException("GatewayReference", gatewayReference);
        }
        return new GatewayNotification(instruction.orderId(), gatewayReference, paidAmount,
                status);
    }
}
