package com.manasbhardwaj.jobflow.auth.model;

public class AuthUser {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String role;

    public AuthUser(Long id, String email, String passwordHash, String role) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }
}
