package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PasswordHash;
import com.onlinestore.model.account.PlainPassword;
import com.onlinestore.model.account.Role;
import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Currency;

/**
 * Composition root of the service layer: wires the services by hand (dependency injection) and
 * creates the start-up data.
 */
public class ServiceRegistry {

    private static final Duration RESET_LINK_VALIDITY = Duration.ofMinutes(30);

    private final InMemoryDatabase database;
    private final Clock clock;
    private final AuthenticationService authentication;
    private final PasswordRecoveryService passwordRecovery;
    private final ProfileService profile;
    private final AddressBookService addressBook;
    private final CatalogQueryService catalogQuery;
    private final ProductManagementService productManagement;
    private final CartService cart;
    private final CheckoutService checkout;
    private final PaymentService payment;
    private final CustomerOrderService customerOrders;
    private final AdminOrderService adminOrders;
    private final InventoryService inventory;
    private final ReviewService reviews;
    private final InMemoryNotificationSender notifications;
    private final SimulatedPaymentGateway paymentGateway;

    private ServiceRegistry(Clock clock, Currency currency) {
        this.clock = clock;
        this.database = new InMemoryDatabase();
        this.notifications = new InMemoryNotificationSender();
        this.paymentGateway = new SimulatedPaymentGateway();
        AccessPolicy access = new AccessPolicy(database);
        AccountLookup lookup = new AccountLookup(database);
        this.authentication = new AuthenticationService(database, lookup, notifications, clock);
        this.passwordRecovery = new PasswordRecoveryService(database, lookup, notifications,
                clock, RESET_LINK_VALIDITY, new SecureRandom());
        this.profile = new ProfileService(database, access, notifications);
        this.addressBook = new AddressBookService(database, access);
        this.catalogQuery = new CatalogQueryService(database, currency);
        this.productManagement = new ProductManagementService(database, access, currency,
                clock);
        this.cart = new CartService(database, access, currency);
        this.checkout = new CheckoutService(database, access, clock);
        this.payment = new PaymentService(database, access, paymentGateway, notifications,
                clock);
        this.customerOrders = new CustomerOrderService(database, access);
        this.adminOrders = new AdminOrderService(database, access);
        this.inventory = new InventoryService(database, access, clock);
        this.reviews = new ReviewService(database, access, clock);
    }

    /**
     * Creates a registry with in-memory storage and simulated external systems.
     *
     * @param clock    time source
     * @param currency currency of all prices
     * @return the wired registry
     */
    public static ServiceRegistry createInMemory(Clock clock, Currency currency) {
        return new ServiceRegistry(clock, currency);
    }

    /**
     * Creates the administrator account (there is no registration story for it, Q5).
     *
     * @param email    administrator e-mail
     * @param password administrator password
     * @return identifier of the administrator account
     */
    public Id<Account> bootstrapAdministrator(String email, String password) {
        Account admin = Account.register(Id.newId(), EmailAddress.of(email), null,
                PasswordHash.hash(PlainPassword.of(password)), Role.ADMINISTRATOR,
                clock.instant());
        database.accounts().put(admin.getId(), admin);
        return admin.getId();
    }

    /**
     * Creates an active category (Q21).
     *
     * @param name category name
     * @return identifier of the category
     */
    public Id<Category> seedCategory(String name) {
        Category category = Category.create(Id.newId(), name, true);
        database.categories().put(category.getId(), category);
        return category.getId();
    }

    public InMemoryDatabase database() {
        return database;
    }

    public AuthenticationService authentication() {
        return authentication;
    }

    public PasswordRecoveryService passwordRecovery() {
        return passwordRecovery;
    }

    public ProfileService profile() {
        return profile;
    }

    public AddressBookService addressBook() {
        return addressBook;
    }

    public CatalogQueryService catalogQuery() {
        return catalogQuery;
    }

    public ProductManagementService productManagement() {
        return productManagement;
    }

    public CartService cart() {
        return cart;
    }

    public CheckoutService checkout() {
        return checkout;
    }

    public PaymentService payment() {
        return payment;
    }

    public CustomerOrderService customerOrders() {
        return customerOrders;
    }

    public AdminOrderService adminOrders() {
        return adminOrders;
    }

    public InventoryService inventory() {
        return inventory;
    }

    public ReviewService reviews() {
        return reviews;
    }

    public InMemoryNotificationSender notifications() {
        return notifications;
    }

    public SimulatedPaymentGateway paymentGateway() {
        return paymentGateway;
    }
}
