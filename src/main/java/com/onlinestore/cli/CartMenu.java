package com.onlinestore.cli;

import com.onlinestore.service.CartService;
import com.onlinestore.service.CatalogQueryService;
import com.onlinestore.service.dto.CartItemView;
import com.onlinestore.service.dto.CartView;
import com.onlinestore.service.dto.ProductSummary;
import java.util.Optional;

/** Menu for the shopping cart. */
public class CartMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final CartService cart;
    private final CatalogQueryService catalog;

    /**
     * Creates the menu.
     *
     * @param io      console
     * @param printer view printer
     * @param session current CLI session
     * @param cart    cart service
     * @param catalog catalog query service
     */
    public CartMenu(ConsoleIO io, ViewPrinter printer, CliSession session, CartService cart,
                    CatalogQueryService catalog) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.cart = cart;
        this.catalog = catalog;
    }

    /** Shows the cart menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Cart ==");
            io.println("1. View cart");
            io.println("2. Add product");
            io.println("3. Change quantity");
            io.println("4. Remove item");
            io.println("5. Clear cart");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, () -> printer.printCart(
                    cart.viewCart(session.requireActorId())));
            case "2" -> Guard.run(io, this::addProduct);
            case "3" -> Guard.run(io, this::changeQuantity);
            case "4" -> Guard.run(io, this::removeItem);
            case "5" -> Guard.run(io, this::clearCart);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void addProduct() {
        Optional<ProductSummary> product = io.chooseFrom("Which product?",
                catalog.browseProducts(), printer::describeProduct);
        if (product.isPresent()) {
            int quantity = io.promptInt("Quantity");
            printer.printCart(cart.addToCart(session.requireActorId(), product.get().id(),
                    quantity));
        }
    }

    private void changeQuantity() {
        Optional<CartItemView> item = chooseItem("Change the quantity of which item?");
        if (item.isPresent()) {
            int quantity = io.promptInt("New quantity");
            printer.printCart(cart.changeItemQuantity(session.requireActorId(),
                    item.get().itemId(), quantity));
        }
    }

    private void removeItem() {
        Optional<CartItemView> item = chooseItem("Remove which item?");
        if (item.isPresent()) {
            printer.printCart(cart.removeItem(session.requireActorId(), item.get().itemId()));
        }
    }

    private void clearCart() {
        if (io.confirm("Remove everything from your cart?")) {
            printer.printCart(cart.clearCart(session.requireActorId()));
        }
    }

    private Optional<CartItemView> chooseItem(String title) {
        CartView view = cart.viewCart(session.requireActorId());
        return io.chooseFrom(title, view.items(), printer::describeCartItem);
    }
}
