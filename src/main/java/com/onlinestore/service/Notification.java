package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PhoneNumber;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Outgoing message to a customer (registration, reset link, password / profile change, order
 * confirmation; BR-52).
 *
 * @param email      e-mail address of the receiver, if any
 * @param phone      phone number of the receiver, if any
 * @param type       kind of message
 * @param parameters message parameters (never passwords)
 */
public record Notification(Optional<EmailAddress> email, Optional<PhoneNumber> phone,
                           NotificationType type, Map<String, String> parameters) {

    /** Validates and copies the parts. */
    public Notification {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(phone, "phone");
        Objects.requireNonNull(type, "type");
        parameters = Map.copyOf(parameters);
    }

    /**
     * Addresses a message to an account.
     *
     * @param account    receiver
     * @param type       kind of message
     * @param parameters message parameters
     * @return the notification
     */
    public static Notification to(Account account, NotificationType type,
                                  Map<String, String> parameters) {
        return new Notification(account.getEmail(), account.getPhone(), type, parameters);
    }
}
