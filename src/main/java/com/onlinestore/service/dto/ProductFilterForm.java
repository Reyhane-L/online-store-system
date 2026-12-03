package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.catalog.ProductFilter;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.Rating;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;

/**
 * Raw filter options typed by the customer.
 *
 * @param categoryId    category restriction
 * @param minPrice      minimum price
 * @param maxPrice      maximum price
 * @param brand         brand restriction
 * @param minRating     minimum average rating
 * @param availableOnly only products in stock
 */
public record ProductFilterForm(Optional<Id<Category>> categoryId,
                                Optional<BigDecimal> minPrice, Optional<BigDecimal> maxPrice,
                                Optional<String> brand, Optional<Integer> minRating,
                                boolean availableOnly) {

    /** Validates the parts. */
    public ProductFilterForm {
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(minPrice, "minPrice");
        Objects.requireNonNull(maxPrice, "maxPrice");
        Objects.requireNonNull(brand, "brand");
        Objects.requireNonNull(minRating, "minRating");
    }

    /**
     * Creates a form; every argument except {@code availableOnly} may be null.
     *
     * @param categoryId    category or null
     * @param minPrice      minimum price or null
     * @param maxPrice      maximum price or null
     * @param brand         brand or null
     * @param minRating     minimum rating or null
     * @param availableOnly only products in stock
     * @return the form
     */
    public static ProductFilterForm of(Id<Category> categoryId, BigDecimal minPrice,
                                       BigDecimal maxPrice, String brand, Integer minRating,
                                       boolean availableOnly) {
        return new ProductFilterForm(Optional.ofNullable(categoryId),
                Optional.ofNullable(minPrice), Optional.ofNullable(maxPrice),
                Texts.optional(brand), Optional.ofNullable(minRating), availableOnly);
    }

    /**
     * Creates a form without any restriction.
     *
     * @return the empty form
     */
    public static ProductFilterForm none() {
        return of(null, null, null, null, null, false);
    }

    /**
     * Converts the raw values into a validated filter (BR-20, BR-21).
     *
     * @param currency currency of the prices
     * @return the filter
     */
    public ProductFilter toFilter(Currency currency) {
        return ProductFilter.of(categoryId.orElse(null),
                minPrice.map(p -> Money.of(p, currency)).orElse(null),
                maxPrice.map(p -> Money.of(p, currency)).orElse(null),
                brand.orElse(null), minRating.map(Rating::of).orElse(null), availableOnly);
    }
}
