package com.cybersafe.security;

import com.cybersafe.exception.CyberSafeException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * One-way hashing of the master password using PBKDF2 with HMAC-SHA-256 (a salted,
 * deliberately slow SHA-256 based function from the Java standard library).
 * The same function, with a different salt, derives the AES key.
 */
public final class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    private PasswordHasher() { }

    public static byte[] newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    /** Raw 32-byte PBKDF2 output; used as the AES key (with the key salt). */
    public static byte[] deriveKey(char[] password, byte[] salt) throws CyberSafeException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new CyberSafeException("Hashing algorithm not available.", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Base64 hash that is stored in the database. */
    public static String hash(char[] password, byte[] salt) throws CyberSafeException {
        return Base64.getEncoder().encodeToString(deriveKey(password, salt));
    }

    /** Re-hashes the entered password and compares in constant time. */
    public static boolean verify(char[] password, byte[] salt, String expectedHash) throws CyberSafeException {
        byte[] actual = deriveKey(password, salt);
        byte[] expected = Base64.getDecoder().decode(expectedHash);
        return MessageDigest.isEqual(actual, expected);
    }
}
