package com.onlinestore.model.review;

import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.Id;

/** The customer has not bought the product and may not review it (BR-45). */
public class PurchaseRequiredException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final transient Id<Product> productId;

    /**
     * Creates the exception.
     *
     * @param productId product the customer tried to review
     */
    public PurchaseRequiredException(Id<Product> productId) {
        super("PURCHASE_REQUIRED", "Purchase required to review " + productId);
        this.productId = productId;
    }

    public Id<Product> getProductId() {
        return productId;
    }
}
