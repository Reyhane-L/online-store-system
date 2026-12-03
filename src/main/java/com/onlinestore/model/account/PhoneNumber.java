package com.onlinestore.model.account;

import com.onlinestore.model.shared.ValidationException;
import java.util.regex.Pattern;

/**
 * Valid mobile phone number (BR-02): optional leading plus followed by 10 to 15 digits.
 * Spaces, dashes and parentheses are removed during normalisation.
 *
 * @param value the normalised number
 */
public record PhoneNumber(String value) {

    private static final Pattern PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final String SEPARATORS = "[\\s\\-()]";

    /** Normalises and validates the number. */
    public PhoneNumber {
        value = normalize(value);
        if (!PATTERN.matcher(value).matches()) {
            throw new ValidationException("phone", "invalid number");
        }
    }

    /**
     * Parses a phone number.
     *
     * @param raw user input
     * @return the number
     * @throws ValidationException if the number is invalid
     */
    public static PhoneNumber of(String raw) {
        return new PhoneNumber(raw);
    }

    public static boolean isValid(String raw) {
        return PATTERN.matcher(normalize(raw)).matches();
    }

    private static String normalize(String raw) {
        return raw == null ? "" : raw.replaceAll(SEPARATORS, "");
    }
}
