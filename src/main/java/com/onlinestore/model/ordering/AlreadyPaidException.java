package com.onlinestore.model.ordering;

import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.Id;

/** Payment or change attempted on an already paid order (already paid notice, BR-37). */
public class AlreadyPaidException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final transient Id<Order> orderId;

    /**
     * Creates the exception.
     *
     * @param orderId order concerned
     */
    public AlreadyPaidException(Id<Order> orderId) {
        super("ALREADY_PAID", "Order already paid: " + orderId);
        this.orderId = orderId;
    }

    public Id<Order> getOrderId() {
        return orderId;
    }
}
