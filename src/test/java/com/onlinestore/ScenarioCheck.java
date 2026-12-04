package com.onlinestore;

import com.onlinestore.app.ServiceRegistry;
import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.account.AuthenticationFailedException;
import com.onlinestore.model.account.DuplicateAccountException;
import com.onlinestore.model.account.UnknownContactException;
import com.onlinestore.model.address.Address;
import com.onlinestore.model.cart.EmptyCartException;
import com.onlinestore.model.cart.InsufficientStockException;
import com.onlinestore.model.cart.UnavailableProductException;
import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.catalog.NegativeStockException;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.catalog.SortOrder;
import com.onlinestore.model.ordering.AlreadyPaidException;
import com.onlinestore.model.ordering.AmountMismatchException;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.ordering.OrderStatus;
import com.onlinestore.model.review.PurchaseRequiredException;
import com.onlinestore.model.shared.AccessDeniedException;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.model.shared.ValidationException;
import com.onlinestore.service.Notification;
import com.onlinestore.service.dto.AddressForm;
import com.onlinestore.service.dto.CartView;
import com.onlinestore.service.dto.CheckoutDraft;
import com.onlinestore.service.dto.GatewayStatus;
import com.onlinestore.service.dto.LoginCommand;
import com.onlinestore.service.dto.OrderDetails;
import com.onlinestore.service.dto.PaymentInstruction;
import com.onlinestore.service.dto.PaymentOutcome;
import com.onlinestore.service.dto.PaymentResult;
import com.onlinestore.service.dto.ProductFilterForm;
import com.onlinestore.service.dto.ProductForm;
import com.onlinestore.service.dto.ProductSummary;
import com.onlinestore.service.dto.RegisterCommand;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.Currency;
import java.util.List;

/**
 * Dependency-free scenario check of the business rules. Run with assertions enabled:
 * {@code java -ea -cp target/classes:target/test-classes com.onlinestore.ScenarioCheck}.
 */
public final class ScenarioCheck {

    private static final Currency USD = Currency.getInstance("USD");
    private static int passed;

    private final ServiceRegistry registry =
            ServiceRegistry.createInMemory(Clock.systemUTC(), USD);
    private Id<Account> admin;
    private Id<Category> category;

    private ScenarioCheck() {
    }

    public static void main(String[] args) {
        ScenarioCheck check = new ScenarioCheck();
        check.admin = check.registry.bootstrap().createAdministrator("admin@shop.com", "adminpw");
        check.category = check.registry.bootstrap().createCategory("Electronics");
        check.accounts();
        check.passwordRecovery();
        check.catalog();
        check.cartAndCheckoutAndPayment();
        check.reviewsAndInventory();
        System.out.println("All " + passed + " checks passed.");
    }

    private void accounts() {
        registry.authentication().register(RegisterCommand.of("ann@x.com", null, "pw"));
        expect(DuplicateAccountException.class, "BR-04 duplicate e-mail", () ->
                registry.authentication().register(RegisterCommand.of("ANN@x.com", null, "pw")));
        expect(ValidationException.class, "BR-01 bad e-mail", () ->
                registry.authentication().register(RegisterCommand.of("nope", null, "pw")));
        expect(ValidationException.class, "BR-06 no identifier", () ->
                registry.authentication().register(RegisterCommand.of(null, null, "pw")));
        expect(ValidationException.class, "BR-03 empty password", () ->
                registry.authentication().register(RegisterCommand.of("b@x.com", null, "")));
        registry.authentication().register(RegisterCommand.of(null, "09121234567", "pw"));
        expect(DuplicateAccountException.class, "BR-05 duplicate phone", () ->
                registry.authentication().register(RegisterCommand.of(null, "0912 123 4567",
                        "pw")));
        expect(AuthenticationFailedException.class, "BR-08 wrong password", () ->
                registry.authentication().login(new LoginCommand("ann@x.com", "bad")));
        expect(AuthenticationFailedException.class, "BR-08 unknown user", () ->
                registry.authentication().login(new LoginCommand("zed@x.com", "pw")));
        expect(ValidationException.class, "BR-09 empty identifier", () ->
                registry.authentication().login(new LoginCommand("", "pw")));
        Id<AuthSession> session =
                registry.authentication().login(new LoginCommand("09121234567", "pw"));
        check(registry.authentication().resolveActor(session) != null, "login by phone");
        registry.authentication().logout(session);
        expect(AccessDeniedException.class, "BR-10 closed session", () ->
                registry.authentication().resolveActor(session));
    }

