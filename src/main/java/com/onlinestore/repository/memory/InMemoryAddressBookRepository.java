package com.onlinestore.repository.memory;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.address.AddressBook;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.AddressBookRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps one AddressBook per account in process memory. */
public class InMemoryAddressBookRepository implements AddressBookRepository {

    private final Map<Id<Account>, AddressBook> entries = new LinkedHashMap<>();

    @Override
    public void save(AddressBook entity) {
        entries.put(entity.getOwnerId(), entity);
    }

    @Override
    public Optional<AddressBook> findByOwner(Id<Account> ownerId) {
        return Optional.ofNullable(entries.get(ownerId));
    }
}
