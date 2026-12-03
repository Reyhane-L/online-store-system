package com.onlinestore;

import com.onlinestore.cli.ConsoleApp;
import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import com.onlinestore.service.ServiceRegistry;
import com.onlinestore.service.dto.ProductForm;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Currency;
import java.util.List;

/** Entry point: builds the service layer, creates start-up data and runs the console app. */
public final class Main {

    private static final String CURRENCY_CODE = "USD";
    private static final String ADMIN_EMAIL_VARIABLE = "ONLINESTORE_ADMIN_EMAIL";
    private static final String ADMIN_PASSWORD_VARIABLE = "ONLINESTORE_ADMIN_PASSWORD";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@shop.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin123!";

    private Main() {
    }

    /**
     * Starts the online store.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        ServiceRegistry registry = ServiceRegistry.createInMemory(Clock.systemUTC(),
                Currency.getInstance(CURRENCY_CODE));
        seedBootstrapData(registry);
        new ConsoleApp(registry, System.in, System.out).run();
    }

    private static void seedBootstrapData(ServiceRegistry registry) {
        String email = valueOrDefault(ADMIN_EMAIL_VARIABLE, DEFAULT_ADMIN_EMAIL);
        String password = valueOrDefault(ADMIN_PASSWORD_VARIABLE, DEFAULT_ADMIN_PASSWORD);
        Id<Account> adminId = registry.bootstrapAdministrator(email, password);
        System.out.println("Administrator login: " + email + " (password from "
                + ADMIN_PASSWORD_VARIABLE + ", default \"" + DEFAULT_ADMIN_PASSWORD + "\")");
        seedDemoProducts(registry, adminId);
    }

    private static void seedDemoProducts(ServiceRegistry registry, Id<Account> adminId) {
        Id<Category> electronics = registry.seedCategory("Electronics");
        Id<Category> books = registry.seedCategory("Books");
        Id<Category> clothing = registry.seedCategory("Clothing");
        addProduct(registry, adminId, ProductForm.of("Laptop 14\"", "Lightweight laptop",
                new BigDecimal("999.00"), List.of("images/laptop.png"), electronics, "Acme",
                10));
        addProduct(registry, adminId, ProductForm.of("Wireless Mouse", "Ergonomic mouse",
                new BigDecimal("24.90"), List.of(), electronics, "Acme", 50));
        addProduct(registry, adminId, ProductForm.of("Clean Code", "Book about clean code",
                new BigDecimal("39.50"), List.of(), books, null, 20));
        addProduct(registry, adminId, ProductForm.of("Rain Jacket", "Waterproof jacket",
                new BigDecimal("89.00"), List.of(), clothing, "Nordic", 5));
    }

    private static void addProduct(ServiceRegistry registry, Id<Account> adminId,
                                   ProductForm form) {
        registry.productManagement().createProduct(adminId, form);
    }

    private static String valueOrDefault(String variable, String fallback) {
        String value = System.getenv(variable);
        return value == null || value.isBlank() ? fallback : value;
    }
}
