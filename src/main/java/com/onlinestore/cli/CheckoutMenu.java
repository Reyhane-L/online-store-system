package com.onlinestore.cli;

import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.service.CheckoutService;
import com.onlinestore.service.CustomerOrderService;
import com.onlinestore.service.InMemoryNotificationSender;
import com.onlinestore.service.PaymentService;
import com.onlinestore.service.SimulatedPaymentGateway;
import com.onlinestore.service.dto.AddressView;
import com.onlinestore.service.dto.CheckoutDraft;
import com.onlinestore.service.dto.GatewayNotification;
import com.onlinestore.service.dto.GatewayStatus;
import com.onlinestore.service.dto.OrderSummary;
import com.onlinestore.service.dto.PaymentInstruction;
import com.onlinestore.service.dto.PaymentResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Menu for checkout, shipping address, payment and the simulated gateway answer. */
public class CheckoutMenu {

    private static final String CONFIRM_CHOICE = "1";
    private static final String DECLINE_CHOICE = "2";
    private static final String WRONG_AMOUNT_CHOICE = "3";

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final CheckoutService checkout;
    private final PaymentService payment;
    private final SimulatedPaymentGateway gateway;
    private final CustomerOrderService orders;
    private final InMemoryNotificationSender notifications;

    /**
     * Creates the menu.
     *
     * @param io            console
     * @param printer       view printer
     * @param session       current CLI session
     * @param checkout      checkout service
     * @param payment       payment service
     * @param gateway       simulated payment gateway
     * @param orders        customer order service
     * @param notifications simulated message inbox
     */
    public CheckoutMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                        CheckoutService checkout, PaymentService payment,
                        SimulatedPaymentGateway gateway, CustomerOrderService orders,
                        InMemoryNotificationSender notifications) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.checkout = checkout;
        this.payment = payment;
        this.gateway = gateway;
        this.orders = orders;
        this.notifications = notifications;
    }

    /** Shows the checkout menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Checkout ==");
            io.println("1. Start checkout (create order from cart)");
            io.println("2. Choose shipping address for an unpaid order");
            io.println("3. Pay an order");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::startCheckout);
            case "2" -> Guard.run(io, this::chooseAddress);
            case "3" -> Guard.run(io, this::payOrder);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void startCheckout() {
        CheckoutDraft draft = checkout.startCheckout(session.requireActorId());
        io.println("Order created (unpaid). Now choose where to ship it.");
        selectAddress(draft.orderId(), draft.addresses());
    }

    private void chooseAddress() {
        Optional<OrderSummary> order =
                chooseUnpaidOrder("Choose shipping address for which order?");
        if (order.isPresent()) {
            selectAddress(order.get().orderId(),
                    checkout.listShippingAddresses(session.requireActorId()));
        }
    }

    private void selectAddress(Id<Order> orderId, List<AddressView> addresses) {
        if (addresses.isEmpty()) {
            io.println("You have no saved address. Add one in the Addresses menu, then use "
                    + "'Choose shipping address'.");
            return;
        }
        Optional<AddressView> address = io.chooseFrom("Ship to which address?", addresses,
                printer::describeAddress);
        if (address.isPresent()) {
            printer.printOrderDetails(checkout.selectShippingAddress(session.requireActorId(),
                    orderId, address.get().id()));
        }
    }

    private void payOrder() {
        Optional<OrderSummary> order = chooseUnpaidOrder("Pay which order?");
        if (order.isPresent()) {
            PaymentInstruction instruction = payment.startPayment(session.requireActorId(),
                    order.get().orderId());
            io.println("Pay " + printer.formatMoney(instruction.amount())
                    + " at the gateway, reference " + instruction.gatewayReference());
            simulateGatewayAnswer(instruction);
        }
    }

    private void simulateGatewayAnswer(PaymentInstruction instruction) {
        io.println("--- Simulated payment gateway ---");
        io.println("1. Customer pays the exact amount (confirmed)");
        io.println("2. Payment is declined");
        io.println("3. Customer pays a wrong amount (confirmed)");
        String choice = io.prompt("Gateway answer");
        GatewayNotification notification = switch (choice) {
            case CONFIRM_CHOICE -> notify(instruction, GatewayStatus.CONFIRMED,
                    instruction.amount());
            case DECLINE_CHOICE -> notify(instruction, GatewayStatus.DECLINED,
                    instruction.amount());
            case WRONG_AMOUNT_CHOICE -> notify(instruction, GatewayStatus.CONFIRMED,
                    instruction.amount().plus(Money.of(BigDecimal.ONE,
                            instruction.amount().currency())));
            default -> null;
        };
        if (notification == null) {
            io.println("No answer simulated; the order stays unpaid.");
            return;
        }
        PaymentResult result = payment.handleGatewayNotification(notification);
        io.println("Payment " + result.outcome() + ". Order status: " + result.orderStatus());
        printer.flushMessages(notifications);
    }

    private GatewayNotification notify(PaymentInstruction instruction, GatewayStatus status,
                                       Money paidAmount) {
        return gateway.simulateNotification(instruction.gatewayReference(), status, paidAmount);
    }

    private Optional<OrderSummary> chooseUnpaidOrder(String title) {
        List<OrderSummary> unpaid = orders.listMyOrders(session.requireActorId()).stream()
                .filter(order -> order.status() == OrderStatus.UNPAID).toList();
        return io.chooseFrom(title, unpaid, printer::describeOrder);
    }
}
