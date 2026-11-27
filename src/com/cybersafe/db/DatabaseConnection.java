package com.cybersafe.db;

import com.cybersafe.exception.DatabaseException;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Central place for the JDBC connection details. Settings are read from
 * config/db.properties (db.url, db.user, db.password); defaults point to a local MySQL server.
 */
public final class DatabaseConnection {
    private static final String CONFIG_FILE = "config/db.properties";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/cybersafe?createDatabaseIfNotExist=true"
            + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final String CREATE_USERS =
            "CREATE TABLE IF NOT EXISTS users ("
            + "id INT AUTO_INCREMENT PRIMARY KEY, "
            + "username VARCHAR(50) NOT NULL UNIQUE, "
            + "password_hash VARCHAR(128) NOT NULL, "
            + "salt VARCHAR(64) NOT NULL, "
            + "key_salt VARCHAR(64) NOT NULL, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB";
    private static final String CREATE_CREDENTIALS =
            "CREATE TABLE IF NOT EXISTS credentials ("
            + "id INT AUTO_INCREMENT PRIMARY KEY, "
            + "user_id INT NOT NULL, "
            + "website VARCHAR(100) NOT NULL, "
            + "account_username VARCHAR(100) NOT NULL, "
            + "password_enc TEXT NOT NULL, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
            + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
            + "CONSTRAINT fk_cred_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, "
            + "INDEX idx_cred_user (user_id)) ENGINE=InnoDB";

    private static final Properties CONFIG = loadConfig();

    private DatabaseConnection() { }

    private static Properties loadConfig() {
        Properties p = new Properties();
        String path = System.getProperty("cybersafe.config", CONFIG_FILE);
        try (FileInputStream in = new FileInputStream(path)) {
            p.load(in);
        } catch (IOException e) {
            // No config file: the defaults below are used.
        }
        return p;
    }

    private static String setting(String key, String defaultValue) {
        return System.getProperty("cybersafe." + key, CONFIG.getProperty(key, defaultValue));
    }

    /** Opens a new connection. Callers close it with try-with-resources. */
    public static Connection getConnection() throws DatabaseException {
        String driver = setting("db.driver", DEFAULT_DRIVER);
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("MySQL JDBC driver not found. Put mysql-connector-j.jar in the lib/ folder.", e);
        }
        try {
            return DriverManager.getConnection(
                    setting("db.url", DEFAULT_URL), setting("db.user", "root"), setting("db.password", ""));
        } catch (SQLException e) {
            throw new DatabaseException("Cannot connect to MySQL. Make sure the server is running and "
                    + "config/db.properties is correct. (" + e.getMessage() + ")", e);
        }
    }

    /** Creates the tables if they do not exist yet (same structure as database/cybersafe.sql). */
    public static void initializeSchema() throws DatabaseException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute(CREATE_USERS);
            st.execute(CREATE_CREDENTIALS);
        } catch (SQLException e) {
            throw new DatabaseException("Could not create the database tables: " + e.getMessage(), e);
        }
    }
}
