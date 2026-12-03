package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.ValidationException;

/**
 * Reference (path) to a product image; defined only by its location.
 *
 * @param location path or URL of the image
 */
public record ProductImage(String location) {

    /** Rejects blank locations. */
    public ProductImage {
        if (location == null || location.isBlank()) {
            throw new ValidationException("image", "location must not be empty");
        }
        location = location.trim();
    }

    public static ProductImage of(String location) {
        return new ProductImage(location);
    }
}
