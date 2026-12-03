package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.Rating;
import com.onlinestore.model.shared.ValidationException;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * Optional filter criteria combined with "and" (BR-20).
 *
 * @param categoryId    only products of this category
 * @param minPrice      lowest accepted price
 * @param maxPrice      highest accepted price
 * @param brand         required brand (case-insensitive)
 * @param minRating     lowest accepted average rating
 * @param availableOnly only products that are in stock
 */
public record ProductFilter(Optional<Id<Category>> categoryId, Optional<Money> minPrice,
                            Optional<Money> maxPrice, Optional<String> brand,
                            Optional<Rating> minRating, boolean availableOnly) {

    /** Validates the criteria. */
    public ProductFilter {
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(minPrice, "minPrice");
        Objects.requireNonNull(maxPrice, "maxPrice");
        Objects.requireNonNull(brand, "brand");
        Objects.requireNonNull(minRating, "minRating");
        brand = brand.map(String::trim).filter(b -> !b.isEmpty());
        if (minPrice.isPresent() && maxPrice.isPresent()
                && minPrice.get().isGreaterThan(maxPrice.get())) {
            throw new ValidationException("price", "minimum must not exceed maximum");
        }
    }

    /**
     * Creates a filter; every argument except {@code availableOnly} may be null.
     *
     * @param categoryId    category or null
     * @param minPrice      minimum price or null
     * @param maxPrice      maximum price or null
     * @param brand         brand or null
     * @param minRating     minimum rating or null
     * @param availableOnly restrict to products in stock
     * @return the filter
     * @throws ValidationException if the minimum price exceeds the maximum
     */
    public static ProductFilter of(Id<Category> categoryId, Money minPrice, Money maxPrice,
                                   String brand, Rating minRating, boolean availableOnly) {
        return new ProductFilter(Optional.ofNullable(categoryId),
                Optional.ofNullable(minPrice), Optional.ofNullable(maxPrice),
                Optional.ofNullable(brand), Optional.ofNullable(minRating), availableOnly);
    }

    public static ProductFilter none() {
        return of(null, null, null, null, null, false);
    }

    public static ProductFilter byCategory(Id<Category> categoryId) {
        return of(Objects.requireNonNull(categoryId), null, null, null, null, false);
    }

    public boolean isEmpty() {
        return categoryId.isEmpty() && minPrice.isEmpty() && maxPrice.isEmpty()
                && brand.isEmpty() && minRating.isEmpty() && !availableOnly;
    }

    /**
     * Tells whether a product satisfies every criterion.
     *
     * @param product product to test
     * @return true if it is accepted
     */
    public boolean accepts(Product product) {
        return categoryId.map(product::isInCategory).orElse(true)
                && minPrice.map(min -> product.getPrice().compareTo(min) >= 0).orElse(true)
                && maxPrice.map(max -> product.getPrice().compareTo(max) <= 0).orElse(true)
                && brand.map(b -> product.getBrand().map(b::equalsIgnoreCase).orElse(false))
                        .orElse(true)
                && minRating.map(min -> hasAverageAtLeast(product, min)).orElse(true)
                && (!availableOnly || product.isAvailable());
    }

    private static boolean hasAverageAtLeast(Product product, Rating minimum) {
        RatingSummary summary = product.getRatingSummary();
        return summary.hasRatings()
                && summary.average().compareTo(BigDecimal.valueOf(minimum.value())) >= 0;
    }
}
