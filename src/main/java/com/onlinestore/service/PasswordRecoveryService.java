package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.ContactType;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PasswordHash;
import com.onlinestore.model.account.PlainPassword;
import com.onlinestore.model.account.ResetLink;
import com.onlinestore.model.account.UnknownContactException;
import com.onlinestore.model.shared.ValidationException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

/** Password recovery scenarios (DS-10 to DS-12). */
public class PasswordRecoveryService {

    private static final int TOKEN_BYTES = 24;
    private static final String TOKEN_PARAMETER = "token";

    private final InMemoryDatabase database;
    private final AccountLookup lookup;
    private final NotificationSender notifier;
    private final Clock clock;
    private final Duration linkValidity;
    private final SecureRandom random;

    /**
     * Creates the service.
     *
     * @param database     storage
     * @param lookup       account lookup
     * @param notifier     message sender
     * @param clock        time source
     * @param linkValidity how long a reset link stays valid
     * @param random       source of unguessable tokens
     */
    public PasswordRecoveryService(InMemoryDatabase database, AccountLookup lookup,
                                   NotificationSender notifier, Clock clock,
                                   Duration linkValidity, SecureRandom random) {
        this.database = database;
        this.lookup = lookup;
        this.notifier = notifier;
        this.clock = clock;
        this.linkValidity = linkValidity;
        this.random = random;
    }

    /**
     * Issues a reset link and sends it to the registered e-mail / phone (BR-11).
     *
     * @param identifier e-mail or phone as typed
     * @throws UnknownContactException if nothing is registered under the identifier (DS-12)
     */
    public void requestReset(String identifier) {
        Account account = lookup.findByIdentifier(identifier)
                .orElseThrow(() -> new UnknownContactException(contactTypeOf(identifier)));
        ResetLink link = ResetLink.issue(newToken(), account.getId(), clock.instant());
        database.resetLinks().put(link.getToken(), link);
        notifier.send(Notification.to(account, NotificationType.RESET_LINK,
                Map.of(TOKEN_PARAMETER, link.getToken())));
    }

    /**
     * Tells whether a link can still be used.
     *
     * @param token token from the link
     * @return true if it exists, is unused and not expired
     */
    public boolean isResetLinkUsable(String token) {
        ResetLink link = database.resetLinks().get(token);
        return link != null && link.isUsable(clock.instant(), linkValidity);
    }

    /**
     * Sets a new password through a reset link and consumes the link (BR-07).
     *
     * @param token       token from the link
     * @param newPassword new password as typed
     * @throws ValidationException if the link is invalid, used or expired, or the password is
     *                             empty
     */
    public void resetPassword(String token, String newPassword) {
        if (!isResetLinkUsable(token)) {
            throw new ValidationException("resetLink", "is invalid or expired");
        }
        PlainPassword password = PlainPassword.of(newPassword);
        ResetLink link = database.resetLinks().get(token);
        Account account = database.requireAccount(link.getAccountId());
        account.changePassword(PasswordHash.hash(password));
        link.consume();
        notifier.send(Notification.to(account, NotificationType.PASSWORD_CHANGE_CONFIRMATION,
                Map.of()));
    }

    private String newToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static ContactType contactTypeOf(String identifier) {
        return EmailAddress.looksLikeEmail(identifier) ? ContactType.EMAIL : ContactType.PHONE;
    }
}
