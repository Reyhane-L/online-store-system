package com.onlinestore.model.account;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.ValidationException;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Registered account (aggregate root). It stores contact identifiers, the encrypted password,
 * the role and the profile.
 *
 * <p>Abstraction function: AF(this) = the account identified by {@code id} that can sign in
 * with {@code email} and/or {@code phone} and the password behind {@code passwordHash}.
 *
 * <p>Representation invariant: all fields except {@code email} and {@code phone} are non-null;
 * at least one of {@code email} and {@code phone} is non-null (BR-06).
 */
public class Account {

    private final Id<Account> id;
    private EmailAddress email;
    private PhoneNumber phone;
    private PasswordHash passwordHash;
    private final Role role;
    private Profile profile;
    private final Instant registeredAt;

    private Account(Id<Account> id, EmailAddress email, PhoneNumber phone,
                    PasswordHash passwordHash, Role role, Instant registeredAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.email = email;
        this.phone = phone;
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.role = Objects.requireNonNull(role, "role");
        this.profile = Profile.empty();
        this.registeredAt = Objects.requireNonNull(registeredAt, "registeredAt");
    }

    /**
     * Creates a new account.
     *
     * <p>REQUIRES: non-null id, passwordHash, role, registeredAt. MODIFIES: nothing.
     * EFFECTS: returns an account with an empty profile.
     *
     * @param id           identity
     * @param email        e-mail identifier or null
     * @param phone        phone identifier or null
     * @param passwordHash encrypted password
     * @param role         access level
     * @param registeredAt registration time
     * @return the new account
     * @throws ValidationException if both identifiers are missing
     */
    public static Account register(Id<Account> id, EmailAddress email, PhoneNumber phone,
                                   PasswordHash passwordHash, Role role, Instant registeredAt) {
        requireIdentifier(email, phone);
        Account account = new Account(id, email, phone, passwordHash, role, registeredAt);
        account.checkRep();
        return account;
    }

    /**
     * Verifies a password candidate.
     *
     * @param candidate password typed by the user
     * @return true if it matches the stored hash
     */
    public boolean verifyPassword(PlainPassword candidate) {
        return passwordHash.matches(candidate);
    }

    /**
     * Replaces the stored password.
     *
     * <p>MODIFIES: this. EFFECTS: the account's password becomes the given hash.
     *
     * @param newHash encrypted new password
     */
    public void changePassword(PasswordHash newHash) {
        this.passwordHash = Objects.requireNonNull(newHash, "newHash");
        checkRep();
    }

    /**
     * Replaces the profile.
     *
     * @param newProfile the new profile
     */
    public void updateProfile(Profile newProfile) {
        this.profile = Objects.requireNonNull(newProfile, "newProfile");
        checkRep();
    }

    /**
     * Replaces the contact identifiers.
     *
     * @param newEmail new e-mail or null
     * @param newPhone new phone or null
     * @throws ValidationException if both are null
     */
    public void updateContactDetails(EmailAddress newEmail, PhoneNumber newPhone) {
        requireIdentifier(newEmail, newPhone);
        this.email = newEmail;
        this.phone = newPhone;
        checkRep();
    }

    public boolean isCustomer() {
        return role == Role.CUSTOMER;
    }

    public boolean isAdministrator() {
        return role == Role.ADMINISTRATOR;
    }

    public Id<Account> getId() {
        return id;
    }

    public Optional<EmailAddress> getEmail() {
        return Optional.ofNullable(email);
    }

    public Optional<PhoneNumber> getPhone() {
        return Optional.ofNullable(phone);
    }

    public Role getRole() {
        return role;
    }

    public Profile getProfile() {
        return profile;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    private static void requireIdentifier(EmailAddress email, PhoneNumber phone) {
        if (email == null && phone == null) {
            throw new ValidationException("identifier", "an e-mail or a phone number is required");
        }
    }

    private void checkRep() {
        assert id != null && passwordHash != null && role != null && profile != null
                && registeredAt != null : "account fields must not be null";
        assert email != null || phone != null : "account needs at least one identifier";
    }
}
