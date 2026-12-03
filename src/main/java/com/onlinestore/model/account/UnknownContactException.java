package com.onlinestore.model.account;

import com.onlinestore.model.shared.DomainException;

/** Password recovery was requested for an unregistered e-mail / phone (unknown e-mail notice). */
public class UnknownContactException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final ContactType contactType;

    /**
     * Creates the exception.
     *
     * @param contactType kind of identifier that is unknown
     */
    public UnknownContactException(ContactType contactType) {
        super("UNKNOWN_CONTACT", "Unknown " + contactType);
        this.contactType = contactType;
    }

    public ContactType getContactType() {
        return contactType;
    }
}
