package com.manasbhardwaj.jobflow.auth.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequest() {
        // for Jackson
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
