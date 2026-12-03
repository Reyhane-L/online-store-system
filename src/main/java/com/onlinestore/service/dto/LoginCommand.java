package com.onlinestore.service.dto;

/**
 * Input of the login form.
 *
 * @param identifier e-mail or phone number
 * @param password   password as typed
 */
public record LoginCommand(String identifier, String password) {
}
