package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.ContactType;
import com.onlinestore.model.account.DuplicateAccountException;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PhoneNumber;
import com.onlinestore.repository.AccountRepository;

/** Ensures that an e-mail or phone number belongs to at most one account (BR-04, BR-05). */
final class ContactGuard {

    private ContactGuard() {
    }

    /**
     * Checks that no other account uses the given identifiers.
     *
     * @param accounts accounts to search
     * @param email    e-mail to check or null
     * @param phone    phone to check or null
     * @param owner    account that may keep its own identifiers, or null for a new account
     * @throws DuplicateAccountException if another account already uses one of them
     */
    static void requireUnique(AccountRepository accounts, EmailAddress email, PhoneNumber phone,
                              Account owner) {
        for (Account other : accounts.findAll()) {
            if (other == owner) {
                continue;
            }
            if (email != null && other.getEmail().filter(email::equals).isPresent()) {
                throw new DuplicateAccountException(ContactType.EMAIL);
            }
            if (phone != null && other.getPhone().filter(phone::equals).isPresent()) {
                throw new DuplicateAccountException(ContactType.PHONE);
            }
        }
    }
}
