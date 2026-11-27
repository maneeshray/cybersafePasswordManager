package com.cybersafe.exception;

/** Wraps SQL / JDBC failures so the UI never has to deal with SQLException. */
public class DatabaseException extends CyberSafeException {
    public DatabaseException(String message) { super(message); }
    public DatabaseException(String message, Throwable cause) { super(message, cause); }
}
