package com.onlinestore.repository;

import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.shared.Id;
import java.util.Optional;

/** Storage port for AuthSession entities. */
public interface SessionRepository {

    /** Stores a new entity or the new state of a known one. */
    void save(AuthSession entity);

    /** Finds an entity by identifier. */
    Optional<AuthSession> findById(Id<AuthSession> id);
}
