package com.onlinestore.model.shared;

/**
 * Root of all business-rule violations. Every subclass corresponds to one "notice" of the
 * domain stories. It carries no user-interface text; the CLI layer turns it into a message.
 */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    /**
     * Creates a domain exception.
     *
     * @param code    stable machine-readable code
     * @param message technical description (not meant for end users)
     */
    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
