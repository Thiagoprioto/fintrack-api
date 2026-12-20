package com.thiago.fintrack.service.auth;

import com.thiago.fintrack.config.TokenConfig;
import com.thiago.fintrack.dto.request.auth.LoginRequest;
import com.thiago.fintrack.dto.request.auth.RegisterUserRequest;
import com.thiago.fintrack.dto.response.auth.LoginResponse;
import com.thiago.fintrack.dto.response.auth.RegisterUserResponse;
import com.thiago.fintrack.entity.auth.AuthAccount;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.exception.AlreadyExistsException;
import com.thiago.fintrack.repository.auth.AuthRepository;
import com.thiago.fintrack.repository.UserRepository;
import com.thiago.fintrack.security.AuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenConfig tokenConfig;

    @Transactional
    public LoginResponse loginUser(LoginRequest request){
        UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        Authentication authentication = authenticationManager.authenticate(userAndPass);
        AuthPrincipal principal = (AuthPrincipal) authentication.getPrincipal();
        String token = tokenConfig.generateToken(principal.userId(), principal.email());
        return new LoginResponse(token);
    }

    @Transactional
    public RegisterUserResponse registerUser(RegisterUserRequest request){
        if (authRepository.existsByEmail(request.email())){
            throw new AlreadyExistsException("Email já cadastrado");
        }

        User newUser = new User();
        newUser.setName(request.name());
        User saved = userRepository.save(newUser);

        AuthAccount authAccount = new AuthAccount();
        authAccount.setUser(saved);
        authAccount.setEmail(request.email());
        authAccount.setPassword(passwordEncoder.encode(request.password()));
        authRepository.save(authAccount);

        return new RegisterUserResponse(saved.getId(), saved.getName(), authAccount.getEmail());
    }
}
