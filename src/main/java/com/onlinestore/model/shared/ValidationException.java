package com.onlinestore.model.shared;

/** Input validation or type-condition violation (e-mail, rating, product data, profile...). */
public class ValidationException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final String field;
    private final String reason;

    /**
     * Creates a validation failure.
     *
     * @param field  name of the offending field
     * @param reason why the value was rejected
     */
    public ValidationException(String field, String reason) {
        super("VALIDATION", field + ": " + reason);
        this.field = field;
        this.reason = reason;
    }

    public String getField() {
        return field;
    }

    public String getReason() {
        return reason;
    }
}
