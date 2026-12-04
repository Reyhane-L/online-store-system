package com.onlinestore.repository.memory;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.review.Review;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.ReviewRepository;
import java.util.ArrayList;
import java.util.List;

/** Keeps product reviews in process memory. */
public class InMemoryReviewRepository implements ReviewRepository {

    private final List<Review> entries = new ArrayList<>();

    @Override
    public void add(Review review) {
        entries.add(review);
    }

    @Override
    public List<Review> findByProduct(Id<Product> productId) {
        return entries.stream().filter(review -> review.getProductId().equals(productId))
                .toList();
    }
}
