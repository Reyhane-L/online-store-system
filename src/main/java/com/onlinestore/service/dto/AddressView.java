package com.onlinestore.service.dto;

import com.onlinestore.model.address.Address;
import com.onlinestore.model.address.AddressDetails;
import com.onlinestore.model.shared.Id;

/**
 * Read-only view of an address.
 *
 * @param id             address identifier
 * @param recipientName  receiver name
 * @param phoneNumber    receiver phone
 * @param country        country
 * @param city           city
 * @param streetAddress  street and number
 * @param postalCode     postal code
 * @param label          short title
 * @param defaultAddress whether it is the default address
 */
public record AddressView(Id<Address> id, String recipientName, String phoneNumber,
                          String country, String city, String streetAddress,
                          String postalCode, String label, boolean defaultAddress) {

    /**
     * Builds the view of an address.
     *
     * @param address the address
     * @return the view
     */
    public static AddressView from(Address address) {
        AddressDetails d = address.getDetails();
        return new AddressView(address.getId(), d.recipientName(), d.phoneNumber().value(),
                d.country(), d.city(), d.streetAddress(), d.postalCode(), d.label(),
                address.isDefaultAddress());
    }
}
