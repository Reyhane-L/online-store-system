package com.onlinestore.cli;

import com.onlinestore.model.address.AddressDetails;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.service.InMemoryNotificationSender;
import com.onlinestore.service.Notification;
import com.onlinestore.service.dto.AddressView;
import com.onlinestore.service.dto.CartItemView;
import com.onlinestore.service.dto.CartView;
import com.onlinestore.service.dto.CategoryView;
import com.onlinestore.service.dto.OrderDetails;
import com.onlinestore.service.dto.OrderItemView;
import com.onlinestore.service.dto.OrderSummary;
import com.onlinestore.service.dto.PaymentView;
import com.onlinestore.service.dto.ProductDetails;
import com.onlinestore.service.dto.ProductSummary;
import com.onlinestore.service.dto.ProfileView;
import com.onlinestore.service.dto.ReviewView;
import com.onlinestore.service.dto.StockView;
import java.util.List;

/** Formats and prints the views returned by the service layer. */
public class ViewPrinter {

    private static final int SHORT_ID_LENGTH = 8;
    private static final String NOT_SET = "-";

    private final ConsoleIO io;

    /**
     * Creates the printer.
     *
     * @param io console to print on
     */
    public ViewPrinter(ConsoleIO io) {
        this.io = io;
    }

    public void printProductList(List<ProductSummary> products) {
        if (products.isEmpty()) {
            io.println("No products found.");
            return;
        }
        for (ProductSummary product : products) {
            io.println("  " + describeProduct(product));
        }
    }

    /**
     * Describes a product row in one line.
     *
     * @param product the summary
     * @return text such as "Laptop - 999.00 USD - rating 4.50 - in stock"
     */
    public String describeProduct(ProductSummary product) {
        String rating = product.averageRating().map(r -> "rating " + r).orElse("no ratings");
        String availability = product.available() ? "in stock" : "unavailable";
        return product.name() + " - " + formatMoney(product.price()) + " - " + rating + " - "
                + availability;
    }

    public void printProductDetails(ProductDetails details) {
        io.println("--- " + details.name() + " ---");
        io.println("Description : " + details.description());
        io.println("Price       : " + formatMoney(details.price()));
        io.println("Category    : " + details.categoryName());
        io.println("In stock    : " + details.stock());
        io.println("Images      : " + (details.images().isEmpty() ? NOT_SET
                : String.join(", ", details.images())));
        io.println("Rating      : " + details.averageRating().map(r -> r + " (" 
                + details.ratingCount() + " ratings)").orElse("no ratings yet"));
        printReviews(details.reviews());
    }

    public void printReviews(List<ReviewView> reviews) {
        if (reviews.isEmpty()) {
            io.println("No reviews yet.");
            return;
        }
        io.println("Reviews:");
        for (ReviewView review : reviews) {
            io.println("  [" + review.rating() + "/5] " + review.text().orElse("(no text)"));
        }
    }

    public void printCategories(List<CategoryView> categories) {
        if (categories.isEmpty()) {
            io.println("No categories available.");
            return;
        }
        categories.forEach(category -> io.println("  - " + category.name()));
    }

    public void printCart(CartView cart) {
        if (cart.empty()) {
            io.println("Your cart is empty.");
            return;
        }
        io.println("Your cart:");
        for (CartItemView item : cart.items()) {
            io.println("  " + describeCartItem(item));
        }
        io.println("Total: " + formatMoney(cart.totalPrice()));
    }

    /**
     * Describes a cart row in one line.
     *
     * @param item the cart row
     * @return text such as "Laptop x 2 @ 999.00 USD = 1998.00 USD"
     */
    public String describeCartItem(CartItemView item) {
        return item.productName() + " x " + item.quantity() + " @ "
                + formatMoney(item.unitPrice()) + " = " + formatMoney(item.subtotal());
    }

    public void printAddresses(List<AddressView> addresses) {
        if (addresses.isEmpty()) {
            io.println("Your address book is empty.");
            return;
        }
        addresses.forEach(address -> io.println("  " + describeAddress(address)));
    }

