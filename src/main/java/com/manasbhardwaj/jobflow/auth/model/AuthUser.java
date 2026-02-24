package com.manasbhardwaj.jobflow.auth.model;

import com.manasbhardwaj.jobflow.common.enums.Role;

public class AuthUser {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final Role role;

    public AuthUser(Long id, String email, String passwordHash, Role role) {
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

    public Role getRole() {
        return role;
    }
}
