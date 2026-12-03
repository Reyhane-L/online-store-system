package com.onlinestore.model.address;

import com.onlinestore.model.shared.Id;
import java.util.Objects;

/**
 * One address in a customer's address book. Needs an identity because a specific address can be
 * edited, deleted or made the default (DS-14). Only {@link AddressBook} may change it.
 */
public class Address {

    private final Id<Address> id;
    private AddressDetails details;
    private boolean defaultAddress;

    private Address(Id<Address> id, AddressDetails details) {
        this.id = Objects.requireNonNull(id, "id");
        this.details = Objects.requireNonNull(details, "details");
    }

    /**
     * Creates a non-default address.
     *
     * @param id      identity
     * @param details address fields
     * @return the address
     */
    public static Address create(Id<Address> id, AddressDetails details) {
        return new Address(id, details);
    }

    void updateDetails(AddressDetails newDetails) {
        this.details = Objects.requireNonNull(newDetails, "newDetails");
    }

    void markDefault() {
        this.defaultAddress = true;
    }

    void clearDefault() {
        this.defaultAddress = false;
    }

    public Id<Address> getId() {
        return id;
    }

    public AddressDetails getDetails() {
        return details;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }
}
