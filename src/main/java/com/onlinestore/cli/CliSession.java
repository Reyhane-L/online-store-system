package com.onlinestore.cli;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.account.Role;
import com.onlinestore.model.shared.Id;

/** Who is signed in at this terminal: session id, account id and role. */
public class CliSession {

    private Id<AuthSession> sessionId;
    private Id<Account> actorId;
    private Role role;

    /**
     * Remembers a successful login.
     *
     * @param sessionId opened session
     * @param actorId   signed-in account
     * @param role      role of the account
     */
    public void signIn(Id<AuthSession> sessionId, Id<Account> actorId, Role role) {
        this.sessionId = sessionId;
        this.actorId = actorId;
        this.role = role;
    }

    /** Forgets the login. */
    public void signOut() {
        this.sessionId = null;
        this.actorId = null;
        this.role = null;
    }

    public boolean isSignedIn() {
        return sessionId != null;
    }

    public boolean isAdministrator() {
        return role == Role.ADMINISTRATOR;
    }

    /**
     * Returns the signed-in account.
     *
     * @return account identifier
     * @throws IllegalStateException if nobody is signed in
     */
    public Id<Account> requireActorId() {
        if (actorId == null) {
            throw new IllegalStateException("nobody is signed in");
        }
        return actorId;
    }

    /**
     * Returns the open session.
     *
     * @return session identifier
     * @throws IllegalStateException if nobody is signed in
     */
    public Id<AuthSession> requireSessionId() {
        if (sessionId == null) {
            throw new IllegalStateException("nobody is signed in");
        }
        return sessionId;
    }
}
