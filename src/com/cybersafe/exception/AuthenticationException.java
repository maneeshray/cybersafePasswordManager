package com.cybersafe.exception;

/** Thrown when the username or master password is wrong. */
public class AuthenticationException extends CyberSafeException {
    public AuthenticationException(String message) { super(message); }
}
