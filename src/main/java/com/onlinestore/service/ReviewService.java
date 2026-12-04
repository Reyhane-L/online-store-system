package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.review.PurchaseRequiredException;
import com.onlinestore.model.review.Review;
import com.onlinestore.model.review.ReviewText;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Rating;
import com.onlinestore.repository.OrderRepository;
import com.onlinestore.repository.ProductRepository;
import com.onlinestore.repository.ReviewRepository;
import com.onlinestore.service.dto.ReviewView;
import java.time.Clock;
import java.util.List;

/** Writing and reading reviews (DS-38 to DS-41). */
public class ReviewService {

    private final ProductRepository products;
    private final ReviewRepository reviews;
    private final OrderRepository orders;
    private final AccessPolicy access;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param products Product storage
     * @param reviews Review storage
     * @param orders Order storage
     * @param access   access checks
     * @param clock    time source
     */
    public ReviewService(ProductRepository products, ReviewRepository reviews,
        OrderRepository orders, AccessPolicy access, Clock clock) {
        this.products = products;
        this.reviews = reviews;
        this.orders = orders;
        this.access = access;
        this.clock = clock;
    }

    /**
     * Publishes a review and updates the product's average rating (BR-21, BR-45 to BR-47).
     * A purchase means a paid order that contains the product.
     *
     * @param actorId   customer
     * @param productId reviewed product
     * @param text      optional text, null or blank for none
     * @param rating    rating from 1 to 5
     * @return the published review
     * @throws PurchaseRequiredException if the customer has not bought the product
     */
    public ReviewView submitReview(Id<Account> actorId, Id<Product> productId, String text,
                                   int rating) {
        access.requireCustomer(actorId);
        Product product = products.require(productId);
        Rating score = Rating.of(rating);
        ReviewText reviewText = text == null || text.isBlank() ? null : ReviewText.of(text);
        if (!hasPurchased(actorId, productId)) {
            throw new PurchaseRequiredException(productId);
        }
        Review review = Review.publish(Id.newId(), productId, actorId, reviewText, score,
                clock.instant());
        reviews.add(review);
        product.registerRating(score);
        products.save(product);
        return ReviewView.from(review);
    }

    /**
     * Lists the reviews of a product without author data (BR-48).
     *
     * @param productId product identifier
     * @return review views
     */
    public List<ReviewView> listReviews(Id<Product> productId) {
        products.require(productId);
        return reviews.findByProduct(productId).stream()
                .map(ReviewView::from).toList();
    }

    private boolean hasPurchased(Id<Account> actorId, Id<Product> productId) {
        return orders.findAll().stream().anyMatch(order -> order.isOwnedBy(actorId)
                && order.isPaid() && order.containsProduct(productId));
    }
}
