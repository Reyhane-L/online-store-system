package com.onlinestore.model.review;

import com.onlinestore.model.shared.ValidationException;

/**
 * Review text: not empty and limited in length (BR-46).
 *
 * @param value the trimmed text
 */
public record ReviewText(String value) {

    public static final int MAX_LENGTH = 1000;

    /** Validates the text. */
    public ReviewText {
        if (value == null || value.isBlank()) {
            throw new ValidationException("text", "must not be empty");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new ValidationException("text", "must be at most " + MAX_LENGTH
                    + " characters");
        }
    }

    public static ReviewText of(String raw) {
        return new ReviewText(raw);
    }
}
