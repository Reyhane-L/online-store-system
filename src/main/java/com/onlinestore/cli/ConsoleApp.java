package com.onlinestore.cli;

import com.onlinestore.model.shared.DomainException;
import com.onlinestore.service.InMemoryNotificationSender;
import com.onlinestore.service.ServiceRegistry;
import java.io.InputStream;
import java.io.PrintStream;

/**
 * Main loop of the CLI: shows the menu that fits the current role (guest, customer,
 * administrator) and delegates to the sub-menus.
 */
public class ConsoleApp {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final InMemoryNotificationSender notifications;
    private final AuthMenu authMenu;
    private final ProfileMenu profileMenu;
    private final AddressMenu addressMenu;
    private final CatalogMenu catalogMenu;
    private final CartMenu cartMenu;
    private final CheckoutMenu checkoutMenu;
    private final OrderMenu orderMenu;
    private final ReviewMenu reviewMenu;
    private final InventoryMenu inventoryMenu;
    private final ProductAdminMenu productAdminMenu;
    private final AdminOrderMenu adminOrderMenu;

    /**
     * Wires the console application on top of the service layer.
     *
     * @param registry service layer
     * @param in       input stream
     * @param out      output stream
     */
    public ConsoleApp(ServiceRegistry registry, InputStream in, PrintStream out) {
        this.io = ConsoleIO.of(in, out);
        this.printer = new ViewPrinter(io);
        this.session = new CliSession();
        this.notifications = registry.notifications();
        this.authMenu = new AuthMenu(io, printer, session, registry.authentication(),
                registry.passwordRecovery(), notifications);
        this.profileMenu = new ProfileMenu(io, printer, session, registry.profile());
        this.addressMenu = new AddressMenu(io, printer, session, registry.addressBook());
        this.catalogMenu = new CatalogMenu(io, printer, session, registry.catalogQuery());
        this.cartMenu = new CartMenu(io, printer, session, registry.cart(),
                registry.catalogQuery());
        this.checkoutMenu = new CheckoutMenu(io, printer, session, registry.checkout(),
                registry.payment(), registry.paymentGateway(), registry.customerOrders(),
                notifications);
        this.orderMenu = new OrderMenu(io, printer, session, registry.customerOrders());
        this.reviewMenu = new ReviewMenu(io, printer, session, registry.reviews(),
                registry.catalogQuery());
        this.inventoryMenu = new InventoryMenu(io, printer, session, registry.inventory());
        this.productAdminMenu = new ProductAdminMenu(io, printer, session,
                registry.productManagement(), registry.catalogQuery());
        this.adminOrderMenu = new AdminOrderMenu(io, printer, session, registry.adminOrders());
    }

    /** Runs the application until the user exits or the input ends. */
    public void run() {
        io.println("=== Online Store ===");
        try {
            boolean running = true;
            while (running) {
                running = step();
                printer.flushMessages(notifications);
            }
            io.println("Goodbye!");
        } catch (InputEndedException e) {
            io.println("");
            io.println("Input ended. Goodbye!");
        }
    }

    private boolean step() {
        try {
            if (!session.isSignedIn()) {
                return showGuestMenu();
            }
            return session.isAdministrator() ? showAdministratorMenu() : showCustomerMenu();
        } catch (DomainException e) {
            io.println(ErrorMessages.describe(e));
            return true;
        }
    }

    private boolean showGuestMenu() {
        io.println("");
        io.println("== Main menu (guest) ==");
        io.println("1. Register / Log in / Forgot password");
        io.println("2. Browse the catalog");
        io.println("0. Exit");
        switch (io.prompt("Your choice")) {
            case "1" -> authMenu.run();
            case "2" -> catalogMenu.run();
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private boolean showCustomerMenu() {
        io.println("");
        io.println("== Main menu (customer) ==");
        io.println("1. Catalog");
        io.println("2. Cart");
        io.println("3. Checkout and payment");
        io.println("4. My orders");
        io.println("5. Reviews");
        io.println("6. Profile");
        io.println("7. Addresses");
        io.println("8. Log out");
        io.println("0. Exit");
        switch (io.prompt("Your choice")) {
            case "1" -> catalogMenu.run();
            case "2" -> cartMenu.run();
            case "3" -> checkoutMenu.run();
            case "4" -> orderMenu.run();
            case "5" -> reviewMenu.run();
            case "6" -> profileMenu.run();
            case "7" -> addressMenu.run();
            case "8" -> authMenu.logout();
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private boolean showAdministratorMenu() {
        io.println("");
        io.println("== Main menu (administrator) ==");
        io.println("1. Product administration");
        io.println("2. Inventory");
        io.println("3. All orders");
        io.println("4. Catalog");
        io.println("5. Log out");
        io.println("0. Exit");
        switch (io.prompt("Your choice")) {
            case "1" -> productAdminMenu.run();
            case "2" -> inventoryMenu.run();
            case "3" -> adminOrderMenu.run();
            case "4" -> catalogMenu.run();
            case "5" -> authMenu.logout();
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }
}
