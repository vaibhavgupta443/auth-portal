package com.authportal.dto;

public class UserResponse {
    public Long id;
    public String email;
    public Boolean isVerified;
    public String createdAt;
    public String verifiedAt;

    public UserResponse() {
    }

    public UserResponse(Long id, String email, Boolean isVerified, String createdAt, String verifiedAt) {
        this.id = id;
        this.email = email;
        this.isVerified = isVerified;
        this.createdAt = createdAt;
        this.verifiedAt = verifiedAt;
    }
}
