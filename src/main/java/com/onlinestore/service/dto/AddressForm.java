package com.onlinestore.service.dto;

import com.onlinestore.model.account.PhoneNumber;
import com.onlinestore.model.address.AddressDetails;

/**
 * Raw input of the address form.
 *
 * @param recipientName receiver name
 * @param phoneNumber   receiver phone
 * @param country       country
 * @param city          city
 * @param streetAddress street and number
 * @param postalCode    postal code
 * @param label         short title
 */
public record AddressForm(String recipientName, String phoneNumber, String country,
                          String city, String streetAddress, String postalCode,
                          String label) {

    /**
     * Converts the raw strings into validated details (BR-14).
     *
     * @return the address details
     */
    public AddressDetails toDetails() {
        return AddressDetails.of(recipientName, PhoneNumber.of(phoneNumber), country, city,
                streetAddress, postalCode, label);
    }
}
