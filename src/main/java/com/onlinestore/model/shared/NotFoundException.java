package com.onlinestore.model.shared;

/** The referenced entity does not exist or is not visible to the requester. */
public class NotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    private final String entityType;
    private final String identifier;

    /**
     * Creates a not-found failure.
     *
     * @param entityType simple name of the entity type
     * @param identifier the identifier that was looked up
     */
    public NotFoundException(String entityType, String identifier) {
        super("NOT_FOUND", entityType + " not found: " + identifier);
        this.entityType = entityType;
        this.identifier = identifier;
    }

    public String getEntityType() {
        return entityType;
    }

    public String getIdentifier() {
        return identifier;
    }
}
