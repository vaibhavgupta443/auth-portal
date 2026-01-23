package com.authportal.service;

import org.mindrot.jbcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PasswordService {

    private static final int SALT_ROUNDS = 12;

    /**
     * Hash password with BCrypt (salt is automatically generated and included)
     */
    public String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(SALT_ROUNDS));
    }

    /**
     * Verify password against hash
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Generate random salt (BCrypt handles this automatically, but exposed for
     * testing)
     */
    public String generateSalt() {
        return BCrypt.gensalt(SALT_ROUNDS);
    }
}
