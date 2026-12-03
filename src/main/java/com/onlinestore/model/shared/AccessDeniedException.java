package com.onlinestore.model.shared;

/** The requester may not perform the operation or see the resource ("unauthorized access"). */
public class AccessDeniedException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final String reason;

    /**
     * Creates an access-denied failure.
     *
     * @param reason short technical reason
     */
    public AccessDeniedException(String reason) {
        super("ACCESS_DENIED", reason);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
