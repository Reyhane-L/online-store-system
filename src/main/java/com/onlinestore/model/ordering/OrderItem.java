package com.onlinestore.model.ordering;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.Quantity;
import com.onlinestore.model.shared.ValidationException;
import java.util.Objects;

/**
 * Unchangeable snapshot of a purchased row (product, name, unit price, quantity), so that old
 * orders stay intact when the product is edited or deactivated (BR-50).
 *
 * @param productId   purchased product
 * @param productName name at purchase time
 * @param unitPrice   unit price at purchase time
 * @param quantity    purchased quantity (at least 1)
 */
public record OrderItem(Id<Product> productId, String productName, Money unitPrice,
                        Quantity quantity) {

    /** Validates the snapshot. */
    public OrderItem {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(productName, "productName");
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(quantity, "quantity");
        if (!quantity.isPositive()) {
            throw new ValidationException("quantity", "must be at least 1");
        }
    }

    public static OrderItem of(Id<Product> productId, String productName, Money unitPrice,
                               Quantity quantity) {
        return new OrderItem(productId, productName, unitPrice, quantity);
    }

    /**
     * Computes the price of the row.
     *
     * @return unit price times quantity
     */
    public Money subtotal() {
        return unitPrice.times(quantity.value());
    }
}
