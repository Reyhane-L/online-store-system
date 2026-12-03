package com.onlinestore.model.account;

import com.onlinestore.model.shared.DomainException;

/** Credentials match no account (login error). It never reveals which part was wrong (BR-08). */
public class AuthenticationFailedException extends DomainException {

    private static final long serialVersionUID = 1L;

    /** Creates the exception. */
    public AuthenticationFailedException() {
        super("AUTHENTICATION_FAILED", "Authentication failed");
    }
}
