package com.onlinestore.app;

import com.onlinestore.repository.AccountRepository;
import com.onlinestore.repository.AddressBookRepository;
import com.onlinestore.repository.CartRepository;
import com.onlinestore.repository.CategoryRepository;
import com.onlinestore.repository.OrderRepository;
import com.onlinestore.repository.ProductRepository;
import com.onlinestore.repository.ResetLinkRepository;
import com.onlinestore.repository.ReviewRepository;
import com.onlinestore.repository.SessionRepository;
import com.onlinestore.repository.StockHistoryRepository;
import com.onlinestore.repository.memory.InMemoryAccountRepository;
import com.onlinestore.repository.memory.InMemoryAddressBookRepository;
import com.onlinestore.repository.memory.InMemoryCartRepository;
import com.onlinestore.repository.memory.InMemoryCategoryRepository;
import com.onlinestore.repository.memory.InMemoryOrderRepository;
import com.onlinestore.repository.memory.InMemoryProductRepository;
import com.onlinestore.repository.memory.InMemoryResetLinkRepository;
import com.onlinestore.repository.memory.InMemoryReviewRepository;
import com.onlinestore.repository.memory.InMemorySessionRepository;
import com.onlinestore.repository.memory.InMemoryStockHistoryRepository;
import com.onlinestore.service.AccessPolicy;
import com.onlinestore.service.AccountLookup;
import com.onlinestore.service.AddressBookService;
import com.onlinestore.service.AdminOrderService;
import com.onlinestore.service.AuthenticationService;
import com.onlinestore.service.BootstrapService;
import com.onlinestore.service.CartService;
import com.onlinestore.service.CatalogQueryService;
import com.onlinestore.service.CheckoutService;
import com.onlinestore.service.CustomerOrderService;
import com.onlinestore.service.GatewaySimulator;
import com.onlinestore.service.InMemoryNotificationSender;
import com.onlinestore.service.InventoryService;
import com.onlinestore.service.NotificationFeed;
import com.onlinestore.service.PasswordRecoveryService;
import com.onlinestore.service.PaymentService;
import com.onlinestore.service.ProductManagementService;
import com.onlinestore.service.ProfileService;
import com.onlinestore.service.ReviewService;
import com.onlinestore.service.SimulatedPaymentGateway;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Currency;

/**
 * Composition root: the only class that chooses concrete storage and external system adapters
 * and injects them into the services.
 */
public class ServiceRegistry {

    private static final Duration RESET_LINK_VALIDITY = Duration.ofMinutes(30);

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
    private final BootstrapService bootstrap;
    private final InMemoryNotificationSender notifications = new InMemoryNotificationSender();
    private final SimulatedPaymentGateway paymentGateway = new SimulatedPaymentGateway();

    private ServiceRegistry(Clock clock, Currency currency) {
        AccountRepository accounts = new InMemoryAccountRepository();
        SessionRepository sessions = new InMemorySessionRepository();
        ResetLinkRepository resetLinks = new InMemoryResetLinkRepository();
        AddressBookRepository addressBooks = new InMemoryAddressBookRepository();
        ProductRepository products = new InMemoryProductRepository();
        CategoryRepository categories = new InMemoryCategoryRepository();
        CartRepository carts = new InMemoryCartRepository();
        OrderRepository orders = new InMemoryOrderRepository();
        StockHistoryRepository stockHistory = new InMemoryStockHistoryRepository();
        ReviewRepository reviewStore = new InMemoryReviewRepository();
        AccessPolicy access = new AccessPolicy(accounts);
        AccountLookup lookup = new AccountLookup(accounts);
        this.authentication = new AuthenticationService(accounts, sessions, lookup, notifications, clock);
        this.passwordRecovery = new PasswordRecoveryService(accounts, resetLinks, lookup, notifications, clock,
                RESET_LINK_VALIDITY, new SecureRandom());
        this.profile = new ProfileService(accounts, access, notifications);
        this.addressBook = new AddressBookService(addressBooks, access);
        this.catalogQuery = new CatalogQueryService(products, categories, reviewStore, currency);
        this.productManagement = new ProductManagementService(products, categories, access, currency,
                clock);
        this.cart = new CartService(carts, products, access, currency);
        this.checkout = new CheckoutService(carts, products, orders, addressBooks, access, clock);
        this.payment = new PaymentService(orders, accounts, access, paymentGateway, notifications,
                clock);
        this.customerOrders = new CustomerOrderService(orders, access);
        this.adminOrders = new AdminOrderService(orders, access);
        this.inventory = new InventoryService(products, stockHistory, access, clock);
        this.reviews = new ReviewService(products, reviewStore, orders, access, clock);
        this.bootstrap = new BootstrapService(accounts, categories, clock);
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

    public BootstrapService bootstrap() {
        return bootstrap;
    }

    public NotificationFeed notifications() {
        return notifications;
    }

    public GatewaySimulator paymentGateway() {
        return paymentGateway;
    }
}
