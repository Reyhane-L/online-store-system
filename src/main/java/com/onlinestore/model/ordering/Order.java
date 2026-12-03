package com.onlinestore.model.ordering;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.address.AddressDetails;
import com.onlinestore.model.cart.EmptyCartException;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.ValidationException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Order created from a cart (aggregate root). Controls the lifecycle UNPAID to PAID and the
 * payment rules (BR-33 to BR-39).
 *
 * <p>Abstraction function: AF(this) = the purchase {@code id} of customer {@code ownerId} for
 * the given item snapshots, shipped to {@code shippingAddress}, payable with
 * {@code finalAmount}, paid iff {@code status == PAID}.
 *
 * <p>Representation invariant: items is non-empty; status is PAID iff the payments contain a
 * confirmed payment; shippingAddress and finalAmount are both set or both unset, and always set
 * when the order is paid.
 */
public class Order {

    private final Id<Order> id;
    private final Id<Account> ownerId;
    private final List<OrderItem> items;
    private AddressDetails shippingAddress;
    private Money finalAmount;
    private OrderStatus status;
    private final List<Payment> payments = new ArrayList<>();
    private final Instant createdAt;

    private Order(Id<Order> id, Id<Account> ownerId, List<OrderItem> items, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
        this.items = new ArrayList<>(items);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.status = OrderStatus.UNPAID;
    }

    /**
     * Creates an unpaid order (BR-34).
     *
     * @param id        identity
     * @param ownerId   customer who owns the order
     * @param items     snapshots of the purchased rows
     * @param createdAt creation time
     * @return the order
     * @throws EmptyCartException if there are no items
     */
    public static Order create(Id<Order> id, Id<Account> ownerId, List<OrderItem> items,
                               Instant createdAt) {
        if (items.isEmpty()) {
            throw new EmptyCartException();
        }
        Order order = new Order(id, ownerId, items, createdAt);
        order.checkRep();
        return order;
    }

    /**
     * Sets the shipping address snapshot and fixes the final amount (BR-33).
     *
     * <p>MODIFIES: this. EFFECTS: shippingAddress and finalAmount are set.
     *
     * @param address address snapshot
     * @throws AlreadyPaidException if the order is already paid
     */
    public void attachShippingAddress(AddressDetails address) {
        requireUnpaid();
        this.shippingAddress = Objects.requireNonNull(address, "address");
        this.finalAmount = calculateFinalAmount();
        checkRep();
    }

    /**
     * Computes the final amount as the sum of the rows; the customer cannot change it (BR-33).
     *
     * @return the sum of all subtotals
     */
    public Money calculateFinalAmount() {
        Money total = Money.zero(items.get(0).unitPrice().currency());
        for (OrderItem item : items) {
            total = total.plus(item.subtotal());
        }
        return total;
    }

    /**
     * Checks that a payment may start.
     *
     * @throws AlreadyPaidException if the order is paid (BR-37)
     * @throws ValidationException  if no shipping address has been selected yet
     */
    public void ensurePayable() {
        requireUnpaid();
        if (shippingAddress == null || finalAmount == null) {
            throw new ValidationException("shippingAddress", "must be selected before payment");
        }
    }

    /**
     * Records a payment confirmed by the gateway and marks the order paid (BR-35).
     *
     * <p>MODIFIES: this. EFFECTS: on success adds a confirmed payment and the status becomes
     * PAID; on exception nothing is recorded (BR-39).
     *
     * @param paymentId        identity of the payment
     * @param reportedAmount   amount reported by the gateway
     * @param gatewayReference gateway reference
     * @param at               recording time
     * @return the recorded payment
     * @throws AlreadyPaidException    if the order is already paid
     * @throws AmountMismatchException if the amount differs from the final amount
     */
    public Payment recordConfirmedPayment(Id<Payment> paymentId, Money reportedAmount,
                                          String gatewayReference, Instant at) {
        ensurePayable();
        if (!reportedAmount.equals(finalAmount)) {
            throw new AmountMismatchException(finalAmount, reportedAmount);
        }
        Payment payment = Payment.confirmed(paymentId, reportedAmount, gatewayReference, at);
        payments.add(payment);
        markPaid();
        checkRep();
        return payment;
    }

    /**
     * Records a declined payment; the order stays unpaid and may be paid again (BR-36).
     *
     * @param paymentId        identity of the payment
     * @param attemptedAmount  amount of the attempt
     * @param gatewayReference gateway reference
     * @param at               recording time
     * @return the recorded failed payment
     * @throws AlreadyPaidException if the order is already paid
     */
    public Payment recordDeclinedPayment(Id<Payment> paymentId, Money attemptedAmount,
                                         String gatewayReference, Instant at) {
        requireUnpaid();
        Payment payment = Payment.failed(paymentId, attemptedAmount, gatewayReference, at);
        payments.add(payment);
        checkRep();
        return payment;
    }

    public boolean isPaid() {
        return status == OrderStatus.PAID;
    }

    public boolean isOwnedBy(Id<Account> accountId) {
        return ownerId.equals(accountId);
    }

    public boolean containsProduct(Id<Product> productId) {
        return items.stream().anyMatch(item -> item.productId().equals(productId));
    }

    public Id<Order> getId() {
        return id;
    }

    public Id<Account> getOwnerId() {
        return ownerId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public Optional<AddressDetails> getShippingAddress() {
        return Optional.ofNullable(shippingAddress);
    }

    public Optional<Money> getFinalAmount() {
        return Optional.ofNullable(finalAmount);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(new ArrayList<>(payments));
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    private void markPaid() {
        this.status = OrderStatus.PAID;
    }

    private void requireUnpaid() {
        if (isPaid()) {
            throw new AlreadyPaidException(id);
        }
    }

    private void checkRep() {
        assert !items.isEmpty() : "an order needs at least one item";
        assert isPaid() == payments.stream().anyMatch(Payment::isConfirmed)
                : "status must match the confirmed payments";
        assert (shippingAddress == null) == (finalAmount == null)
                : "address and final amount are set together";
        assert !isPaid() || finalAmount != null : "a paid order needs a final amount";
    }
}
