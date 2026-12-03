package com.onlinestore.model.account;

import com.onlinestore.model.shared.ValidationException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * One-way encrypted password (PBKDF2-HMAC-SHA256 with random salt) stored in the account
 * (BR-07). Encoded form: {@code iterations:saltBase64:hashBase64}.
 *
 * @param value the encoded hash
 */
public record PasswordHash(String value) {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final String SEPARATOR = ":";
    private static final int PART_COUNT = 3;
    private static final int SALT_INDEX = 1;
    private static final int HASH_INDEX = 2;
    private static final String MASK = "PasswordHash[protected]";

    /** Rejects empty encodings. */
    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new ValidationException("passwordHash", "must not be empty");
        }
    }

    /**
     * Wraps an already encoded hash.
     *
     * @param encoded encoded hash
     * @return the hash
     */
    public static PasswordHash of(String encoded) {
        return new PasswordHash(encoded);
    }

    /**
     * Derives a salted hash from a password.
     *
     * @param password the clear-text password
     * @return the encrypted form
     */
    public static PasswordHash hash(PlainPassword password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] derived = derive(password, salt, ITERATIONS);
        return new PasswordHash(
                ITERATIONS + SEPARATOR + encode(salt) + SEPARATOR + encode(derived));
    }

    /**
     * Checks a candidate password against this hash in constant time.
     *
     * @param candidate password to verify
     * @return true if it matches
     */
    public boolean matches(PlainPassword candidate) {
        String[] parts = value.split(SEPARATOR);
        if (parts.length != PART_COUNT) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[SALT_INDEX]);
            byte[] expected = Base64.getDecoder().decode(parts[HASH_INDEX]);
            return MessageDigest.isEqual(expected, derive(candidate, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return MASK;
    }

    private static byte[] derive(PlainPassword password, byte[] salt, int iterations) {
        PBEKeySpec spec =
                new PBEKeySpec(password.value().toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}
