package com.onlinestore.repository.memory;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.cart.Cart;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.CartRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps one Cart per account in process memory. */
public class InMemoryCartRepository implements CartRepository {

    private final Map<Id<Account>, Cart> entries = new LinkedHashMap<>();

    @Override
    public void save(Cart entity) {
        entries.put(entity.getOwnerId(), entity);
    }

    @Override
    public Optional<Cart> findByOwner(Id<Account> ownerId) {
        return Optional.ofNullable(entries.get(ownerId));
    }
}
