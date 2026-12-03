package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.account.AuthenticationFailedException;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PasswordHash;
import com.onlinestore.model.account.PhoneNumber;
import com.onlinestore.model.account.PlainPassword;
import com.onlinestore.model.account.Role;
import com.onlinestore.model.shared.AccessDeniedException;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.model.shared.ValidationException;
import com.onlinestore.service.dto.LoginCommand;
import com.onlinestore.service.dto.RegisterCommand;
import java.time.Clock;
import java.util.Map;

/** Registration, login and logout scenarios (DS-1 to DS-9). */
public class AuthenticationService {

    private final InMemoryDatabase database;
    private final AccountLookup lookup;
    private final NotificationSender notifier;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param database storage
     * @param lookup   account lookup
     * @param notifier message sender
     * @param clock    time source
     */
    public AuthenticationService(InMemoryDatabase database, AccountLookup lookup,
                                 NotificationSender notifier, Clock clock) {
        this.database = database;
        this.lookup = lookup;
        this.notifier = notifier;
        this.clock = clock;
    }

    /**
     * Registers a new customer account and sends a confirmation message.
     *
     * @param command the registration form
     * @return identifier of the new account
     * @throws ValidationException       for a malformed e-mail/phone, an empty password or no
     *                                   identifier at all (BR-01, BR-02, BR-03, BR-06)
     * @throws com.onlinestore.model.account.DuplicateAccountException if the e-mail or phone is
     *                                   already registered (BR-04, BR-05)
     */
    public Id<Account> register(RegisterCommand command) {
        PlainPassword password = PlainPassword.of(command.password());
        EmailAddress email = command.email().map(EmailAddress::of).orElse(null);
        PhoneNumber phone = command.phone().map(PhoneNumber::of).orElse(null);
        ContactGuard.requireUnique(database, email, phone, null);
        Account account = Account.register(Id.newId(), email, phone,
                PasswordHash.hash(password), Role.CUSTOMER, clock.instant());
        database.accounts().put(account.getId(), account);
        notifier.send(Notification.to(account, NotificationType.REGISTRATION_CONFIRMATION,
                Map.of()));
        return account.getId();
    }

    /**
     * Logs in and opens a session (the customer area).
     *
     * @param command the login form
     * @return identifier of the opened session
     * @throws ValidationException           if identifier or password is empty (BR-09)
     * @throws AuthenticationFailedException if the credentials match no account (BR-08)
     */
    public Id<AuthSession> login(LoginCommand command) {
        if (command.identifier() == null || command.identifier().isBlank()) {
            throw new ValidationException("identifier", "must not be empty");
        }
        PlainPassword password = PlainPassword.of(command.password());
        Account account = lookup.findByIdentifier(command.identifier())
                .filter(found -> found.verifyPassword(password))
                .orElseThrow(AuthenticationFailedException::new);
        AuthSession session = AuthSession.open(Id.newId(), account.getId(), clock.instant());
        database.sessions().put(session.getId(), session);
        return session.getId();
    }

    /**
     * Logs out: closes the session (BR-10).
     *
     * @param sessionId session to close
     * @throws NotFoundException if the session does not exist
     */
    public void logout(Id<AuthSession> sessionId) {
        AuthSession session = database.sessions().get(sessionId);
        if (session == null) {
            throw new NotFoundException("AuthSession", String.valueOf(sessionId));
        }
        session.close(clock.instant());
    }

    /**
     * Resolves the account behind an active session.
     *
     * @param sessionId session identifier
     * @return the account identifier
     * @throws AccessDeniedException if the session is unknown or closed (BR-10)
     */
    public Id<Account> resolveActor(Id<AuthSession> sessionId) {
        AuthSession session = database.sessions().get(sessionId);
        if (session == null || !session.isActive()) {
            throw new AccessDeniedException("no active session");
        }
        return session.getAccountId();
    }

    /**
     * Returns the role of the account behind an active session.
     *
     * @param sessionId session identifier
     * @return the role of the signed-in account
     * @throws AccessDeniedException if the session is unknown or closed
     */
    public Role resolveRole(Id<AuthSession> sessionId) {
        return database.requireAccount(resolveActor(sessionId)).getRole();
    }
}
