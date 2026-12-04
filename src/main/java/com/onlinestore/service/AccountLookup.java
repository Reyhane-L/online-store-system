package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PhoneNumber;
import com.onlinestore.repository.AccountRepository;
import java.util.Optional;

/** Finds an account by its e-mail or phone identifier (login and recovery). */
public class AccountLookup {

    private final AccountRepository accounts;

    /**
     * Creates the lookup.
     *
     * @param accounts Account storage
     */
    public AccountLookup(AccountRepository accounts) {
        this.accounts = accounts;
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
        return accounts.findAll().stream()
                .filter(account -> account.getEmail().filter(email::equals).isPresent())
                .findFirst();
    }

    private Optional<Account> findByPhone(PhoneNumber phone) {
        return accounts.findAll().stream()
                .filter(account -> account.getPhone().filter(phone::equals).isPresent())
                .findFirst();
    }
}
