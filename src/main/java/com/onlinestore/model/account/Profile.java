package com.onlinestore.model.account;

import com.onlinestore.model.shared.ValidationException;
import java.util.Objects;
import java.util.Optional;

/**
 * Editable profile information of a customer (BR-13). In this version it only holds the full
 * name; the exact fields are not specified by DS-13. Replaced as a whole when edited.
 *
 * @param fullName the full name, if known
 */
public record Profile(Optional<String> fullName) {

    /** Validates the optional name. */
    public Profile {
        Objects.requireNonNull(fullName, "fullName");
        fullName = fullName.map(String::trim);
        if (fullName.isPresent() && fullName.get().isEmpty()) {
            throw new ValidationException("fullName", "must not be empty");
        }
    }

    /**
     * Creates a profile with a name.
     *
     * @param fullName non-empty name
     * @return the profile
     */
    public static Profile of(String fullName) {
        return new Profile(Optional.ofNullable(fullName));
    }

    /**
     * Creates a profile without any information.
     *
     * @return the empty profile
     */
    public static Profile empty() {
        return new Profile(Optional.empty());
    }
}
