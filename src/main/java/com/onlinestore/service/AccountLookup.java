package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PhoneNumber;
import java.util.Optional;

/** Finds an account by its e-mail or phone identifier (login and recovery). */
public class AccountLookup {

    private final InMemoryDatabase database;

    /**
     * Creates the lookup.
     *
     * @param database storage to search
     */
    public AccountLookup(InMemoryDatabase database) {
        this.database = database;
    }

    /**
     * Finds the account an identifier belongs to.
     *
     * @param identifier e-mail or phone as typed
     * @return the account, or empty if the identifier is malformed or unregistered
     */
    public Optional<Account> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        if (EmailAddress.looksLikeEmail(identifier)) {
            return EmailAddress.isValid(identifier)
                    ? findByEmail(EmailAddress.of(identifier)) : Optional.empty();
        }
        return PhoneNumber.isValid(identifier)
                ? findByPhone(PhoneNumber.of(identifier)) : Optional.empty();
    }

    private Optional<Account> findByEmail(EmailAddress email) {
        return database.accounts().values().stream()
                .filter(account -> account.getEmail().filter(email::equals).isPresent())
                .findFirst();
    }

    private Optional<Account> findByPhone(PhoneNumber phone) {
        return database.accounts().values().stream()
                .filter(account -> account.getPhone().filter(phone::equals).isPresent())
                .findFirst();
    }
}
