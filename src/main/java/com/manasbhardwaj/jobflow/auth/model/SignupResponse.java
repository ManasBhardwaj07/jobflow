package com.manasbhardwaj.jobflow.auth.model;

import com.manasbhardwaj.jobflow.common.enums.Role;

public class SignupResponse {

    private final Long id;
    private final String email;
    private final Role role;

    public SignupResponse(Long id, String email, Role role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}
