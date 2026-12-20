package com.thiago.fintrack.config;

import com.thiago.fintrack.entity.auth.AuthAccount;
import com.thiago.fintrack.repository.auth.AuthRepository;
import com.thiago.fintrack.security.AuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthConfig implements UserDetailsService {
    private final AuthRepository authRepository;

    @Override
    public AuthPrincipal loadUserByUsername(String email) throws UsernameNotFoundException {
        AuthAccount authAccount = authRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return new AuthPrincipal(
                authAccount.getUserId(),
                authAccount.getEmail(),
                authAccount.getPassword());
    }
}
