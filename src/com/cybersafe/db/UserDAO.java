package com.cybersafe.db;

import com.cybersafe.exception.DatabaseException;
import com.cybersafe.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/** Data access for the users table (parameterised queries only, so no SQL injection). */
public class UserDAO {
    private static final String INSERT =
            "INSERT INTO users (username, password_hash, salt, key_salt) VALUES (?, ?, ?, ?)";
    private static final String FIND =
            "SELECT id, username, password_hash, salt, key_salt FROM users WHERE username = ?";

    public void insert(User user) throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getSalt());
            ps.setString(4, user.getKeySalt());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatabaseException("That username is already taken.", e);
        } catch (SQLException e) {
            throw new DatabaseException("Could not save the user: " + e.getMessage(), e);
        }
    }

    /** Returns null if no such user exists. */
    public User findByUsername(String username) throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(FIND)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password_hash"), rs.getString("salt"), rs.getString("key_salt"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read the user: " + e.getMessage(), e);
        }
    }
}
