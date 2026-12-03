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

    private ErrorMessages() {
    }

    /**
     * Describes a domain error for the user.
     *
     * @param error the exception
     * @return a readable message
     */
    public static String describe(DomainException error) {
        String text = describeAccountError(error);
        if (text == null) {
            text = describeShoppingError(error);
        }
        if (text == null) {
            text = describeGeneralError(error);
        }
        return PREFIX + text;
    }

    private static String describeAccountError(DomainException error) {
        if (error instanceof DuplicateAccountException duplicate) {
            return duplicate.getContactType() == ContactType.EMAIL
                    ? "This e-mail is already registered."
                    : "This phone number is already registered.";
        }
        if (error instanceof AuthenticationFailedException) {
            return "Login failed. Please check your credentials.";
        }
        if (error instanceof UnknownContactException unknown) {
            return unknown.getContactType() == ContactType.EMAIL
                    ? "No account is registered with this e-mail."
                    : "No account is registered with this phone number.";
        }
        return null;
    }

    private static String describeShoppingError(DomainException error) {
        if (error instanceof InsufficientStockException stock) {
            return "Not enough stock: you asked for " + stock.getRequested().value()
                    + " but only " + stock.getAvailable().value() + " are available.";
        }
        if (error instanceof UnavailableProductException) {
            return "This product is not available.";
        }
        if (error instanceof EmptyCartException) {
            return "Your cart is empty.";
        }
        if (error instanceof NegativeStockException negative) {
            return "The stock cannot become negative (current stock "
                    + negative.getCurrent().value() + ", change " + negative.getRequestedDelta()
                    + ").";
        }
        if (error instanceof AmountMismatchException) {
            return "The paid amount does not match the order amount. Payment not recorded.";
        }
        if (error instanceof AlreadyPaidException) {
            return "This order has already been paid.";
        }
        if (error instanceof PurchaseRequiredException) {
            return "You can only review products you have bought.";
        }
        return null;
    }

    private static String describeGeneralError(DomainException error) {
        if (error instanceof AccessDeniedException) {
            return "Access denied.";
        }
        if (error instanceof NotFoundException notFound) {
            return notFound.getEntityType() + " was not found.";
        }
        if (error instanceof ValidationException invalid) {
            return "Invalid " + invalid.getField() + " - " + invalid.getReason() + ".";
        }
        return "The operation was rejected.";
    }
}
