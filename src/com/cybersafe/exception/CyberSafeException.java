package com.cybersafe.exception;

/** Base checked exception for all application-level errors. */
public class CyberSafeException extends Exception {
    public CyberSafeException(String message) { super(message); }
    public CyberSafeException(String message, Throwable cause) { super(message, cause); }
}
