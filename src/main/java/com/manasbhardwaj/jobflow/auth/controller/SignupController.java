package com.manasbhardwaj.jobflow.auth.controller;

import com.manasbhardwaj.jobflow.auth.model.SignupRequest;
import com.manasbhardwaj.jobflow.auth.model.SignupResponse;
import com.manasbhardwaj.jobflow.user.entity.User;
import com.manasbhardwaj.jobflow.auth.service.SignupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class SignupController {

    private final SignupService signupService;

    public SignupController(SignupService signupService) {
        this.signupService = signupService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SignupResponse signup(@Valid @RequestBody SignupRequest request) {
        User user = signupService.signup(
                request.getEmail(),
                request.getPassword()
        );
        return new SignupResponse(user.getId(), user.getEmail(), user.getRole());
    }
}
