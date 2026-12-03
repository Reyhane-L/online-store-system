package com.onlinestore.model.account;

import com.onlinestore.model.shared.Id;
import java.time.Instant;
import java.util.Objects;

/**
 * Login session; opening it is "opening the customer area", closing it is "logging out".
 *
 * <p>Abstraction function: AF(this) = the session {@code id} of account {@code accountId},
 * active from {@code openedAt} until {@code closedAt} (still active if null).
 *
 * <p>Representation invariant: id, accountId, openedAt non-null; closedAt is null or not
 * before openedAt.
 */
public class AuthSession {

    private final Id<AuthSession> id;
    private final Id<Account> accountId;
    private final Instant openedAt;
    private Instant closedAt;

    private AuthSession(Id<AuthSession> id, Id<Account> accountId, Instant openedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.accountId = Objects.requireNonNull(accountId, "accountId");
        this.openedAt = Objects.requireNonNull(openedAt, "openedAt");
    }

    /**
     * Opens a session.
     *
     * @param id        identity
     * @param accountId signed-in account
     * @param openedAt  opening time
     * @return the active session
     */
    public static AuthSession open(Id<AuthSession> id, Id<Account> accountId, Instant openedAt) {
        AuthSession session = new AuthSession(id, accountId, openedAt);
        session.checkRep();
        return session;
    }

    /**
     * Closes the session (idempotent).
     *
     * <p>MODIFIES: this. EFFECTS: the session is no longer active.
     *
     * @param closedAt closing time
     */
    public void close(Instant closedAt) {
        if (this.closedAt == null) {
            this.closedAt = Objects.requireNonNull(closedAt, "closedAt");
        }
        checkRep();
    }

    public boolean isActive() {
        return closedAt == null;
    }

    public Id<AuthSession> getId() {
        return id;
    }

    public Id<Account> getAccountId() {
        return accountId;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    private void checkRep() {
        assert closedAt == null || !closedAt.isBefore(openedAt) : "closed before opened";
    }
}
