package com.thiago.fintrack.repository.auth;

import com.thiago.fintrack.entity.auth.AuthAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<AuthAccount, Long> {
    Optional<AuthAccount> findByEmail(String email);

    boolean existsByEmail(String email);
}