    private void passwordRecovery() {
        expect(UnknownContactException.class, "BR-11 unknown contact", () ->
                registry.passwordRecovery().requestReset("ghost@x.com"));
        registry.notifications().clear();
        registry.passwordRecovery().requestReset("ann@x.com");
        Notification message = registry.notifications().getSent().get(0);
        String token = message.parameters().get("token");
        check(registry.passwordRecovery().isResetLinkUsable(token), "fresh link usable");
        registry.passwordRecovery().resetPassword(token, "newpw");
        registry.authentication().login(new LoginCommand("ann@x.com", "newpw"));
        check(!registry.passwordRecovery().isResetLinkUsable(token), "link is single-use");
        expect(ValidationException.class, "reused link rejected", () ->
                registry.passwordRecovery().resetPassword(token, "other"));
        expect(AuthenticationFailedException.class, "old password no longer works", () ->
                registry.authentication().login(new LoginCommand("ann@x.com", "pw")));
    }

    private Id<Product> product(String name, String price, int stock, String brand) {
        return registry.productManagement().createProduct(admin, ProductForm.of(name, "desc "
                + name, new BigDecimal(price), List.of(), category, brand, stock));
    }

    private void catalog() {
        Id<Product> cheap = product("Cable", "5.00", 100, "Acme");
        product("Phone", "500.00", 3, "Zeta");
        Id<Product> hidden = product("Old radio", "20.00", 1, "Acme");
        check(registry.catalogQuery().browseProducts().size() == 3, "browse lists products");
        registry.productManagement().deactivateProduct(admin, hidden);
        check(registry.catalogQuery().browseProducts().size() == 2, "BR-17 inactive hidden");
        List<ProductSummary> sorted = registry.catalogQuery().filterAndSort(null,
                ProductFilterForm.none(), SortOrder.MOST_EXPENSIVE);
        check(sorted.get(0).name().equals("Phone"), "BR-22 sort most expensive");
        check(registry.catalogQuery().searchProducts("CABLE").size() == 1, "BR-19 search");
        check(registry.catalogQuery().searchProducts("zzz").isEmpty(), "BR-24 empty search ok");
        check(registry.catalogQuery().filterAndSort(null, ProductFilterForm.of(null,
                new BigDecimal("100"), null, null, null, false), null).size() == 1,
                "BR-20 min price filter");
        expect(ValidationException.class, "BR-20 min > max", () ->
                registry.catalogQuery().filterAndSort(null, ProductFilterForm.of(null,
                        new BigDecimal("9"), new BigDecimal("1"), null, null, false), null));
        expect(NotFoundException.class, "inactive details hidden", () ->
                registry.catalogQuery().viewProductDetails(hidden));
        check(registry.catalogQuery().viewProductDetails(cheap).stock() == 100,
                "BR-51 details");
        expect(AccessDeniedException.class, "BR-42 customer cannot create product", () ->
                registry.productManagement().createProduct(customer("c0@x.com"),
                        ProductForm.of("X", "d", BigDecimal.ONE, List.of(), category, null, 1)));
        expect(ValidationException.class, "BR-18 negative price", () -> product("Bad", "-1", 1,
                null));
    }

    private Id<Account> customer(String email) {
        return registry.authentication().register(RegisterCommand.of(email, null, "pw"));
    }

    private AddressForm address() {
        return new AddressForm("Ann", "09121234567", "Iran", "Tehran", "Main St 1", "12345",
                "Home");
    }

