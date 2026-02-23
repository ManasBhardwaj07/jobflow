package com.manasbhardwaj.jobflow.user.repository;

import com.manasbhardwaj.jobflow.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

}
