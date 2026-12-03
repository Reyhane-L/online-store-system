package com.onlinestore.model.address;

import com.onlinestore.model.account.PhoneNumber;
import com.onlinestore.model.shared.ValidationException;
import java.util.Objects;

/**
 * All fields of a postal address (BR-14). Immutable; equal addresses are interchangeable and a
 * copy is stored in an order as an unchangeable snapshot.
 *
 * @param recipientName person who receives the parcel
 * @param phoneNumber   contact phone of the recipient
 * @param country       country
 * @param city          city
 * @param streetAddress street and number
 * @param postalCode    postal code
 * @param label         short title such as "Home"
 */
public record AddressDetails(String recipientName, PhoneNumber phoneNumber, String country,
                             String city, String streetAddress, String postalCode,
                             String label) {

    /** Validates that every field is present. */
    public AddressDetails {
        recipientName = requireText("recipientName", recipientName);
        Objects.requireNonNull(phoneNumber, "phoneNumber");
        country = requireText("country", country);
        city = requireText("city", city);
        streetAddress = requireText("streetAddress", streetAddress);
        postalCode = requireText("postalCode", postalCode);
        label = requireText("label", label);
    }

    /**
     * Creates validated address details.
     *
     * @param recipientName person who receives the parcel
     * @param phoneNumber   contact phone
     * @param country       country
     * @param city          city
     * @param streetAddress street and number
     * @param postalCode    postal code
     * @param label         short title
     * @return the details
     * @throws ValidationException if any text field is blank
     */
    public static AddressDetails of(String recipientName, PhoneNumber phoneNumber,
                                    String country, String city, String streetAddress,
                                    String postalCode, String label) {
        return new AddressDetails(recipientName, phoneNumber, country, city, streetAddress,
                postalCode, label);
    }

    private static String requireText(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field, "must not be empty");
        }
        return value.trim();
    }
}
