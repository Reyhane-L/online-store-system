package com.onlinestore.repository;

import com.onlinestore.model.account.ResetLink;
import java.util.Optional;

/** Storage port for password reset links. */
public interface ResetLinkRepository {

    /** Stores a new link or the new state of a known one. */
    void save(ResetLink link);

    /** Finds a link by its token. */
    Optional<ResetLink> findByToken(String token);
}
