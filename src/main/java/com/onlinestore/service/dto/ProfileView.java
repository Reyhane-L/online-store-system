package com.onlinestore.service.dto;

import java.util.Optional;

/**
 * Profile information for display; never contains the password (BR-12).
 *
 * @param email    e-mail if any
 * @param phone    phone if any
 * @param fullName full name if any
 */
public record ProfileView(Optional<String> email, Optional<String> phone,
                          Optional<String> fullName) {
}
