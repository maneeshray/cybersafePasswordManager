package com.cybersafe.util;

import com.cybersafe.exception.ValidationException;

import java.util.regex.Pattern;

/** Input validation and string handling helpers. */
public final class Validator {
    public static final int MIN_PASSWORD_LENGTH = 8;
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,30}$");

    private Validator() { }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** True if any of the given values is empty. */
    public static boolean anyBlank(String... values) {
        for (String v : values) {
            if (isBlank(v)) return true;
        }
        return false;
    }

    public static void requireUsername(String username) throws ValidationException {
        if (isBlank(username)) {
            throw new ValidationException("Username is required.");
        }
        if (!USERNAME.matcher(username.trim()).matches()) {
            throw new ValidationException("Username must be 3-30 characters: letters, digits, '_' or '.'.");
        }
    }

    /** Master-password rule (String version). */
    public static void requirePassword(String password) throws ValidationException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Master password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    /** Master-password rule (char[] version, so no String copy is created). Overloaded. */
    public static void requirePassword(char[] password) throws ValidationException {
        if (password == null || password.length < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Master password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    public static void requireField(String label, String value, int maxLength) throws ValidationException {
        if (isBlank(value)) {
            throw new ValidationException(label + " is required.");
        }
        if (value.trim().length() > maxLength) {
            throw new ValidationException(label + " must be at most " + maxLength + " characters.");
        }
    }
}
