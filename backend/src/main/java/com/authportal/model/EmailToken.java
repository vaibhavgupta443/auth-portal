package com.authportal.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "email_tokens")
public class EmailToken extends PanacheEntity {

    @Column(unique = true, nullable = false)
    public String token;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @Column(nullable = false)
    public LocalDateTime expiresAt;

    @Column(nullable = false, updatable = false)
    public LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (token == null) {
            token = UUID.randomUUID().toString();
        }
        if (expiresAt == null) {
            expiresAt = LocalDateTime.now().plusHours(24);
        }
    }

    public static EmailToken findByToken(String token) {
        return find("token", token).firstResult();
    }

    public static void deleteExpiredTokens() {
        delete("expiresAt < ?1", LocalDateTime.now());
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
