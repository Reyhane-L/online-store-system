package com.onlinestore.model.inventory;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.catalog.StockChange;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Quantity;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable record of one successful stock change (BR-44). Kept forever.
 *
 * <p>Representation invariant: all fields are non-null; {@code quantityAfter} equals
 * {@code quantityBefore} plus the change.
 */
public final class StockHistoryEntry {

    private final Id<StockHistoryEntry> id;
    private final Id<Product> productId;
    private final StockChange change;
    private final Quantity quantityBefore;
    private final Quantity quantityAfter;
    private final Id<Account> changedBy;
    private final Instant changedAt;

    private StockHistoryEntry(Id<StockHistoryEntry> id, Id<Product> productId,
                              StockChange change, Quantity quantityBefore,
                              Quantity quantityAfter, Id<Account> changedBy,
                              Instant changedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.productId = Objects.requireNonNull(productId, "productId");
        this.change = Objects.requireNonNull(change, "change");
        this.quantityBefore = Objects.requireNonNull(quantityBefore, "quantityBefore");
        this.quantityAfter = Objects.requireNonNull(quantityAfter, "quantityAfter");
        this.changedBy = Objects.requireNonNull(changedBy, "changedBy");
        this.changedAt = Objects.requireNonNull(changedAt, "changedAt");
    }

    /**
     * Records a stock change.
     *
     * @param id             identity
     * @param productId      changed product
     * @param change         applied change
     * @param quantityBefore stock before the change
     * @param quantityAfter  stock after the change
     * @param changedBy      administrator who changed it
     * @param changedAt      time of the change
     * @return the history entry
     */
    public static StockHistoryEntry record(Id<StockHistoryEntry> id, Id<Product> productId,
                                           StockChange change, Quantity quantityBefore,
                                           Quantity quantityAfter, Id<Account> changedBy,
                                           Instant changedAt) {
        StockHistoryEntry entry = new StockHistoryEntry(id, productId, change, quantityBefore,
                quantityAfter, changedBy, changedAt);
        entry.checkRep();
        return entry;
    }

    public Id<StockHistoryEntry> getId() {
        return id;
    }

    public Id<Product> getProductId() {
        return productId;
    }

    public StockChange getChange() {
        return change;
    }

    public Quantity getQuantityBefore() {
        return quantityBefore;
    }

    public Quantity getQuantityAfter() {
        return quantityAfter;
    }

    public Id<Account> getChangedBy() {
        return changedBy;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    private void checkRep() {
        assert quantityAfter.value() == quantityBefore.value() + change.delta()
                : "history entry is inconsistent";
    }
}
