package com.onlinestore.cli;

import com.onlinestore.service.CustomerOrderService;
import com.onlinestore.service.dto.OrderSummary;
import java.util.List;
import java.util.Optional;

/** Menu for the customer's order history and order details. */
public class OrderMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final CustomerOrderService orders;

    /**
     * Creates the menu.
     *
     * @param io      console
     * @param printer view printer
     * @param session current CLI session
     * @param orders  customer order service
     */
    public OrderMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                     CustomerOrderService orders) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.orders = orders;
    }

    /** Shows the order menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== My orders ==");
            io.println("1. List my orders");
            io.println("2. Show order details");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::listOrders);
            case "2" -> Guard.run(io, this::showOrder);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void listOrders() {
        printer.printOrderList(orders.listMyOrders(session.requireActorId()));
    }

    private void showOrder() {
        List<OrderSummary> all = orders.listMyOrders(session.requireActorId());
        Optional<OrderSummary> chosen = io.chooseFrom("Which order?", all,
                printer::describeOrder);
        if (chosen.isPresent()) {
            printer.printOrderDetails(orders.viewMyOrder(session.requireActorId(),
                    chosen.get().orderId()));
        }
    }
}
