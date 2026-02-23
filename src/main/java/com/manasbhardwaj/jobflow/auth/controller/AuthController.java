package com.manasbhardwaj.jobflow.auth.controller;

import com.manasbhardwaj.jobflow.auth.jwt.JwtService;
import com.manasbhardwaj.jobflow.auth.model.AuthUser;
import com.manasbhardwaj.jobflow.auth.model.LoginRequest;
import com.manasbhardwaj.jobflow.auth.model.LoginResponse;
import com.manasbhardwaj.jobflow.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService,
                          JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        AuthUser authUser = authService.authenticate(
                request.getEmail(),
                request.getPassword()
        );

        String token = jwtService.generateToken(authUser);

        return new LoginResponse(token);
    }
}