    private void cartAndCheckoutAndPayment() {
        Id<Account> ann = customer("buyer@x.com");
        Id<Account> eve = customer("eve@x.com");
        Id<Product> phone = registry.catalogQuery().browseProducts().stream()
                .filter(p -> p.name().equals("Phone")).findFirst().orElseThrow().id();
        expect(EmptyCartException.class, "BR-31 empty cart checkout", () ->
                registry.checkout().startCheckout(ann));
        registry.cart().addToCart(ann, phone, 1);
        CartView cart = registry.cart().addToCart(ann, phone, 1);
        check(cart.itemCount() == 1 && cart.items().get(0).quantity() == 2,
                "BR-26 same product merges");
        check(cart.totalPrice().equals(Money.of(new BigDecimal("1000"), USD)),
                "BR-28 total computed");
        expect(InsufficientStockException.class, "BR-25 over stock (merged)", () ->
                registry.cart().addToCart(ann, phone, 2));
        expect(ValidationException.class, "BR-27 quantity below one", () ->
                registry.cart().changeItemQuantity(ann, cart.items().get(0).itemId(), 0));
        CheckoutDraft draft = registry.checkout().startCheckout(ann);
        Id<Order> orderId = draft.orderId();
        expect(ValidationException.class, "payment needs an address", () ->
                registry.payment().startPayment(ann, orderId));
        Id<Address> annAddress = registry.addressBook().addAddress(ann, address()).id();
        Id<Address> eveAddress = registry.addressBook().addAddress(eve, address()).id();
        expect(NotFoundException.class, "BR-16 foreign address", () ->
                registry.checkout().selectShippingAddress(ann, orderId, eveAddress));
        OrderDetails details = registry.checkout().selectShippingAddress(ann, orderId,
                annAddress);
        check(details.status() == OrderStatus.UNPAID, "BR-34 new order unpaid");
        check(details.finalAmount().orElseThrow().amount().intValue() == 1000,
                "BR-33 final amount");
        expect(AccessDeniedException.class, "BR-40 other customer's order", () ->
                registry.customerOrders().viewMyOrder(eve, orderId));
        expect(AccessDeniedException.class, "BR-42 customer cannot list all orders", () ->
                registry.adminOrders().listOrders(ann, null));

        PaymentInstruction first = registry.payment().startPayment(ann, orderId);
        PaymentResult declined = registry.payment().handleGatewayNotification(
                registry.paymentGateway().simulateNotification(first.gatewayReference(),
                        GatewayStatus.DECLINED, first.amount()));
        check(declined.outcome() == PaymentOutcome.FAILED
                && declined.orderStatus() == OrderStatus.UNPAID, "BR-36 declined stays unpaid");
        PaymentInstruction retry = registry.payment().startPayment(ann, orderId);
        Money wrong = first.amount().plus(Money.of(BigDecimal.ONE, USD));
        expect(AmountMismatchException.class, "BR-35/39 wrong amount", () ->
                registry.payment().handleGatewayNotification(
                        registry.paymentGateway().simulateNotification(
                                retry.gatewayReference(), GatewayStatus.CONFIRMED, wrong)));
        check(registry.customerOrders().viewMyOrder(ann, orderId).status()
                == OrderStatus.UNPAID, "mismatch leaves order unpaid");
        PaymentResult paid = registry.payment().handleGatewayNotification(
                registry.paymentGateway().simulateNotification(retry.gatewayReference(),
                        GatewayStatus.CONFIRMED, retry.amount()));
        check(paid.orderStatus() == OrderStatus.PAID, "BR-35 exact payment marks paid");
        expect(AlreadyPaidException.class, "BR-37 pay again", () ->
                registry.payment().startPayment(ann, orderId));
        expect(AlreadyPaidException.class, "BR-37 confirm again", () ->
                registry.payment().handleGatewayNotification(
                        registry.paymentGateway().simulateNotification(
                                retry.gatewayReference(), GatewayStatus.CONFIRMED,
                                retry.amount())));
        check(registry.adminOrders().viewOrder(admin, orderId).payments().size() == 2,
                "admin sees both attempts");
        check(registry.adminOrders().viewOrder(admin, orderId).payments().get(0)
                .maskedReference().startsWith("****"), "payment reference masked");

        registry.productManagement().updateProduct(admin, phone, ProductForm.of("Phone X", "d",
                new BigDecimal("999"), List.of(), category, "Zeta", null));
        check(registry.customerOrders().viewMyOrder(ann, orderId).items().get(0).unitPrice()
                .amount().intValue() == 500, "BR-50 order keeps price snapshot");
        registry.cart().clearCart(ann);
        check(registry.cart().viewCart(ann).empty(), "BR-30 cleared cart");
        Id<Product> cable = registry.catalogQuery().browseProducts().get(0).id();
        registry.cart().addToCart(eve, cable, 1);
        registry.productManagement().deactivateProduct(admin, cable);
        expect(UnavailableProductException.class, "BR-32 product gone at checkout", () ->
                registry.checkout().startCheckout(eve));
    }

    private void reviewsAndInventory() {
        Id<Account> buyer = registry.authentication().register(
                RegisterCommand.of("x1@x.com", null, "pw"));
        Id<Account> ann = loginIdOf("buyer@x.com");
        Id<Product> phone = registry.catalogQuery().browseProducts().get(0).id();
        expect(PurchaseRequiredException.class, "BR-45 review without purchase", () ->
                registry.reviews().submitReview(buyer, phone, "great", 5));
        expect(ValidationException.class, "BR-21 rating out of range", () ->
                registry.reviews().submitReview(ann, phone, "great", 6));
        registry.reviews().submitReview(ann, phone, "great", 5);
        registry.reviews().submitReview(ann, phone, null, 4);
        check(registry.catalogQuery().viewProductDetails(phone).averageRating().orElseThrow()
                .compareTo(new BigDecimal("4.50")) == 0, "BR-47 average updated");
        check(registry.reviews().listReviews(phone).size() == 2, "BR-48 reviews listed");
        expect(NegativeStockException.class, "BR-43 negative stock", () ->
                registry.inventory().changeStock(admin, phone, -50));
        check(registry.inventory().changeStock(admin, phone, 7).quantity() == 10,
                "stock increment");
        expect(AccessDeniedException.class, "BR-42 customer cannot change stock", () ->
                registry.inventory().changeStock(ann, phone, 1));
    }

    private Id<Account> loginIdOf(String email) {
        Id<AuthSession> session =
                registry.authentication().login(new LoginCommand(email, "pw"));
        return registry.authentication().resolveActor(session);
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
        System.out.println("  ok  " + name);
    }

    private static void expect(Class<? extends RuntimeException> type, String name,
                               Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) {
                passed++;
                System.out.println("  ok  " + name);
                return;
            }
            throw new AssertionError("FAILED: " + name + " threw " + e, e);
        }
        throw new AssertionError("FAILED: " + name + " did not throw");
    }
}
