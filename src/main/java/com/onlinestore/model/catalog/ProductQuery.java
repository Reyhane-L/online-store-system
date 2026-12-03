package com.onlinestore.model.catalog;

import java.util.Objects;
import java.util.Optional;

/**
 * Search phrase, filter and sort order combined; selects the active products to list (BR-17).
 *
 * @param phrase    optional search phrase
 * @param filter    filter criteria
 * @param sortOrder optional ordering
 */
public record ProductQuery(Optional<SearchPhrase> phrase, ProductFilter filter,
                           Optional<SortOrder> sortOrder) {

    /** Validates the parts. */
    public ProductQuery {
        Objects.requireNonNull(phrase, "phrase");
        Objects.requireNonNull(filter, "filter");
        Objects.requireNonNull(sortOrder, "sortOrder");
    }

    /**
     * Creates a query; phrase, filter and sortOrder may be null.
     *
     * @param phrase    search phrase or null
     * @param filter    filter or null (no filtering)
     * @param sortOrder ordering or null
     * @return the query
     */
    public static ProductQuery of(SearchPhrase phrase, ProductFilter filter,
                                  SortOrder sortOrder) {
        return new ProductQuery(Optional.ofNullable(phrase),
                filter == null ? ProductFilter.none() : filter,
                Optional.ofNullable(sortOrder));
    }

    public static ProductQuery all() {
        return of(null, null, null);
    }

    /**
     * Tells whether a product is part of the result: only active products (BR-17) that match
     * the phrase and the filter.
     *
     * @param product product to test
     * @return true if it is selected
     */
    public boolean accepts(Product product) {
        return product.isActive()
                && phrase.map(p -> p.matches(product)).orElse(true)
                && filter.accepts(product);
    }
}
