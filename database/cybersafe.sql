-- CyberSafe Password Management System - MySQL 8 schema
-- Run once:  mysql -u root -p < database/cybersafe.sql
-- (The application also creates these tables automatically if they are missing.)

CREATE DATABASE IF NOT EXISTS cybersafe
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cybersafe;

-- Registered users. Only a salted PBKDF2-HMAC-SHA256 hash of the master password is stored.
CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,   -- Base64 hash of the master password
    salt          VARCHAR(64)  NOT NULL,   -- Base64 salt for the login hash
    key_salt      VARCHAR(64)  NOT NULL,   -- Base64 salt used to derive the AES key
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Saved credentials. password_enc holds Base64( IV || AES-256-GCM cipher text ).
CREATE TABLE IF NOT EXISTS credentials (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT          NOT NULL,
    website          VARCHAR(100) NOT NULL,
    account_username VARCHAR(100) NOT NULL,
    password_enc     TEXT         NOT NULL,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cred_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_cred_user (user_id)
) ENGINE=InnoDB;
