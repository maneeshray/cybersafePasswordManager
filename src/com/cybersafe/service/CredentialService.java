package com.cybersafe.service;

import com.cybersafe.db.CredentialDAO;
import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.exception.ValidationException;
import com.cybersafe.model.Credential;
import com.cybersafe.model.Session;
import com.cybersafe.util.Validator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Add / view / update / delete credentials for the logged-in user, encrypting on the way in. */
public class CredentialService {
    private final Session session;
    private final CredentialDAO dao = new CredentialDAO();

    public CredentialService(Session session) { this.session = session; }

    public void add(String website, String accountUsername, char[] password) throws CyberSafeException {
        try {
            validate(website, accountUsername, password);
            String encrypted = session.getEncryptor().encrypt(new String(password));
            dao.insert(session.getUser().getId(), website.trim(), accountUsername.trim(), encrypted);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /** Returns all credentials of the user with passwords decrypted. */
    public List<Credential> list() throws CyberSafeException {
        List<Credential> result = new ArrayList<>();
        for (Credential c : dao.findByUser(session.getUser().getId())) {
            result.add(new Credential(c.getId(), c.getWebsite(), c.getAccountUsername(),
                    session.getEncryptor().decrypt(c.getPassword())));
        }
        return result;
    }

    public void update(int id, String website, String accountUsername, char[] password) throws CyberSafeException {
        try {
            validate(website, accountUsername, password);
            String encrypted = session.getEncryptor().encrypt(new String(password));
            if (!dao.update(session.getUser().getId(), id, website.trim(), accountUsername.trim(), encrypted)) {
                throw new ValidationException("That credential no longer exists.");
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public void delete(int id) throws CyberSafeException {
        if (!dao.delete(session.getUser().getId(), id)) {
            throw new ValidationException("That credential no longer exists.");
        }
    }

    private void validate(String website, String accountUsername, char[] password) throws ValidationException {
        Validator.requireField("Website / account name", website, 100);
        Validator.requireField("Username", accountUsername, 100);
        if (password == null || password.length == 0) {
            throw new ValidationException("Password is required.");
        }
    }
}
