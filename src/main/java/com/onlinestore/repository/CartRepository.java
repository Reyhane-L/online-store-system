package com.onlinestore.repository;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.cart.Cart;
import com.onlinestore.model.shared.Id;
import java.util.Optional;

/** Storage port for one Cart per account. */
public interface CartRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(Cart entity);

    /** Finds the entity that belongs to an account. */
    Optional<Cart> findByOwner(Id<Account> ownerId);
}
