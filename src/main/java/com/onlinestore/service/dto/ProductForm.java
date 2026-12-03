package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.catalog.ProductData;
import com.onlinestore.model.catalog.ProductImage;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.ValidationException;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Raw input of the administrator's product form (create and edit).
 *
 * @param name           name
 * @param description    description
 * @param price          unit price
 * @param imageLocations image locations
 * @param categoryId     category
 * @param brand          optional brand
 * @param initialStock   optional initial stock (used on creation only)
 */
public record ProductForm(String name, String description, BigDecimal price,
                          List<String> imageLocations, Optional<Id<Category>> categoryId,
                          Optional<String> brand, Optional<Integer> initialStock) {

    /** Validates the parts. */
    public ProductForm {
        Objects.requireNonNull(imageLocations, "imageLocations");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(brand, "brand");
        Objects.requireNonNull(initialStock, "initialStock");
        imageLocations = List.copyOf(imageLocations);
    }

    /**
     * Creates a form; category, brand and initial stock may be null.
     *
     * @param name           name
     * @param description    description
     * @param price          unit price
     * @param imageLocations image locations
     * @param categoryId     category or null
     * @param brand          brand or null
     * @param initialStock   initial stock or null
     * @return the form
     */
    public static ProductForm of(String name, String description, BigDecimal price,
                                 List<String> imageLocations, Id<Category> categoryId,
                                 String brand, Integer initialStock) {
        return new ProductForm(name, description, price, imageLocations,
                Optional.ofNullable(categoryId), Texts.optional(brand),
                Optional.ofNullable(initialStock));
    }

    /**
     * Converts the raw values into validated product data (BR-18, BR-49).
     *
     * @param currency currency of the price
     * @return the product data
     */
    public ProductData toData(Currency currency) {
        Id<Category> category = categoryId
                .orElseThrow(() -> new ValidationException("category", "is required"));
        List<ProductImage> images = imageLocations.stream().map(ProductImage::of).toList();
        return new ProductData(name, description, Money.of(price, currency), images, category,
                brand);
    }
}
