package com.onlinestore.service.dto;

import com.onlinestore.model.ordering.Payment;
import com.onlinestore.model.ordering.PaymentStatus;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.time.Instant;

/**
 * Payment as shown to the administrator with the sensitive gateway reference hidden.
 *
 * @param paymentId       payment identifier
 * @param status          result of the attempt
 * @param amount          amount of the attempt
 * @param maskedReference gateway reference with all but the last characters hidden
 * @param recordedAt      recording time
 */
public record PaymentView(Id<Payment> paymentId, PaymentStatus status, Money amount,
                          String maskedReference, Instant recordedAt) {

    private static final int VISIBLE_CHARACTERS = 4;
    private static final String MASK = "****";

    /**
     * Builds the masked view of a payment.
     *
     * @param payment the payment
     * @return the view
     */
    public static PaymentView masked(Payment payment) {
        String reference = payment.getGatewayReference();
        String tail = reference.length() <= VISIBLE_CHARACTERS ? ""
                : reference.substring(reference.length() - VISIBLE_CHARACTERS);
        return new PaymentView(payment.getId(), payment.getStatus(), payment.getAmount(),
                MASK + tail, payment.getRecordedAt());
    }
}
