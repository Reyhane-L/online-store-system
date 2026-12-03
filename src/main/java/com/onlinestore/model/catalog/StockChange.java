package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Quantity;
import com.onlinestore.model.shared.ValidationException;

/**
 * Signed, non-zero stock change entered by the administrator (incremental, Q19). A net value
 * applied to the current stock.
 *
 * @param delta amount to add (positive) or remove (negative)
 */
public record StockChange(int delta) {

    /** Rejects a zero change. */
    public StockChange {
        if (delta == 0) {
            throw new ValidationException("delta", "must not be zero");
        }
    }

    public static StockChange of(int delta) {
        return new StockChange(delta);
    }

    public boolean isDecrease() {
        return delta < 0;
    }

    /**
     * Applies the change to a stock level (BR-43).
     *
     * @param current current stock
     * @return the new stock
     * @throws NegativeStockException if the result would be negative
     */
    public Quantity applyTo(Quantity current) {
        long result = (long) current.value() + delta;
        if (result < 0) {
            throw new NegativeStockException(current, delta);
        }
        if (result > Integer.MAX_VALUE) {
            throw new ValidationException("delta", "stock would be too large");
        }
        return Quantity.of((int) result);
    }
}
