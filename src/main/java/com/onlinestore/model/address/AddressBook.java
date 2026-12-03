package com.onlinestore.model.address;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Address book of one customer (aggregate root). Guarantees ownership of its addresses and at
 * most one default address (BR-15, BR-16).
 *
 * <p>Abstraction function: AF(this) = the ordered addresses owned by account {@code ownerId}.
 *
 * <p>Representation invariant: id, ownerId and addresses are non-null; no null element;
 * address identifiers are unique; at most one address has the default flag.
 */
public class AddressBook {

    private final Id<AddressBook> id;
    private final Id<Account> ownerId;
    private final List<Address> addresses = new ArrayList<>();

    private AddressBook(Id<AddressBook> id, Id<Account> ownerId) {
        this.id = Objects.requireNonNull(id, "id");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
    }

    /**
     * Creates an empty address book.
     *
     * @param id      identity
     * @param ownerId owning account
     * @return the address book
     */
    public static AddressBook createFor(Id<AddressBook> id, Id<Account> ownerId) {
        AddressBook book = new AddressBook(id, ownerId);
        book.checkRep();
        return book;
    }

    /**
     * Adds an address.
     *
     * <p>MODIFIES: this. EFFECTS: a new non-default address is appended.
     *
     * @param addressId identity of the new address
     * @param details   address fields
     * @return the created address
     */
    public Address add(Id<Address> addressId, AddressDetails details) {
        Address address = Address.create(addressId, details);
        addresses.add(address);
        checkRep();
        return address;
    }

    /**
     * Replaces the fields of an address.
     *
     * @param addressId address to edit
     * @param details   new fields
     * @return the edited address
     * @throws NotFoundException if the address is not in this book
     */
    public Address edit(Id<Address> addressId, AddressDetails details) {
        Address address = requireAddress(addressId);
        address.updateDetails(details);
        checkRep();
        return address;
    }

    /**
     * Makes one address the default and clears the flag on all others (BR-15).
     *
     * @param addressId address to promote
     * @throws NotFoundException if the address is not in this book
     */
    public void markAsDefault(Id<Address> addressId) {
        Address chosen = requireAddress(addressId);
        addresses.forEach(Address::clearDefault);
        chosen.markDefault();
        checkRep();
    }

    /**
     * Removes an address.
     *
     * @param addressId address to remove
     * @throws NotFoundException if the address is not in this book
     */
    public void delete(Id<Address> addressId) {
        addresses.remove(requireAddress(addressId));
        checkRep();
    }

    public Optional<Address> findAddress(Id<Address> addressId) {
        return addresses.stream().filter(a -> a.getId().equals(addressId)).findFirst();
    }

    /**
     * Finds an address of this book; proves that a shipping address belongs to the customer
     * (BR-16).
     *
     * @param addressId address identifier
     * @return the address
     * @throws NotFoundException if it is not in this book
     */
    public Address requireAddress(Id<Address> addressId) {
        return findAddress(addressId)
                .orElseThrow(() -> new NotFoundException("Address", addressId.toString()));
    }

    public Optional<Address> getDefaultAddress() {
        return addresses.stream().filter(Address::isDefaultAddress).findFirst();
    }

    public boolean isOwnedBy(Id<Account> accountId) {
        return ownerId.equals(accountId);
    }

    public Id<AddressBook> getId() {
        return id;
    }

    public Id<Account> getOwnerId() {
        return ownerId;
    }

    /**
     * Returns the addresses.
     *
     * @return an unmodifiable snapshot of the list
     */
    public List<Address> getAddresses() {
        return Collections.unmodifiableList(new ArrayList<>(addresses));
    }

    private void checkRep() {
        assert addresses.stream().filter(Address::isDefaultAddress).count() <= 1
                : "more than one default address";
        assert addresses.stream().map(Address::getId).distinct().count() == addresses.size()
                : "duplicate address identifiers";
    }
}
