package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.shared.AccessDeniedException;
import com.onlinestore.model.shared.Id;

/** Access checks: customer only, administrator only, owner only (BR-40, BR-42). */
public class AccessPolicy {

    private final InMemoryDatabase database;

    /**
     * Creates the policy.
     *
     * @param database storage used to load the actor
     */
    public AccessPolicy(InMemoryDatabase database) {
        this.database = database;
    }

    /**
     * Requires the actor to be a customer.
     *
     * @param actorId acting account
     * @return the customer account
     * @throws AccessDeniedException if unknown or not a customer
     */
    public Account requireCustomer(Id<Account> actorId) {
        Account account = load(actorId);
        if (!account.isCustomer()) {
            throw new AccessDeniedException("customer role required");
        }
        return account;
    }

    /**
     * Requires the actor to be an administrator.
     *
     * @param actorId acting account
     * @return the administrator account
     * @throws AccessDeniedException if unknown or not an administrator
     */
    public Account requireAdministrator(Id<Account> actorId) {
        Account account = load(actorId);
        if (!account.isAdministrator()) {
            throw new AccessDeniedException("administrator role required");
        }
        return account;
    }

    /**
     * Requires the actor to own a resource.
     *
     * @param actorId acting account
     * @param ownerId owner of the resource
     * @throws AccessDeniedException if they differ
     */
    public void requireOwner(Id<Account> actorId, Id<Account> ownerId) {
        if (!ownerId.equals(actorId)) {
            throw new AccessDeniedException("resource belongs to another account");
        }
    }

    private Account load(Id<Account> actorId) {
        Account account = database.accounts().get(actorId);
        if (account == null) {
            throw new AccessDeniedException("unknown actor");
        }
        return account;
    }
}
