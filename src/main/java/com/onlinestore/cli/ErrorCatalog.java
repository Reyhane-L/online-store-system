package com.onlinestore.cli;

import com.onlinestore.model.shared.DomainException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Maps each kind of domain error to its user-facing text. A new error type is supported by
 * registering its text; the lookup itself does not change.
 */
public class ErrorCatalog {

    private final Map<Class<? extends DomainException>, Function<DomainException, String>>
            texts = new LinkedHashMap<>();
    private final String fallback;

    /**
     * Creates an empty catalog.
     *
     * @param fallback text for errors without a registration
     */
    public ErrorCatalog(String fallback) {
        this.fallback = fallback;
    }

    /**
     * Registers the text of one error type.
     *
     * @param type error type
     * @param text builds the text from the error
     * @param <T>  error type
     * @return this catalog
     */
    public <T extends DomainException> ErrorCatalog register(Class<T> type,
                                                             Function<T, String> text) {
        texts.put(type, error -> text.apply(type.cast(error)));
        return this;
    }

    /**
     * Describes an error, using the registration of its class or of the nearest superclass.
     *
     * @param error the error
     * @return the text
     */
    public String textFor(DomainException error) {
        for (Class<?> type = error.getClass(); type != null; type = type.getSuperclass()) {
            Function<DomainException, String> text = texts.get(type);
            if (text != null) {
                return text.apply(error);
            }
        }
        return fallback;
    }
}
