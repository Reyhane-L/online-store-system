package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;

/**
 * Row of the inventory list.
 *
 * @param productId   product identifier
 * @param productName product name
 * @param quantity    units in stock
 */
public record StockView(Id<Product> productId, String productName, int quantity) {

    /**
     * Builds the stock row of a product.
     *
     * @param product the product
     * @return the view
     */
    public static StockView from(Product product) {
        return new StockView(product.getId(), product.getName(), product.getStock().value());
    }
}
