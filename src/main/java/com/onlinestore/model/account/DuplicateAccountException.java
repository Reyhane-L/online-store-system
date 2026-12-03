package com.onlinestore.model.account;

import com.onlinestore.model.shared.DomainException;

/** The e-mail or phone number is already registered (duplicate e-mail / phone notice). */
public class DuplicateAccountException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final ContactType contactType;

    /**
     * Creates the exception.
     *
     * @param contactType which identifier is duplicated
     */
    public DuplicateAccountException(ContactType contactType) {
        super("DUPLICATE_ACCOUNT", "Duplicate " + contactType);
        this.contactType = contactType;
    }

    public ContactType getContactType() {
        return contactType;
    }
}
