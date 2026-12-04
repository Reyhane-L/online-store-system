package com.onlinestore.repository;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.address.AddressBook;
import com.onlinestore.model.shared.Id;
import java.util.Optional;

/** Storage port for one AddressBook per account. */
public interface AddressBookRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(AddressBook entity);

    /** Finds the entity that belongs to an account. */
    Optional<AddressBook> findByOwner(Id<Account> ownerId);
}
