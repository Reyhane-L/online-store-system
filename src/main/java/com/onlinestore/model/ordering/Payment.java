package com.onlinestore.model.ordering;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.time.Instant;
import java.util.Objects;

/**
 * One payment attempt of an order. A retry creates a new payment. Only {@link Order} creates
 * payments.
 */
public class Payment {

    private final Id<Payment> id;
    private final Money amount;
    private final PaymentStatus status;
    private final String gatewayReference;
    private final Instant recordedAt;

    private Payment(Id<Payment> id, Money amount, PaymentStatus status,
                    String gatewayReference, Instant recordedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.status = Objects.requireNonNull(status, "status");
        this.gatewayReference = Objects.requireNonNull(gatewayReference, "gatewayReference");
        this.recordedAt = Objects.requireNonNull(recordedAt, "recordedAt");
    }

    static Payment confirmed(Id<Payment> id, Money amount, String gatewayReference,
                             Instant recordedAt) {
        return new Payment(id, amount, PaymentStatus.CONFIRMED, gatewayReference, recordedAt);
    }

    static Payment failed(Id<Payment> id, Money amount, String gatewayReference,
                          Instant recordedAt) {
        return new Payment(id, amount, PaymentStatus.FAILED, gatewayReference, recordedAt);
    }

    public boolean isConfirmed() {
        return status == PaymentStatus.CONFIRMED;
    }

    public Id<Payment> getId() {
        return id;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
