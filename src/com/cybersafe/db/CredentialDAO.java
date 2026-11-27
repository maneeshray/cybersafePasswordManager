package com.cybersafe.db;

import com.cybersafe.exception.DatabaseException;
import com.cybersafe.model.Credential;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data access for the credentials table. Passwords handled here are already encrypted. */
public class CredentialDAO {
    private static final String INSERT =
            "INSERT INTO credentials (user_id, website, account_username, password_enc) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_USER =
            "SELECT id, website, account_username, password_enc FROM credentials WHERE user_id = ? ORDER BY website";
    private static final String UPDATE =
            "UPDATE credentials SET website = ?, account_username = ?, password_enc = ? WHERE id = ? AND user_id = ?";
    private static final String DELETE =
            "DELETE FROM credentials WHERE id = ? AND user_id = ?";

    public void insert(int userId, String website, String accountUsername, String encryptedPassword)
            throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT)) {
            ps.setInt(1, userId);
            ps.setString(2, website);
            ps.setString(3, accountUsername);
            ps.setString(4, encryptedPassword);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save the credential: " + e.getMessage(), e);
        }
    }

    public List<Credential> findByUser(int userId) throws DatabaseException {
        List<Credential> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Credential(rs.getInt("id"), rs.getString("website"),
                            rs.getString("account_username"), rs.getString("password_enc")));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read credentials: " + e.getMessage(), e);
        }
        return list;
    }

    /** @return true if a row was changed */
    public boolean update(int userId, int id, String website, String accountUsername, String encryptedPassword)
            throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, website);
            ps.setString(2, accountUsername);
            ps.setString(3, encryptedPassword);
            ps.setInt(4, id);
            ps.setInt(5, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update the credential: " + e.getMessage(), e);
        }
    }

    /** @return true if a row was removed */
    public boolean delete(int userId, int id) throws DatabaseException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete the credential: " + e.getMessage(), e);
        }
    }
}
