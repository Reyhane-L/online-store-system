package com.onlinestore.repository.memory;

import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.shared.Id;
import com.onlinestore.repository.SessionRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps AuthSession entities in process memory. */
public class InMemorySessionRepository implements SessionRepository {

    private final Map<Id<AuthSession>, AuthSession> entries = new LinkedHashMap<>();

    @Override
    public void save(AuthSession entity) {
        entries.put(entity.getId(), entity);
    }

    @Override
    public Optional<AuthSession> findById(Id<AuthSession> id) {
        return Optional.ofNullable(entries.get(id));
    }
}
