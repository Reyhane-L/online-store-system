package com.onlinestore.model.cart;

import com.onlinestore.model.shared.DomainException;

/** Checkout or order creation was attempted with an empty cart (empty cart notice, BR-31). */
public class EmptyCartException extends DomainException {

    private static final long serialVersionUID = 1L;

    /** Creates the exception. */
    public EmptyCartException() {
        super("EMPTY_CART", "The cart is empty");
    }
}
