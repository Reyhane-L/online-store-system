package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.catalog.ProductImage;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Row of a product list or search result.
 *
 * @param id            product identifier
 * @param name          name
 * @param price         unit price
 * @param primaryImage  first image if any
 * @param averageRating average rating if rated
 * @param available     whether it is active and in stock
 */
public record ProductSummary(Id<Product> id, String name, Money price,
                             Optional<String> primaryImage,
                             Optional<BigDecimal> averageRating, boolean available) {

    /**
     * Builds the summary of a product.
     *
     * @param product the product
     * @return the summary
     */
    public static ProductSummary from(Product product) {
        Optional<String> image = product.getImages().stream().findFirst()
                .map(ProductImage::location);
        Optional<BigDecimal> average = product.getRatingSummary().hasRatings()
                ? Optional.of(product.getRatingSummary().average()) : Optional.empty();
        return new ProductSummary(product.getId(), product.getName(), product.getPrice(),
                image, average, product.isAvailable());
    }
}
