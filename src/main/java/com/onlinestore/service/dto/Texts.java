package com.onlinestore.service.dto;

import java.util.Optional;

/** Small helper that turns optional user input into a trimmed {@link Optional}. */
final class Texts {

    private Texts() {
    }

    /**
     * Wraps user text; null and blank text become empty.
     *
     * @param raw user input or null
     * @return the trimmed text or empty
     */
    static Optional<String> optional(String raw) {
        return Optional.ofNullable(raw).map(String::trim).filter(text -> !text.isEmpty());
    }
}
