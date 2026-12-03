package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.Quantity;

/** A stock change would make the stock negative (negative stock notice). */
public class NegativeStockException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final transient Quantity current;
    private final int requestedDelta;

    /**
     * Creates the exception.
     *
     * @param current        stock before the change
     * @param requestedDelta the rejected signed change
     */
    public NegativeStockException(Quantity current, int requestedDelta) {
        super("NEGATIVE_STOCK", "Stock " + current.value() + " cannot change by "
                + requestedDelta);
        this.current = current;
        this.requestedDelta = requestedDelta;
    }

    public Quantity getCurrent() {
        return current;
    }

    public int getRequestedDelta() {
        return requestedDelta;
    }
}
