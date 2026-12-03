package com.onlinestore.cli;

import com.onlinestore.service.InventoryService;
import com.onlinestore.service.dto.StockView;
import java.util.Optional;

/** Administrator menu for viewing and changing the stock. */
public class InventoryMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final InventoryService inventory;

    /**
     * Creates the menu.
     *
     * @param io        console
     * @param printer   view printer
     * @param session   current CLI session
     * @param inventory inventory service
     */
    public InventoryMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                         InventoryService inventory) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.inventory = inventory;
    }

    /** Shows the inventory menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Inventory ==");
            io.println("1. Show inventory");
            io.println("2. Change stock");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::showInventory);
            case "2" -> Guard.run(io, this::changeStock);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void showInventory() {
        printer.printInventory(inventory.viewInventory(session.requireActorId()));
    }

    private void changeStock() {
        Optional<StockView> row = io.chooseFrom("Change the stock of which product?",
                inventory.viewInventory(session.requireActorId()), printer::describeStock);
        if (row.isPresent()) {
            int delta = io.promptInt("Change by (positive adds, negative removes)");
            StockView updated = inventory.changeStock(session.requireActorId(),
                    row.get().productId(), delta);
            io.println("Stock updated: " + printer.describeStock(updated));
        }
    }
}
