package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.catalog.StockChange;
import com.onlinestore.model.inventory.StockHistoryEntry;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Quantity;
import com.onlinestore.repository.ProductRepository;
import com.onlinestore.repository.StockHistoryRepository;
import com.onlinestore.service.dto.StockView;
import java.time.Clock;
import java.util.List;

/** Viewing and changing the stock (DS-36, DS-37). */
public class InventoryService {

    private final ProductRepository products;
    private final StockHistoryRepository stockHistory;
    private final AccessPolicy access;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param products Product storage
     * @param stockHistory StockHistory storage
     * @param access   access checks
     * @param clock    time source
     */
    public InventoryService(ProductRepository products, StockHistoryRepository stockHistory,
        AccessPolicy access, Clock clock) {
        this.products = products;
        this.stockHistory = stockHistory;
        this.access = access;
        this.clock = clock;
    }

    /**
     * Lists the stock of all products (BR-42).
     *
     * @param adminId administrator
     * @return stock rows
     */
    public List<StockView> viewInventory(Id<Account> adminId) {
        access.requireAdministrator(adminId);
        return products.findAll().stream().map(StockView::from).toList();
    }

    /**
     * Changes the stock by a signed amount and records it in the history (BR-43, BR-44). A
     * rejected change records nothing.
     *
     * @param adminId   administrator
     * @param productId product to change
     * @param delta     signed change
     * @return the updated stock row
     * @throws com.onlinestore.model.catalog.NegativeStockException if the stock would go below
     *                                                              zero
     */
    public StockView changeStock(Id<Account> adminId, Id<Product> productId, int delta) {
        access.requireAdministrator(adminId);
        Product product = products.require(productId);
        StockChange change = StockChange.of(delta);
        Quantity before = product.adjustStock(change);
        products.save(product);
        stockHistory.add(StockHistoryEntry.record(Id.newId(), productId, change,
                before, product.getStock(), adminId, clock.instant()));
        return StockView.from(product);
    }
}
