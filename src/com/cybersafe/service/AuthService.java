package com.cybersafe.service;

import com.cybersafe.db.UserDAO;
import com.cybersafe.exception.AuthenticationException;
import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.exception.ValidationException;
import com.cybersafe.model.Session;
import com.cybersafe.model.User;
import com.cybersafe.security.AesEncryptor;
import com.cybersafe.security.PasswordHasher;
import com.cybersafe.util.Validator;

import java.util.Arrays;
import java.util.Base64;

/** Registration and master-password login. Password arrays are wiped after use. */
public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User register(String username, char[] password, char[] confirm) throws CyberSafeException {
        try {
            Validator.requireUsername(username);
            Validator.requirePassword(password);
            if (!Arrays.equals(password, confirm)) {
                throw new ValidationException("The two passwords do not match.");
            }
            String name = username.trim();
            if (userDAO.findByUsername(name) != null) {
                throw new ValidationException("That username is already taken.");
            }
            byte[] salt = PasswordHasher.newSalt();
            byte[] keySalt = PasswordHasher.newSalt();
            User user = new User(0, name, PasswordHasher.hash(password, salt),
                    Base64.getEncoder().encodeToString(salt), Base64.getEncoder().encodeToString(keySalt));
            userDAO.insert(user);
            return user;
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    public Session login(String username, char[] password) throws CyberSafeException {
        try {
            if (Validator.isBlank(username) || password.length == 0) {
                throw new ValidationException("Enter your username and master password.");
            }
            User user = userDAO.findByUsername(username.trim());
            byte[] salt = user == null ? null : Base64.getDecoder().decode(user.getSalt());
            if (user == null || !PasswordHasher.verify(password, salt, user.getPasswordHash())) {
                throw new AuthenticationException("Invalid username or master password.");
            }
            byte[] key = PasswordHasher.deriveKey(password, Base64.getDecoder().decode(user.getKeySalt()));
            return new Session(user, new AesEncryptor(key));
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
