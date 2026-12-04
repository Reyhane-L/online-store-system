package com.onlinestore.repository;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import java.util.List;
import java.util.Optional;

/** Storage port for Account entities. */
public interface AccountRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(Account entity);

    /** Finds an entity by identifier. */
    Optional<Account> findById(Id<Account> id);

    /** Returns all entities in the order they were first saved. */
    List<Account> findAll();

    /**
     * Loads an entity that must exist.
     *
     * @throws NotFoundException if there is no entity with this identifier
     */
    default Account require(Id<Account> id) {
        return findById(id)
                .orElseThrow(() -> new NotFoundException("Account", String.valueOf(id)));
    }
}
