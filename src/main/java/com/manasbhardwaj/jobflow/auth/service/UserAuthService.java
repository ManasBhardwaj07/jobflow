package com.manasbhardwaj.jobflow.auth.service;

import com.manasbhardwaj.jobflow.auth.model.AuthUser;
import com.manasbhardwaj.jobflow.common.exception.AuthenticationFailedException;
import com.manasbhardwaj.jobflow.user.entity.User;
import com.manasbhardwaj.jobflow.user.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserAuthService {

    private final UserRepository userRepository;

    public UserAuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthUser loadByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AuthenticationFailedException("Invalid credentials")
                );

        return new AuthUser(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole()
        );
    }
}
