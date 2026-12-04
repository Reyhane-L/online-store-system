package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.AccountRepository;
import com.onlinestore.repository.OrderRepository;
import com.onlinestore.service.dto.GatewayNotification;
import com.onlinestore.service.dto.PaymentInstruction;
import com.onlinestore.service.dto.PaymentOutcome;
import com.onlinestore.service.dto.PaymentResult;
import java.time.Clock;
import java.util.Map;

/** Starting a payment and processing the gateway's answer (DS-30 to DS-33). */
public class PaymentService {

    private static final String ORDER_PARAMETER = "orderId";
    private static final String OUTCOME_PARAMETER = "outcome";

    private final OrderRepository orders;
    private final AccountRepository accounts;
    private final AccessPolicy access;
    private final PaymentGateway gateway;
    private final NotificationSender notifier;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param orders Order storage
     * @param accounts Account storage
     * @param access   access checks
     * @param gateway  payment gateway
     * @param notifier message sender
     * @param clock    time source
     */
    public PaymentService(OrderRepository orders, AccountRepository accounts,
        AccessPolicy access, PaymentGateway gateway, NotificationSender notifier, Clock clock) {
        this.orders = orders;
        this.accounts = accounts;
        this.access = access;
        this.gateway = gateway;
        this.notifier = notifier;
        this.clock = clock;
    }

    /**
     * Starts a payment; the amount is the order's final amount and cannot be chosen by the
     * customer (BR-38).
     *
     * @param actorId customer
     * @param orderId order to pay
     * @return what to pay at the gateway
     * @throws com.onlinestore.model.ordering.AlreadyPaidException if the order is paid (BR-37)
     */
    public PaymentInstruction startPayment(Id<Account> actorId, Id<Order> orderId) {
        access.requireCustomer(actorId);
        Order order = orders.require(orderId);
        access.requireOwner(actorId, order.getOwnerId());
        order.ensurePayable();
        return gateway.initiate(orderId, order.getFinalAmount().orElseThrow());
    }

    /**
     * Processes the gateway's answer: a confirmed payment of the right amount marks the order
     * paid (BR-35); a declined payment is recorded and the order stays unpaid (BR-36).
     *
     * @param notification message from the gateway
     * @return the outcome
     * @throws com.onlinestore.model.ordering.AmountMismatchException if the amount differs
     * @throws com.onlinestore.model.ordering.AlreadyPaidException    if the order is paid
     */
    public PaymentResult handleGatewayNotification(GatewayNotification notification) {
        Order order = orders.require(notification.orderId());
        return switch (notification.status()) {
            case CONFIRMED -> recordConfirmed(order, notification);
            case DECLINED -> recordDeclined(order, notification);
        };
    }

    private PaymentResult recordConfirmed(Order order, GatewayNotification notification) {
        order.recordConfirmedPayment(Id.newId(), notification.reportedAmount(),
                notification.gatewayReference(), clock.instant());
        orders.save(order);
        notify(order, PaymentOutcome.PAID);
        return new PaymentResult(order.getId(), PaymentOutcome.PAID, order.getStatus());
    }

    private PaymentResult recordDeclined(Order order, GatewayNotification notification) {
        order.recordDeclinedPayment(Id.newId(), notification.reportedAmount(),
                notification.gatewayReference(), clock.instant());
        orders.save(order);
        notify(order, PaymentOutcome.FAILED);
        return new PaymentResult(order.getId(), PaymentOutcome.FAILED, order.getStatus());
    }

    private void notify(Order order, PaymentOutcome outcome) {
        Account owner = accounts.require(order.getOwnerId());
        notifier.send(Notification.to(owner, NotificationType.ORDER_CONFIRMATION,
                Map.of(ORDER_PARAMETER, order.getId().toString(),
                        OUTCOME_PARAMETER, outcome.name())));
    }
}
