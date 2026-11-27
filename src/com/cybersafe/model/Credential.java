package com.cybersafe.model;

import java.util.Objects;

/** One saved account entry: website, account username and password. */
public class Credential {
    private final int id;
    private final String website;
    private final String accountUsername;
    private final String password;

    /** Constructor for a new, not yet saved credential (overloaded). */
    public Credential(String website, String accountUsername, String password) {
        this(0, website, accountUsername, password);
    }

    public Credential(int id, String website, String accountUsername, String password) {
        this.id = id;
        this.website = website;
        this.accountUsername = accountUsername;
        this.password = password;
    }

    public int getId() { return id; }
    public String getWebsite() { return website; }
    public String getAccountUsername() { return accountUsername; }
    public String getPassword() { return password; }

    /** Case-insensitive search on website and username (the password is never searched). */
    public boolean matches(String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return website.toLowerCase().contains(q) || accountUsername.toLowerCase().contains(q);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Credential)) return false;
        Credential c = (Credential) o;
        return id == c.id && website.equals(c.website)
                && accountUsername.equals(c.accountUsername) && password.equals(c.password);
    }

    @Override
    public int hashCode() { return Objects.hash(id, website, accountUsername, password); }

    /** Never prints the password. */
    @Override
    public String toString() { return "Credential[" + id + ", " + website + ", " + accountUsername + "]"; }
}
