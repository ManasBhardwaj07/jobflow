package com.manasbhardwaj.jobflow.auth.service;

import com.manasbhardwaj.jobflow.auth.model.AuthUser;
import com.manasbhardwaj.jobflow.common.exception.AuthenticationFailedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserAuthService userAuthService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserAuthService userAuthService,
                       PasswordEncoder passwordEncoder) {
        this.userAuthService = userAuthService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthUser authenticate(String email, String rawPassword) {
        AuthUser authUser = userAuthService.loadByEmail(email);

        if (!passwordEncoder.matches(rawPassword, authUser.getPasswordHash())) {
            throw new AuthenticationFailedException("Invalid credentials");
        }

        return authUser;
    }
}
