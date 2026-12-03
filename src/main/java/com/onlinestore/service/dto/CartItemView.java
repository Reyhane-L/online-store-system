package com.onlinestore.service.dto;

import com.onlinestore.model.cart.CartItem;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;

/**
 * One row of the displayed cart.
 *
 * @param itemId      row identifier
 * @param productId   product identifier
 * @param productName product name
 * @param unitPrice   current unit price
 * @param quantity    quantity
 * @param subtotal    unit price times quantity
 */
public record CartItemView(Id<CartItem> itemId, Id<Product> productId, String productName,
                           Money unitPrice, int quantity, Money subtotal) {
}
