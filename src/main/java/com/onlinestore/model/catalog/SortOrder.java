package com.onlinestore.model.catalog;

import java.util.Comparator;

/** Allowed orderings of a product list (BR-22). */
public enum SortOrder {
    CHEAPEST(Comparator.comparing(Product::getPrice)),
    MOST_EXPENSIVE(Comparator.comparing(Product::getPrice).reversed()),
    NEWEST(Comparator.comparing(Product::getCreatedAt).reversed()),
    /** Most popular = most ratings (provisional definition, Q8). */
    MOST_POPULAR(Comparator.comparingInt((Product p) -> p.getRatingSummary().count())
            .reversed()),
    HIGHEST_RATED(Comparator.comparing((Product p) -> p.getRatingSummary().average())
            .reversed());

    private final Comparator<Product> comparator;

    SortOrder(Comparator<Product> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }
}
