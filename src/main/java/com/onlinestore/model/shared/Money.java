package com.onlinestore.model.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Non-negative amount of money in one currency (BR-18). Immutable; all arithmetic is currency
 * safe and the amount is normalised to the currency's number of fraction digits.
 *
 * @param amount   non-negative amount
 * @param currency the currency of the amount
 */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

    /** Validates and normalises the amount. */
    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.signum() < 0) {
            throw new ValidationException("amount", "must not be negative");
        }
        amount = amount.setScale(Math.max(0, currency.getDefaultFractionDigits()),
                RoundingMode.HALF_UP);
    }

    /**
     * Creates a monetary value.
     *
     * @param amount   non-negative amount
     * @param currency currency
     * @return the value
     */
    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }

    /**
     * Creates zero in the given currency.
     *
     * @param currency currency
     * @return zero
     */
    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    /**
     * Adds another amount of the same currency.
     *
     * @param other amount to add
     * @return the sum
     */
    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    /**
     * Subtracts another amount of the same currency.
     *
     * @param other amount to subtract
     * @return the difference
     * @throws ValidationException if the result would be negative
     */
    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    /**
     * Multiplies by a non-negative whole factor.
     *
     * @param factor multiplier
     * @return the product
     */
    public Money times(int factor) {
        if (factor < 0) {
            throw new ValidationException("factor", "must not be negative");
        }
        return new Money(amount.multiply(BigDecimal.valueOf(factor)), currency);
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    /**
     * Compares strictly.
     *
     * @param other the other amount
     * @return true if this amount is larger
     */
    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return amount.compareTo(other.amount);
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new ValidationException("currency", "amounts use different currencies");
        }
    }
}
