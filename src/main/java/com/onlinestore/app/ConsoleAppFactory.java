package com.onlinestore.app;

import com.onlinestore.cli.AddressMenu;
import com.onlinestore.cli.AdminOrderMenu;
import com.onlinestore.cli.AuthMenu;
import com.onlinestore.cli.CartMenu;
import com.onlinestore.cli.CatalogMenu;
import com.onlinestore.cli.CheckoutMenu;
import com.onlinestore.cli.CliSession;
import com.onlinestore.cli.ConsoleApp;
import com.onlinestore.cli.ConsoleIO;
import com.onlinestore.cli.InventoryMenu;
import com.onlinestore.cli.MainMenu;
import com.onlinestore.cli.MenuOption;
import com.onlinestore.cli.NotificationInbox;
import com.onlinestore.cli.OrderMenu;
import com.onlinestore.cli.ProductAdminMenu;
import com.onlinestore.cli.ProfileMenu;
import com.onlinestore.cli.ReviewMenu;
import com.onlinestore.cli.ViewPrinter;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;

/** Wires the console user interface on top of the services. */
public final class ConsoleAppFactory {

    private ConsoleAppFactory() {
    }

    /**
     * Builds the console application.
     *
     * @param registry services
     * @param in       input stream
     * @param out      output stream
     * @return the application, ready to run
     */
    public static ConsoleApp create(ServiceRegistry registry, InputStream in, PrintStream out) {
        ConsoleIO io = ConsoleIO.of(in, out);
        ViewPrinter printer = new ViewPrinter(io);
        CliSession session = new CliSession();
        NotificationInbox inbox = new NotificationInbox(io, registry.notifications());

        AuthMenu auth = new AuthMenu(io, printer, session, registry.authentication(),
                registry.passwordRecovery(), inbox);
        ProfileMenu profile = new ProfileMenu(io, printer, session, registry.profile());
        AddressMenu addresses = new AddressMenu(io, printer, session, registry.addressBook());
        CatalogMenu catalog = new CatalogMenu(io, printer, session, registry.catalogQuery());
        CartMenu cart = new CartMenu(io, printer, session, registry.cart(),
                registry.catalogQuery());
        CheckoutMenu checkout = new CheckoutMenu(io, printer, session, registry.checkout(),
                registry.payment(), registry.paymentGateway(), registry.customerOrders(),
                inbox);
        OrderMenu orders = new OrderMenu(io, printer, session, registry.customerOrders());
        ReviewMenu reviews = new ReviewMenu(io, printer, session, registry.reviews(),
                registry.catalogQuery());
        InventoryMenu inventory = new InventoryMenu(io, printer, session, registry.inventory());
        ProductAdminMenu productAdmin = new ProductAdminMenu(io, printer, session,
                registry.productManagement(), registry.catalogQuery());
        AdminOrderMenu adminOrders = new AdminOrderMenu(io, printer, session,
                registry.adminOrders());

        MainMenu guest = new MainMenu(io, "== Main menu (guest) ==",
                () -> !session.isSignedIn(), List.of(
                        new MenuOption("Register / Log in / Forgot password", auth::run),
                        new MenuOption("Browse the catalog", catalog::run)));
        MainMenu administrator = new MainMenu(io, "== Main menu (administrator) ==",
                () -> session.isSignedIn() && session.isAdministrator(), List.of(
                        new MenuOption("Product administration", productAdmin::run),
                        new MenuOption("Inventory", inventory::run),
                        new MenuOption("All orders", adminOrders::run),
                        new MenuOption("Catalog", catalog::run),
                        new MenuOption("Log out", auth::logout)));
        MainMenu customer = new MainMenu(io, "== Main menu (customer) ==",
                () -> session.isSignedIn() && !session.isAdministrator(), List.of(
                        new MenuOption("Catalog", catalog::run),
                        new MenuOption("Cart", cart::run),
                        new MenuOption("Checkout and payment", checkout::run),
                        new MenuOption("My orders", orders::run),
                        new MenuOption("Reviews", reviews::run),
                        new MenuOption("Profile", profile::run),
                        new MenuOption("Addresses", addresses::run),
                        new MenuOption("Log out", auth::logout)));
        return new ConsoleApp(io, inbox, List.of(guest, administrator, customer));
    }
}
