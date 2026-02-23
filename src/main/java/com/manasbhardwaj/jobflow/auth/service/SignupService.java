package com.manasbhardwaj.jobflow.auth.service;

import com.manasbhardwaj.jobflow.user.entity.User;
import com.manasbhardwaj.jobflow.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SignupService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SignupService(UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User signup(String email, String rawPassword) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        String hashedPassword = passwordEncoder.encode(rawPassword);

        User user = new User(
                email,
                hashedPassword,
                "USER"   // default role, hardcoded on purpose
        );

        return userRepository.save(user);
    }
}