    /**
     * Describes an address in one line.
     *
     * @param address the address view
     * @return readable text, marked when it is the default
     */
    public String describeAddress(AddressView address) {
        return address.label() + (address.defaultAddress() ? " [default]" : "") + ": "
                + address.recipientName() + ", " + address.streetAddress() + ", "
                + address.city() + ", " + address.country() + " " + address.postalCode()
                + ", tel " + address.phoneNumber();
    }

    public void printProfile(ProfileView profile) {
        io.println("Full name : " + profile.fullName().orElse(NOT_SET));
        io.println("E-mail    : " + profile.email().orElse(NOT_SET));
        io.println("Phone     : " + profile.phone().orElse(NOT_SET));
    }

    public void printOrderList(List<OrderSummary> orders) {
        if (orders.isEmpty()) {
            io.println("No orders found.");
            return;
        }
        orders.forEach(order -> io.println("  " + describeOrder(order)));
    }

    /**
     * Describes an order row in one line.
     *
     * @param order the order summary
     * @return readable text
     */
    public String describeOrder(OrderSummary order) {
        return "#" + shortId(order.orderId()) + " | " + order.createdAt() + " | "
                + order.status() + " | " + order.finalAmount().map(this::formatMoney)
                .orElse("amount not fixed yet") + " | " + order.itemCount() + " item(s)";
    }

    public void printOrderDetails(OrderDetails order) {
        io.println("Order #" + shortId(order.orderId()) + " - " + order.status());
        for (OrderItemView item : order.items()) {
            io.println("  " + item.productName() + " x " + item.quantity() + " @ "
                    + formatMoney(item.unitPrice()) + " = " + formatMoney(item.subtotal()));
        }
        io.println("Final amount : " + order.finalAmount().map(this::formatMoney)
                .orElse("not fixed yet (choose a shipping address)"));
        io.println("Ship to      : " + order.shippingAddress().map(this::formatDetails)
                .orElse("not chosen yet"));
        for (PaymentView payment : order.payments()) {
            io.println("  payment " + payment.status() + " " + formatMoney(payment.amount())
                    + " ref " + payment.maskedReference() + " at " + payment.recordedAt());
        }
    }

    public void printInventory(List<StockView> stock) {
        if (stock.isEmpty()) {
            io.println("No products in the inventory.");
            return;
        }
        stock.forEach(row -> io.println("  " + describeStock(row)));
    }

    /**
     * Describes an inventory row in one line.
     *
     * @param row the stock row
     * @return text such as "Laptop: 12 in stock"
     */
    public String describeStock(StockView row) {
        return row.productName() + ": " + row.quantity() + " in stock";
    }

    public void printNotifications(List<Notification> notifications) {
        for (Notification notification : notifications) {
            String receiver = notification.email().map(e -> e.value())
                    .orElse(notification.phone().map(p -> p.value()).orElse(NOT_SET));
            io.println("  [simulated message to " + receiver + "] " + notification.type()
                    + (notification.parameters().isEmpty() ? "" : " " 
                    + notification.parameters()));
        }
    }

    /**
     * Prints and then forgets the messages sent so far (simulated e-mail / SMS inbox).
     *
     * @param sender in-memory sender holding the messages
     */
    public void flushMessages(InMemoryNotificationSender sender) {
        List<Notification> sent = sender.getSent();
        if (!sent.isEmpty()) {
            io.println("Messages sent by the system:");
            printNotifications(sent);
            sender.clear();
        }
    }

    public String formatMoney(Money money) {
        return money.amount().toPlainString() + " " + money.currency().getCurrencyCode();
    }

    private String formatDetails(AddressDetails details) {
        return details.label() + ": " + details.recipientName() + ", " + details.streetAddress()
                + ", " + details.city() + ", " + details.country() + " " + details.postalCode()
                + ", tel " + details.phoneNumber().value();
    }

    private static String shortId(Id<?> id) {
        return id.toString().substring(0, SHORT_ID_LENGTH);
    }
}
