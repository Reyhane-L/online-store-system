package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.address.Address;
import com.onlinestore.model.address.AddressBook;
import com.onlinestore.model.shared.Id;
import com.onlinestore.service.dto.AddressForm;
import com.onlinestore.service.dto.AddressView;
import java.util.List;

/** Managing the customer's address book (DS-14). */
public class AddressBookService {

    private final InMemoryDatabase database;
    private final AccessPolicy access;

    /**
     * Creates the service.
     *
     * @param database storage
     * @param access   access checks
     */
    public AddressBookService(InMemoryDatabase database, AccessPolicy access) {
        this.database = database;
        this.access = access;
    }

    /**
     * Lists the customer's addresses.
     *
     * @param actorId customer
     * @return address views
     */
    public List<AddressView> viewAddressBook(Id<Account> actorId) {
        access.requireCustomer(actorId);
        return toViews(loadOrCreateBook(actorId));
    }

    /**
     * Adds an address (BR-14).
     *
     * @param actorId customer
     * @param form    address form
     * @return the new address
     */
    public AddressView addAddress(Id<Account> actorId, AddressForm form) {
        access.requireCustomer(actorId);
        Address address = loadOrCreateBook(actorId).add(Id.newId(), form.toDetails());
        return AddressView.from(address);
    }

    /**
     * Edits an address.
     *
     * @param actorId   customer
     * @param addressId address to edit
     * @param form      new values
     * @return the edited address
     */
    public AddressView editAddress(Id<Account> actorId, Id<Address> addressId,
                                   AddressForm form) {
        access.requireCustomer(actorId);
        return AddressView.from(loadOrCreateBook(actorId).edit(addressId, form.toDetails()));
    }

    /**
     * Makes an address the default one (BR-15).
     *
     * @param actorId   customer
     * @param addressId address to promote
     * @return the updated address list
     */
    public List<AddressView> markAsDefault(Id<Account> actorId, Id<Address> addressId) {
        access.requireCustomer(actorId);
        AddressBook book = loadOrCreateBook(actorId);
        book.markAsDefault(addressId);
        return toViews(book);
    }

    /**
     * Deletes an address.
     *
     * @param actorId   customer
     * @param addressId address to delete
     * @return the updated address list
     */
    public List<AddressView> deleteAddress(Id<Account> actorId, Id<Address> addressId) {
        access.requireCustomer(actorId);
        AddressBook book = loadOrCreateBook(actorId);
        book.delete(addressId);
        return toViews(book);
    }

    private AddressBook loadOrCreateBook(Id<Account> actorId) {
        return database.addressBooks().computeIfAbsent(actorId,
                owner -> AddressBook.createFor(Id.newId(), owner));
    }

    private static List<AddressView> toViews(AddressBook book) {
        return book.getAddresses().stream().map(AddressView::from).toList();
    }
}
