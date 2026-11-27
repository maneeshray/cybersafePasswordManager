package com.cybersafe.security;

import com.cybersafe.exception.CyberSafeException;

/** Abstraction for two-way encryption of stored credential passwords. */
public interface Encryptor {
    String encrypt(String plainText) throws CyberSafeException;
    String decrypt(String cipherText) throws CyberSafeException;
}
