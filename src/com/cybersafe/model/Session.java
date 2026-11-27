package com.cybersafe.model;

import com.cybersafe.security.Encryptor;

/** Holds the logged-in user and the encryptor whose key was derived from the master password. */
public class Session {
    private final User user;
    private final Encryptor encryptor;

    public Session(User user, Encryptor encryptor) {
        this.user = user;
        this.encryptor = encryptor;
    }

    public User getUser() { return user; }
    public Encryptor getEncryptor() { return encryptor; }
}
