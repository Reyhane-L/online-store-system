package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.EmailAddress;
import com.onlinestore.model.account.PasswordHash;
import com.onlinestore.model.account.PlainPassword;
import com.onlinestore.model.account.Role;
import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.AccountRepository;
import com.onlinestore.repository.CategoryRepository;
import java.time.Clock;

/** Creates the start-up data that no user story covers. */
public class BootstrapService {

    private final AccountRepository accounts;
    private final CategoryRepository categories;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param accounts   Account storage
     * @param categories Category storage
     * @param clock      time source
     */
    public BootstrapService(AccountRepository accounts, CategoryRepository categories,
                            Clock clock) {
        this.accounts = accounts;
        this.categories = categories;
        this.clock = clock;
    }

    /**
     * Creates the administrator account (there is no registration story for it, Q5).
     *
     * @param email    administrator e-mail
     * @param password administrator password
     * @return identifier of the administrator account
     */
    public Id<Account> createAdministrator(String email, String password) {
        Account admin = Account.register(Id.newId(), EmailAddress.of(email), null,
                PasswordHash.hash(PlainPassword.of(password)), Role.ADMINISTRATOR,
                clock.instant());
        accounts.save(admin);
        return admin.getId();
    }

    /**
     * Creates an active category (Q21).
     *
     * @param name category name
     * @return identifier of the category
     */
    public Id<Category> createCategory(String name) {
        Category category = Category.create(Id.newId(), name, true);
        categories.save(category);
        return category.getId();
    }
}
