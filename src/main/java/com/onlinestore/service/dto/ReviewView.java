package com.onlinestore.service.dto;

import com.onlinestore.model.review.Review;
import com.onlinestore.model.review.ReviewText;
import com.onlinestore.model.shared.Id;
import java.time.Instant;
import java.util.Optional;

/**
 * Review as shown to readers; contains no personal data of the author (BR-48).
 *
 * @param reviewId  review identifier
 * @param text      optional text
 * @param rating    rating from 1 to 5
 * @param createdAt publication time
 */
public record ReviewView(Id<Review> reviewId, Optional<String> text, int rating,
                         Instant createdAt) {

    /**
     * Builds the view of a review.
     *
     * @param review the review
     * @return the view
     */
    public static ReviewView from(Review review) {
        return new ReviewView(review.getId(), review.getText().map(ReviewText::value),
                review.getRating().value(), review.getCreatedAt());
    }
}
