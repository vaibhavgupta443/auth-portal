package com.authportal.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User extends PanacheEntity {

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(unique = true, nullable = false)
    public String email;

    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    public String passwordHash;

    @Column(nullable = false)
    public String salt;

    @Column(nullable = false)
    public Boolean isVerified = false;

    @Column(nullable = false, updatable = false)
    public LocalDateTime createdAt;

    public LocalDateTime verifiedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Panache provides built-in methods like:
    // User.findById(id)
    // User.find("email", email).firstResult()
    // User.listAll()
    // User.persist()
    // User.delete()

    public static User findByEmail(String email) {
        return find("LOWER(email)", email.toLowerCase()).firstResult();
    }

    public static boolean emailExists(String email) {
        return find("LOWER(email)", email.toLowerCase()).count() > 0;
    }
}
