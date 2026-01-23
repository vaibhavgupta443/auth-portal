package com.authportal.service;

import com.authportal.dto.*;
import com.authportal.model.EmailToken;
import com.authportal.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class UserService {

    @Inject
    PasswordService passwordService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Transactional
    public UserResponse signup(SignupRequest request) {
        // Normalize email to lowercase
        String email = request.email.toLowerCase().trim();

        // Check if user already exists
        if (User.emailExists(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Create new user
        User user = new User();
        user.email = email;

        // Hash password with BCrypt (salt is auto-generated)
        user.passwordHash = passwordService.hashPassword(request.password);
        user.salt = "bcrypt"; // BCrypt includes salt in hash, this is just for schema
        user.isVerified = false;

        // Persist user
        user.persist();

        // Create email verification token
        EmailToken token = new EmailToken();
        token.user = user;
        token.persist();

        // Return user response (token will be sent via email by Node.js)
        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse login(LoginRequest request) {
        // Find user by email
        User user = User.findByEmail(request.email);

        if (user == null) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // Verify password
        if (!passwordService.verifyPassword(request.password, user.passwordHash)) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse verifyEmail(String token) {
        // Find token
        EmailToken emailToken = EmailToken.findByToken(token);

        if (emailToken == null) {
            throw new IllegalArgumentException("Invalid verification link");
        }

        // Check if expired
        if (emailToken.isExpired()) {
            throw new IllegalArgumentException("Verification link expired. Please request a new one.");
        }

        User user = emailToken.user;

        // Check if already verified
        if (user.isVerified) {
            return mapToUserResponse(user);
        }

        // Mark as verified
        user.isVerified = true;
        user.verifiedAt = LocalDateTime.now();
        user.persist();

        // Delete token (single use)
        emailToken.delete();

        return mapToUserResponse(user);
    }

    public UserResponse getUserById(Long userId) {
        User user = User.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        return mapToUserResponse(user);
    }

    public String getVerificationToken(Long userId) {
        EmailToken token = EmailToken.find("user.id", userId).firstResult();
        return token != null ? token.token : null;
    }

    @Transactional
    public void resendVerificationEmail(Long userId) {
        User user = User.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (user.isVerified) {
            throw new IllegalArgumentException("Email already verified");
        }

        // Delete old tokens
        EmailToken.delete("user.id", userId);

        // Create new token
        EmailToken token = new EmailToken();
        token.user = user;
        token.persist();
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.id,
                user.email,
                user.isVerified,
                user.createdAt != null ? user.createdAt.format(formatter) : null,
                user.verifiedAt != null ? user.verifiedAt.format(formatter) : null);
    }
}
