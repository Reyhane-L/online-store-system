package com.onlinestore.model.shared;

import java.util.Objects;
import java.util.UUID;

/**
 * Typed identifier backed by a {@link UUID}. The type parameter exists only at compile time and
 * prevents mixing up the identifiers of different entities.
 *
 * @param value the underlying UUID
 * @param <T>   the entity type this identifier refers to
 */
public record Id<T>(UUID value) {

    /** Validates the UUID. */
    public Id {
        Objects.requireNonNull(value, "value");
    }

    /**
     * Generates a fresh random identifier.
     *
     * @param <T> entity type
     * @return a new identifier
     */
    public static <T> Id<T> newId() {
        return new Id<>(UUID.randomUUID());
    }

    /**
     * Wraps an existing UUID.
     *
     * @param value the UUID
     * @param <T>   entity type
     * @return the identifier
     */
    public static <T> Id<T> of(UUID value) {
        return new Id<>(value);
    }

    /**
     * Parses the textual form of an identifier.
     *
     * @param text UUID text
     * @param <T>  entity type
     * @return the identifier
     * @throws ValidationException if the text is not a valid UUID
     */
    public static <T> Id<T> parse(String text) {
        if (text == null) {
            throw new ValidationException("id", "must not be empty");
        }
        try {
            return new Id<>(UUID.fromString(text.trim()));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("id", "malformed identifier");
        }
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
