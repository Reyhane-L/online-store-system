package com.onlinestore.service.dto;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.ordering.OrderItem;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;

/**
 * Row of an order in its details.
 *
 * @param productId   product identifier
 * @param productName name at purchase time
 * @param unitPrice   unit price at purchase time
 * @param quantity    quantity
 * @param subtotal    unit price times quantity
 */
public record OrderItemView(Id<Product> productId, String productName, Money unitPrice,
                            int quantity, Money subtotal) {

    /**
     * Builds the view of an order item.
     *
     * @param item the order item
     * @return the view
     */
    public static OrderItemView from(OrderItem item) {
        return new OrderItemView(item.productId(), item.productName(), item.unitPrice(),
                item.quantity().value(), item.subtotal());
    }
}
