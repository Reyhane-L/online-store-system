package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Product page: name, description, price, images, stock, category, rating and reviews (BR-51).
 *
 * @param id            product identifier
 * @param name          name
 * @param description   description
 * @param price         unit price
 * @param images        image locations
 * @param stock         units in stock
 * @param categoryName  category name
 * @param averageRating average rating if rated
 * @param ratingCount   number of ratings
 * @param reviews       reviews without author data
 * @param purchasable   whether the product can be bought now
 */
public record ProductDetails(Id<Product> id, String name, String description, Money price,
                             List<String> images, int stock, String categoryName,
                             Optional<BigDecimal> averageRating, int ratingCount,
                             List<ReviewView> reviews, boolean purchasable) {
}
