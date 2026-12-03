package com.onlinestore.model.account;

import com.onlinestore.model.shared.ValidationException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Valid, normalised (trimmed, lower-case) e-mail address (BR-01). The single place where
 * e-mail validation happens.
 *
 * @param value the normalised address
 */
public record EmailAddress(String value) {

    private static final Pattern PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Normalises and validates the address. */
    public EmailAddress {
        value = normalize(value);
        if (!PATTERN.matcher(value).matches()) {
            throw new ValidationException("email", "invalid format");
        }
    }

    /**
     * Parses an address.
     *
     * @param raw user input
     * @return the address
     * @throws ValidationException if the format is invalid
     */
    public static EmailAddress of(String raw) {
        return new EmailAddress(raw);
    }

    public static boolean isValid(String raw) {
        return PATTERN.matcher(normalize(raw)).matches();
    }

    /**
     * Cheap check used to decide whether an identifier is meant as an e-mail.
     *
     * @param raw identifier typed by the user
     * @return true if it contains an at sign
     */
    public static boolean looksLikeEmail(String raw) {
        return raw != null && raw.indexOf('@') >= 0;
    }

    private static String normalize(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
    }
}
