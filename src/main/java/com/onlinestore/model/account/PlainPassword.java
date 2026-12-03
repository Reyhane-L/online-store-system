package com.onlinestore.model.account;

import com.onlinestore.model.shared.ValidationException;

/**
 * Password exactly as typed by the user (BR-03, BR-09). Short-lived secret: it is never stored
 * and never printed.
 *
 * @param value the clear-text password
 */
public record PlainPassword(String value) {

    private static final String MASK = "********";

    /** Rejects empty passwords. */
    public PlainPassword {
        if (value == null || value.isEmpty()) {
            throw new ValidationException("password", "must not be empty");
        }
    }

    public static PlainPassword of(String raw) {
        return new PlainPassword(raw);
    }

    @Override
    public String toString() {
        return MASK;
    }
}
