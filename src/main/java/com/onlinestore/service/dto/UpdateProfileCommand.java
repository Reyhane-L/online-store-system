package com.onlinestore.service.dto;

import java.util.Objects;
import java.util.Optional;

/**
 * Input of the profile edit form; absent fields stay unchanged.
 *
 * @param fullName new full name
 * @param email    new e-mail
 * @param phone    new phone number
 */
public record UpdateProfileCommand(Optional<String> fullName, Optional<String> email,
                                   Optional<String> phone) {

    /** Validates the parts. */
    public UpdateProfileCommand {
        Objects.requireNonNull(fullName, "fullName");
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(phone, "phone");
    }

    /**
     * Creates the command; null or blank values count as "unchanged".
     *
     * @param fullName name or null
     * @param email    e-mail or null
     * @param phone    phone or null
     * @return the command
     */
    public static UpdateProfileCommand of(String fullName, String email, String phone) {
        return new UpdateProfileCommand(Texts.optional(fullName), Texts.optional(email),
                Texts.optional(phone));
    }
}
