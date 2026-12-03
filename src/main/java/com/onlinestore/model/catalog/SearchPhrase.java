package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.ValidationException;
import java.util.Locale;

/**
 * Validated search text (BR-19). Matching is case-insensitive over name and description (Q9).
 *
 * @param text the trimmed phrase
 */
public record SearchPhrase(String text) {

    public static final int MAX_LENGTH = 100;

    /** Validates the phrase. */
    public SearchPhrase {
        if (text == null || text.isBlank()) {
            throw new ValidationException("phrase", "must not be empty");
        }
        text = text.trim();
        if (text.length() > MAX_LENGTH) {
            throw new ValidationException("phrase", "must be at most " + MAX_LENGTH
                    + " characters");
        }
    }

    public static SearchPhrase of(String raw) {
        return new SearchPhrase(raw);
    }

    /**
     * Tells whether a product matches the phrase.
     *
     * @param product product to test
     * @return true if name or description contains the phrase
     */
    public boolean matches(Product product) {
        String needle = text.toLowerCase(Locale.ROOT);
        return product.getName().toLowerCase(Locale.ROOT).contains(needle)
                || product.getDescription().toLowerCase(Locale.ROOT).contains(needle);
    }
}
