package com.onlinestore.cli;

import com.onlinestore.model.account.AuthenticationFailedException;
import com.onlinestore.model.account.ContactType;
import com.onlinestore.model.account.DuplicateAccountException;
import com.onlinestore.model.account.UnknownContactException;
import com.onlinestore.model.cart.EmptyCartException;
import com.onlinestore.model.cart.InsufficientStockException;
import com.onlinestore.model.cart.UnavailableProductException;
import com.onlinestore.model.catalog.NegativeStockException;
import com.onlinestore.model.ordering.AlreadyPaidException;
import com.onlinestore.model.ordering.AmountMismatchException;
import com.onlinestore.model.review.PurchaseRequiredException;
import com.onlinestore.model.shared.AccessDeniedException;
import com.onlinestore.model.shared.DomainException;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.model.shared.ValidationException;

/** Turns domain exceptions (the "notices" of the domain stories) into user-facing text. */
public final class ErrorMessages {

    private static final String PREFIX = "Error: ";
    private static final ErrorCatalog CATALOG = createCatalog();

    private ErrorMessages() {
    }

    /**
     * Describes a domain error for the user.
     *
     * @param error the exception
     * @return a readable message
     */
    public static String describe(DomainException error) {
        return PREFIX + CATALOG.textFor(error);
    }

    private static ErrorCatalog createCatalog() {
        ErrorCatalog catalog = new ErrorCatalog("The operation was rejected.");
        registerAccountErrors(catalog);
        registerShoppingErrors(catalog);
        registerGeneralErrors(catalog);
        return catalog;
    }

    private static void registerAccountErrors(ErrorCatalog catalog) {
        catalog.register(DuplicateAccountException.class,
                        error -> error.getContactType() == ContactType.EMAIL
                                ? "This e-mail is already registered."
                                : "This phone number is already registered.")
                .register(AuthenticationFailedException.class,
                        error -> "Login failed. Please check your credentials.")
                .register(UnknownContactException.class,
                        error -> error.getContactType() == ContactType.EMAIL
                                ? "No account is registered with this e-mail."
                                : "No account is registered with this phone number.");
    }

    private static void registerShoppingErrors(ErrorCatalog catalog) {
        catalog.register(InsufficientStockException.class,
                        error -> "Not enough stock: you asked for "
                                + error.getRequested().value() + " but only "
                                + error.getAvailable().value() + " are available.")
                .register(UnavailableProductException.class,
                        error -> "This product is not available.")
                .register(EmptyCartException.class, error -> "Your cart is empty.")
                .register(NegativeStockException.class,
                        error -> "The stock cannot become negative (current stock "
                                + error.getCurrent().value() + ", change "
                                + error.getRequestedDelta() + ").")
                .register(AmountMismatchException.class,
                        error -> "The paid amount does not match the order amount. "
                                + "Payment not recorded.")
                .register(AlreadyPaidException.class,
                        error -> "This order has already been paid.")
                .register(PurchaseRequiredException.class,
                        error -> "You can only review products you have bought.");
    }

    private static void registerGeneralErrors(ErrorCatalog catalog) {
        catalog.register(AccessDeniedException.class, error -> "Access denied.")
                .register(NotFoundException.class,
                        error -> error.getEntityType() + " was not found.")
                .register(ValidationException.class,
                        error -> "Invalid " + error.getField() + " - " + error.getReason()
                                + ".");
    }
}
