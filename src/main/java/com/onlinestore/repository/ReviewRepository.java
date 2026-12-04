package com.onlinestore.repository;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.review.Review;
import com.onlinestore.model.shared.Id;
import java.util.List;

/** Storage port for product reviews. */
public interface ReviewRepository {

    /** Appends a review. */
    void add(Review review);

    /** Returns the reviews of a product, oldest first. */
    List<Review> findByProduct(Id<Product> productId);
}
