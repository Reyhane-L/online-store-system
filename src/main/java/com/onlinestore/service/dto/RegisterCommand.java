package com.onlinestore.service.dto;

import java.util.Objects;
import java.util.Optional;

/**
 * Input of the registration form.
 *
 * @param email    optional e-mail
 * @param phone    optional phone number
 * @param password chosen password
 */
public record RegisterCommand(Optional<String> email, Optional<String> phone, String password) {

    /** Validates the parts. */
    public RegisterCommand {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(phone, "phone");
    }

    /**
     * Creates the command; blank e-mail or phone count as absent.
     *
     * @param email    e-mail or null
     * @param phone    phone or null
     * @param password password as typed
     * @return the command
     */
    public static RegisterCommand of(String email, String phone, String password) {
        return new RegisterCommand(Texts.optional(email), Texts.optional(phone), password);
    }
}
