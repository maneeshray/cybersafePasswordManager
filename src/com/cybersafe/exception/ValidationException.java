package com.cybersafe.exception;

/** Thrown when user input is empty, malformed or inconsistent. */
public class ValidationException extends CyberSafeException {
    public ValidationException(String message) { super(message); }
}
