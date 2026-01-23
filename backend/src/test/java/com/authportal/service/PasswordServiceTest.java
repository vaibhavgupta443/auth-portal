package com.authportal.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private final PasswordService passwordService = new PasswordService();

    @Test
    void testHashPassword() {
        String plainPassword = "SecurePass123!";
        String hashed = passwordService.hashPassword(plainPassword);

        assertNotNull(hashed);
        assertNotEquals(plainPassword, hashed);
        assertTrue(hashed.startsWith("$2a$")); // BCrypt hash format
    }

    @Test
    void testHashPassword_DifferentSalts() {
        String plainPassword = "SamePassword123";
        String hash1 = passwordService.hashPassword(plainPassword);
        String hash2 = passwordService.hashPassword(plainPassword);

        // Same password should produce different hashes (different salts)
        assertNotEquals(hash1, hash2);
    }

    @Test
    void testVerifyPassword_Correct() {
        String plainPassword = "MyPassword123!";
        String hashed = passwordService.hashPassword(plainPassword);

        assertTrue(passwordService.verifyPassword(plainPassword, hashed));
    }

    @Test
    void testVerifyPassword_Incorrect() {
        String plainPassword = "CorrectPassword123";
        String wrongPassword = "WrongPassword456";
        String hashed = passwordService.hashPassword(plainPassword);

        assertFalse(passwordService.verifyPassword(wrongPassword, hashed));
    }

    @Test
    void testVerifyPassword_InvalidHash() {
        String plainPassword = "Password123";
        String invalidHash = "invalid_hash_format";

        assertFalse(passwordService.verifyPassword(plainPassword, invalidHash));
    }

    @Test
    void testGenerateSalt() {
        String salt1 = passwordService.generateSalt();
        String salt2 = passwordService.generateSalt();

        assertNotNull(salt1);
        assertNotNull(salt2);
        assertNotEquals(salt1, salt2); // Each salt should be unique
    }
}
