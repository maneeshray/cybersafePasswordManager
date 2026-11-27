package com.cybersafe.model;

/** A registered user. The master password itself is never stored, only its salted hash. */
public class User {
    private final int id;
    private final String username;
    private final String passwordHash; // Base64 PBKDF2-HMAC-SHA256 hash
    private final String salt;         // Base64 salt used for the login hash
    private final String keySalt;      // Base64 salt used to derive the AES key

    public User(int id, String username, String passwordHash, String salt, String keySalt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.keySalt = keySalt;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public String getKeySalt() { return keySalt; }

    @Override
    public String toString() { return "User[" + id + ", " + username + "]"; }
}
