package com.onlinestore.repository.memory;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.AccountRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps Account entities in process memory. */
public class InMemoryAccountRepository implements AccountRepository {

    private final Map<Id<Account>, Account> entries = new LinkedHashMap<>();

    @Override
    public void save(Account entity) {
        entries.put(entity.getId(), entity);
    }

    @Override
    public Optional<Account> findById(Id<Account> id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public List<Account> findAll() {
        return List.copyOf(entries.values());
    }
}
