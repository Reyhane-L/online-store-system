package com.onlinestore.model.cart;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Quantity;

/** The requested quantity exceeds the stock (insufficient stock notice, BR-25). */
public class InsufficientStockException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final transient Id<Product> productId;
    private final transient Quantity requested;
    private final transient Quantity available;

    /**
     * Creates the exception.
     *
     * @param productId product concerned
     * @param requested wanted quantity
     * @param available quantity in stock
     */
    public InsufficientStockException(Id<Product> productId, Quantity requested,
                                      Quantity available) {
        super("INSUFFICIENT_STOCK", "Wanted " + requested.value() + " but only "
                + available.value() + " in stock");
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }

    public Id<Product> getProductId() {
        return productId;
    }

    public Quantity getRequested() {
        return requested;
    }

    public Quantity getAvailable() {
        return available;
    }
}
