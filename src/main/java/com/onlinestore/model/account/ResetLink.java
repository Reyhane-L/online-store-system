package com.onlinestore.model.account;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.ValidationException;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Single-use, time-limited password recovery link (entity identified by its token).
 *
 * <p>Abstraction function: AF(this) = a link with the given token that lets the owner of
 * {@code accountId} choose a new password until it expires or is consumed.
 *
 * <p>Representation invariant: token is non-blank; accountId and issuedAt are non-null.
 */
public class ResetLink {

    private final String token;
    private final Id<Account> accountId;
    private final Instant issuedAt;
    private boolean consumed;

    private ResetLink(String token, Id<Account> accountId, Instant issuedAt) {
        this.token = Objects.requireNonNull(token, "token");
        this.accountId = Objects.requireNonNull(accountId, "accountId");
        this.issuedAt = Objects.requireNonNull(issuedAt, "issuedAt");
    }

    /**
     * Issues a new link.
     *
     * @param token     unguessable token
     * @param accountId owner of the link
     * @param issuedAt  issue time
     * @return the link
     */
    public static ResetLink issue(String token, Id<Account> accountId, Instant issuedAt) {
        ResetLink link = new ResetLink(token, accountId, issuedAt);
        link.checkRep();
        return link;
    }

    /**
     * Tells whether the link can still be used.
     *
     * @param now      current time
     * @param validity how long a link stays valid
     * @return true if not consumed and not expired
     */
    public boolean isUsable(Instant now, Duration validity) {
        return !consumed && now.isBefore(issuedAt.plus(validity));
    }

    /**
     * Marks the link as used.
     *
     * <p>MODIFIES: this. EFFECTS: the link can no longer be used.
     *
     * @throws ValidationException if the link was already consumed
     */
    public void consume() {
        if (consumed) {
            throw new ValidationException("resetLink", "has already been used");
        }
        consumed = true;
        checkRep();
    }

    public String getToken() {
        return token;
    }

    public Id<Account> getAccountId() {
        return accountId;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public boolean isConsumed() {
        return consumed;
    }

    private void checkRep() {
        assert !token.isBlank() : "token must not be blank";
    }
}
