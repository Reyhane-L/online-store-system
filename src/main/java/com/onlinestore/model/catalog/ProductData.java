package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.ValidationException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Descriptive values handed to the product on creation or edit (name, description, price,
 * images, category, brand).
 *
 * @param name        non-blank name
 * @param description description text (never null)
 * @param price       unit price
 * @param images      images in display order
 * @param categoryId  category reference
 * @param brand       optional brand
 */
public record ProductData(String name, String description, Money price,
                          List<ProductImage> images, Id<Category> categoryId,
                          Optional<String> brand) {

    /** Validates and defensively copies the values (BR-49). */
    public ProductData {
        if (name == null || name.isBlank()) {
            throw new ValidationException("name", "must not be empty");
        }
        name = name.trim();
        description = description == null ? "" : description.trim();
        Objects.requireNonNull(price, "price");
        images = List.copyOf(images);
        Objects.requireNonNull(categoryId, "categoryId");
        brand = brand.map(String::trim).filter(b -> !b.isEmpty());
    }

    /**
     * Creates product data.
     *
     * @param name        product name
     * @param description description text
     * @param price       unit price
     * @param images      product images
     * @param categoryId  category
     * @param brand       brand or null
     * @return the data
     */
    public static ProductData of(String name, String description, Money price,
                                 List<ProductImage> images, Id<Category> categoryId,
                                 String brand) {
        return new ProductData(name, description, price, images, categoryId,
                Optional.ofNullable(brand));
    }
}
