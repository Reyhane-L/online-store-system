package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.ValidationException;
import java.math.BigDecimal;

/**
 * Stateless domain service validating the raw input of a product (BR-18, BR-49).
 */
public final class ProductRules {

    private ProductRules() {
    }

    /**
     * Checks raw product input.
     *
     * @param name         product name
     * @param price        unit price
     * @param initialStock initial stock or null
     * @param categoryId   category or null
     * @throws ValidationException if the name is empty, the price or stock is negative or the
     *                             category is missing
     */
    public static void requireValid(String name, BigDecimal price, Integer initialStock,
                                    Id<Category> categoryId) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("name", "must not be empty");
        }
        if (price == null || price.signum() < 0) {
            throw new ValidationException("price", "must not be negative");
        }
        if (initialStock != null && initialStock < 0) {
            throw new ValidationException("stock", "must not be negative");
        }
        if (categoryId == null) {
            throw new ValidationException("category", "is required");
        }
    }
}
