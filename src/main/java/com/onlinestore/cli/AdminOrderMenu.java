package com.onlinestore.cli;

import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.service.AdminOrderService;
import com.onlinestore.service.dto.OrderSummary;
import java.util.List;
import java.util.Optional;

/** Administrator menu for looking at all orders. */
public class AdminOrderMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final AdminOrderService adminOrders;

    /**
     * Creates the menu.
     *
     * @param io          console
     * @param printer     view printer
     * @param session     current CLI session
     * @param adminOrders administrator order service
     */
    public AdminOrderMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                          AdminOrderService adminOrders) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.adminOrders = adminOrders;
    }

    /** Shows the order administration menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== All orders ==");
            io.println("1. List orders");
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
        printer.printOrderList(adminOrders.listOrders(session.requireActorId(), askStatus()));
    }

    private void showOrder() {
        List<OrderSummary> all = adminOrders.listOrders(session.requireActorId(), null);
        Optional<OrderSummary> chosen = io.chooseFrom("Which order?", all,
                printer::describeOrder);
        if (chosen.isPresent()) {
            printer.printOrderDetails(adminOrders.viewOrder(session.requireActorId(),
                    chosen.get().orderId()));
        }
    }

    private OrderStatus askStatus() {
        return io.chooseFrom("Filter by status (cancel = all orders)",
                List.of(OrderStatus.values()), OrderStatus::name).orElse(null);
    }
}
