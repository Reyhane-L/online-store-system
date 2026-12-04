package com.onlinestore.repository.memory;

import com.onlinestore.model.inventory.StockHistoryEntry;
import com.onlinestore.repository.StockHistoryRepository;
import java.util.ArrayList;
import java.util.List;

/** Keeps the stock history in process memory. */
public class InMemoryStockHistoryRepository implements StockHistoryRepository {

    private final List<StockHistoryEntry> entries = new ArrayList<>();

    @Override
    public void add(StockHistoryEntry entry) {
        entries.add(entry);
    }

    @Override
    public List<StockHistoryEntry> findAll() {
        return List.copyOf(entries);
    }
}
