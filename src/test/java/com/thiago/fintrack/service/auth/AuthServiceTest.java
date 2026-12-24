package com.thiago.fintrack.service.auth;

import com.thiago.fintrack.dto.request.auth.LoginRequest;
import com.thiago.fintrack.dto.request.auth.RegisterUserRequest;
import com.thiago.fintrack.dto.response.auth.LoginResponse;
import com.thiago.fintrack.dto.response.auth.RegisterUserResponse;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.entity.auth.AuthAccount;
import com.thiago.fintrack.exception.AlreadyExistsException;
import com.thiago.fintrack.repository.UserRepository;
import com.thiago.fintrack.repository.auth.AuthRepository;
import com.thiago.fintrack.config.TokenConfig;
import com.thiago.fintrack.security.AuthPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthRepository authRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private TokenConfig tokenConfig;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerUserShouldCreateUserAndAuthAccount() {
        RegisterUserRequest request = new RegisterUserRequest("Thiago", "test@email.com", "123456");
        User savedUser = new User(1L, "Thiago");

        when(authRepository.existsByEmail("test@email.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(authRepository.save(any(AuthAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterUserResponse response = authService.registerUser(request);

        assertEquals(1L, response.userId());
        assertEquals("Thiago", response.name());
        assertEquals("test@email.com", response.email());
        verify(authRepository).save(any(AuthAccount.class));
    }

    @Test
    void registerUserShouldRejectExistingEmail() {
        when(authRepository.existsByEmail("test@email.com")).thenReturn(true);

        assertThrows(AlreadyExistsException.class,
                () -> authService.registerUser(new RegisterUserRequest("Thiago", "test@email.com", "123456")));
    }

    @Test
    void loginUserShouldReturnGeneratedToken() {
        LoginRequest request = new LoginRequest("test@email.com", "123456");
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        AuthPrincipal principal = new AuthPrincipal(1L, "test@email.com", "encoded-password");

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(tokenConfig.generateToken(1L, "test@email.com")).thenReturn("jwt-token");

        LoginResponse response = authService.loginUser(request);

        assertEquals("jwt-token", response.token());
    }
}