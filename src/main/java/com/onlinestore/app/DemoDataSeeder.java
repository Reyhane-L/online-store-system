package com.onlinestore.app;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import com.onlinestore.service.BootstrapService;
import com.onlinestore.service.ProductManagementService;
import com.onlinestore.service.dto.ProductForm;
import java.math.BigDecimal;
import java.util.List;

/** Fills an empty store with the demo categories and products. */
public class DemoDataSeeder {

    private final BootstrapService bootstrap;
    private final ProductManagementService productManagement;

    /**
     * Creates the seeder.
     *
     * @param bootstrap         creates categories
     * @param productManagement creates products
     */
    public DemoDataSeeder(BootstrapService bootstrap,
                          ProductManagementService productManagement) {
        this.bootstrap = bootstrap;
        this.productManagement = productManagement;
    }

    /**
     * Creates the demo catalog.
     *
     * @param adminId administrator who owns the changes
     */
    public void seed(Id<Account> adminId) {
        Id<Category> electronics = bootstrap.createCategory("Electronics");
        Id<Category> books = bootstrap.createCategory("Books");
        Id<Category> clothing = bootstrap.createCategory("Clothing");
        add(adminId, ProductForm.of("Laptop 14\"", "Lightweight laptop",
                new BigDecimal("999.00"), List.of("images/laptop.png"), electronics, "Acme",
                10));
        add(adminId, ProductForm.of("Wireless Mouse", "Ergonomic mouse",
                new BigDecimal("24.90"), List.of(), electronics, "Acme", 50));
        add(adminId, ProductForm.of("Clean Code", "Book about clean code",
                new BigDecimal("39.50"), List.of(), books, null, 20));
        add(adminId, ProductForm.of("Rain Jacket", "Waterproof jacket",
                new BigDecimal("89.00"), List.of(), clothing, "Nordic", 5));
    }

    private void add(Id<Account> adminId, ProductForm form) {
        productManagement.createProduct(adminId, form);
    }
}
