package com.onlinestore.model.shared;

/**
 * Whole-number rating from {@value #MIN} to {@value #MAX} (BR-21). Immutable.
 *
 * @param value the rating
 */
public record Rating(int value) {

    public static final int MIN = 1;
    public static final int MAX = 5;

    /** Validates the range. */
    public Rating {
        if (!isValid(value)) {
            throw new ValidationException("rating", "must be between " + MIN + " and " + MAX);
        }
    }

    public static Rating of(int value) {
        return new Rating(value);
    }

    public static boolean isValid(int value) {
        return value >= MIN && value <= MAX;
    }
}
