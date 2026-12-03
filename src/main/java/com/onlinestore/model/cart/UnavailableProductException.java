package com.onlinestore.model.cart;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.Id;

/** The product is inactive or out of stock (unavailable product notice, BR-17, BR-32). */
public class UnavailableProductException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final transient Id<Product> productId;

    /**
     * Creates the exception.
     *
     * @param productId product concerned
     */
    public UnavailableProductException(Id<Product> productId) {
        super("UNAVAILABLE_PRODUCT", "Product unavailable: " + productId);
        this.productId = productId;
    }

    public Id<Product> getProductId() {
        return productId;
    }
}
