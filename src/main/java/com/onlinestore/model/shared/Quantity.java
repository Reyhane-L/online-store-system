package com.onlinestore.model.shared;

/**
 * Non-negative count used for stock levels and item counts (BR-18). Immutable.
 *
 * @param value the count
 */
public record Quantity(int value) {

    /** Validates the count. */
    public Quantity {
        if (value < 0) {
            throw new ValidationException("quantity", "must not be negative");
        }
    }

    public static Quantity of(int value) {
        return new Quantity(value);
    }

    public static Quantity zero() {
        return new Quantity(0);
    }

    /**
     * Adds another quantity.
     *
     * @param other quantity to add
     * @return the sum
     */
    public Quantity plus(Quantity other) {
        long sum = (long) value + other.value;
        if (sum > Integer.MAX_VALUE) {
            throw new ValidationException("quantity", "is too large");
        }
        return new Quantity((int) sum);
    }

    /**
     * Subtracts another quantity.
     *
     * @param other quantity to subtract
     * @return the difference
     * @throws ValidationException if the result would be negative
     */
    public Quantity minus(Quantity other) {
        return new Quantity(value - other.value);
    }

    public boolean isZero() {
        return value == 0;
    }

    public boolean isPositive() {
        return value > 0;
    }

    public boolean isGreaterThan(Quantity other) {
        return value > other.value;
    }

    public boolean isAtLeast(Quantity other) {
        return value >= other.value;
    }
}
