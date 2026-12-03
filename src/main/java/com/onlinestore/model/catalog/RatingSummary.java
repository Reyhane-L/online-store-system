package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Rating;
import com.onlinestore.model.shared.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Sum and count of the ratings of a product, so that the average is exact (BR-47). Replaced
 * (never mutated) when a new rating arrives.
 *
 * @param totalPoints sum of all ratings
 * @param count       number of ratings
 */
public record RatingSummary(int totalPoints, int count) {

    private static final int AVERAGE_SCALE = 2;

    /** Validates the counters. */
    public RatingSummary {
        if (totalPoints < 0 || count < 0) {
            throw new ValidationException("ratingSummary", "must not be negative");
        }
    }

    public static RatingSummary empty() {
        return new RatingSummary(0, 0);
    }

    /**
     * Returns a summary that includes one more rating.
     *
     * @param rating the new rating
     * @return the new summary
     */
    public RatingSummary withRating(Rating rating) {
        return new RatingSummary(totalPoints + rating.value(), count + 1);
    }

    /**
     * Computes the average rating.
     *
     * @return the average with two decimals, or zero when nobody rated yet
     */
    public BigDecimal average() {
        if (count == 0) {
            return BigDecimal.ZERO.setScale(AVERAGE_SCALE);
        }
        return BigDecimal.valueOf(totalPoints)
                .divide(BigDecimal.valueOf(count), AVERAGE_SCALE, RoundingMode.HALF_UP);
    }

    public boolean hasRatings() {
        return count > 0;
    }
}
