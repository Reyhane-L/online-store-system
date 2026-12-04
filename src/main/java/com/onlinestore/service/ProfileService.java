package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PhoneNumber;
import com.onlinestore.model.account.Profile;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.ValidationException;
import com.onlinestore.repository.AccountRepository;
import com.onlinestore.service.dto.ProfileView;
import com.onlinestore.service.dto.UpdateProfileCommand;
import java.util.Map;

/** Viewing and editing the profile (DS-13). */
public class ProfileService {

    private final AccountRepository accounts;
    private final AccessPolicy access;
    private final NotificationSender notifier;

    /**
     * Creates the service.
     *
     * @param accounts Account storage
     * @param access   access checks
     * @param notifier message sender
     */
    public ProfileService(AccountRepository accounts, AccessPolicy access,
        NotificationSender notifier) {
        this.accounts = accounts;
        this.access = access;
        this.notifier = notifier;
    }

    /**
     * Shows the profile of the signed-in customer; the password is never included (BR-12).
     *
     * @param actorId customer
     * @return the profile view
     */
    public ProfileView viewProfile(Id<Account> actorId) {
        return toView(access.requireCustomer(actorId));
    }

    /**
     * Updates the given profile fields and sends a confirmation message (BR-13, BR-52).
     *
     * @param actorId customer
     * @param command new values; absent fields stay unchanged
     * @return the updated profile view
     * @throws ValidationException if nothing is given or a value is invalid
     */
    public ProfileView updateProfile(Id<Account> actorId, UpdateProfileCommand command) {
        Account account = access.requireCustomer(actorId);
        if (command.fullName().isEmpty() && command.email().isEmpty()
                && command.phone().isEmpty()) {
            throw new ValidationException("profile", "no changes given");
        }
        Profile profile = command.fullName().map(Profile::of).orElse(account.getProfile());
        EmailAddress email = command.email().map(EmailAddress::of)
                .orElse(account.getEmail().orElse(null));
        PhoneNumber phone = command.phone().map(PhoneNumber::of)
                .orElse(account.getPhone().orElse(null));
        ContactGuard.requireUnique(accounts, email, phone, account);
        account.updateContactDetails(email, phone);
        account.updateProfile(profile);
        accounts.save(account);
        notifier.send(Notification.to(account, NotificationType.PROFILE_UPDATE_CONFIRMATION,
                Map.of()));
        return toView(account);
    }

    private static ProfileView toView(Account account) {
        return new ProfileView(account.getEmail().map(EmailAddress::value),
                account.getPhone().map(PhoneNumber::value),
                account.getProfile().fullName());
    }
}
