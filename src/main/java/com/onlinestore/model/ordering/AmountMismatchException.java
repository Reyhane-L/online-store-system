package com.onlinestore.model.ordering;

import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.Money;

/** The paid amount differs from the final order amount (amount mismatch notice, BR-35). */
public class AmountMismatchException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final transient Money expected;
    private final transient Money reported;

    /**
     * Creates the exception.
     *
     * @param expected final amount of the order
     * @param reported amount reported by the gateway
     */
    public AmountMismatchException(Money expected, Money reported) {
        super("AMOUNT_MISMATCH", "Expected " + expected.amount() + " but gateway reported "
                + reported.amount());
        this.expected = expected;
        this.reported = reported;
    }

    public Money getExpected() {
        return expected;
    }

    public Money getReported() {
        return reported;
    }
}
