package com.onlinestore.model.cart;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Quantity;
import com.onlinestore.model.shared.ValidationException;
import java.util.Objects;

/**
 * One product with a quantity inside a cart. Has an identity because a specific row can be
 * changed or removed (DS-24, DS-25). Only {@link Cart} may change it; the stock check lives in
 * the cart.
 */
public class CartItem {

    private final Id<CartItem> id;
    private final Id<Product> productId;
    private Quantity quantity;

    private CartItem(Id<CartItem> id, Id<Product> productId, Quantity quantity) {
        this.id = Objects.requireNonNull(id, "id");
        this.productId = Objects.requireNonNull(productId, "productId");
        this.quantity = requirePositive(quantity);
    }

    static CartItem create(Id<CartItem> id, Id<Product> productId, Quantity quantity) {
        return new CartItem(id, productId, quantity);
    }

    void increaseBy(Quantity extra) {
        this.quantity = quantity.plus(extra);
    }

    void changeQuantity(Quantity newQuantity) {
        this.quantity = requirePositive(newQuantity);
    }

    /**
     * Checks that a quantity is at least one (BR-27).
     *
     * @param value quantity to check
     * @return the same quantity
     * @throws ValidationException if the quantity is zero
     */
    static Quantity requirePositive(Quantity value) {
        if (!value.isPositive()) {
            throw new ValidationException("quantity", "must be at least 1");
        }
        return value;
    }

    public Id<CartItem> getId() {
        return id;
    }

    public Id<Product> getProductId() {
        return productId;
    }

    public Quantity getQuantity() {
        return quantity;
    }
}
