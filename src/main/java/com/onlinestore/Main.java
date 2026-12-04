package com.onlinestore;

import com.onlinestore.app.ConsoleAppFactory;
import com.onlinestore.app.DemoDataSeeder;
import com.onlinestore.app.ServiceRegistry;
import com.onlinestore.model.account.Account;
import com.onlinestore.model.shared.Id;
import java.time.Clock;
import java.util.Currency;

/** Entry point: reads the start-up configuration and runs the console app. */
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
        ConsoleAppFactory.create(registry, System.in, System.out).run();
    }

    private static void seedBootstrapData(ServiceRegistry registry) {
        String email = valueOrDefault(ADMIN_EMAIL_VARIABLE, DEFAULT_ADMIN_EMAIL);
        String password = valueOrDefault(ADMIN_PASSWORD_VARIABLE, DEFAULT_ADMIN_PASSWORD);
        Id<Account> adminId = registry.bootstrap().createAdministrator(email, password);
        System.out.println("Administrator login: " + email + " (password from "
                + ADMIN_PASSWORD_VARIABLE + ", default \"" + DEFAULT_ADMIN_PASSWORD + "\")");
        new DemoDataSeeder(registry.bootstrap(), registry.productManagement()).seed(adminId);
    }

    private static String valueOrDefault(String variable, String fallback) {
        String value = System.getenv(variable);
        return value == null || value.isBlank() ? fallback : value;
    }
}
