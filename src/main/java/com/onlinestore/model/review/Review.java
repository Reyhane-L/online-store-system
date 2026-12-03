package com.onlinestore.model.review;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Rating;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Published review: an optional text and a rating for a purchased product. The purchase check
 * is done by the service before publishing.
 */
public final class Review {

    private final Id<Review> id;
    private final Id<Product> productId;
    private final Id<Account> authorId;
    private final ReviewText text;
    private final Rating rating;
    private final Instant createdAt;

    private Review(Id<Review> id, Id<Product> productId, Id<Account> authorId,
                   ReviewText text, Rating rating, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.productId = Objects.requireNonNull(productId, "productId");
        this.authorId = Objects.requireNonNull(authorId, "authorId");
        this.text = text;
        this.rating = Objects.requireNonNull(rating, "rating");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    /**
     * Publishes a review.
     *
     * @param id        identity
     * @param productId reviewed product
     * @param authorId  author
     * @param text      review text or null
     * @param rating    rating
     * @param createdAt publication time
     * @return the review
     */
    public static Review publish(Id<Review> id, Id<Product> productId, Id<Account> authorId,
                                 ReviewText text, Rating rating, Instant createdAt) {
        return new Review(id, productId, authorId, text, rating, createdAt);
    }

    public Id<Review> getId() {
        return id;
    }

    public Id<Product> getProductId() {
        return productId;
    }

    public Id<Account> getAuthorId() {
        return authorId;
    }

    public Optional<ReviewText> getText() {
        return Optional.ofNullable(text);
    }

    public Rating getRating() {
        return rating;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
