package com.onlinestore.repository;

import com.onlinestore.model.inventory.StockHistoryEntry;
import java.util.List;

/** Storage port for the stock history. */
public interface StockHistoryRepository {

    /** Appends an entry. */
    void add(StockHistoryEntry entry);

    /** Returns all entries, oldest first. */
    List<StockHistoryEntry> findAll();
}
