package com.onlinestore.repository.memory;

import com.onlinestore.model.account.ResetLink;
import com.onlinestore.repository.ResetLinkRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps password reset links in process memory. */
public class InMemoryResetLinkRepository implements ResetLinkRepository {

    private final Map<String, ResetLink> entries = new LinkedHashMap<>();

    @Override
    public void save(ResetLink link) {
        entries.put(link.getToken(), link);
    }

    @Override
    public Optional<ResetLink> findByToken(String token) {
        return Optional.ofNullable(entries.get(token));
    }
}
