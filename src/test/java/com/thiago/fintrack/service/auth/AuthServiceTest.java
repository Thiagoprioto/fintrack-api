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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
        RegisterUserRequest request = new RegisterUserRequest("Test", "test@email.com", "123456");
        User savedUser = new User(1L, "Test");

        when(authRepository.existsByEmail("test@email.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(authRepository.save(any(AuthAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterUserResponse response = authService.registerUser(request);

        assertEquals(1L, response.userId());
        assertEquals("Test", response.name());
        assertEquals("test@email.com", response.email());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("Test", userCaptor.getValue().getName());

        ArgumentCaptor<AuthAccount> authAccountCaptor = ArgumentCaptor.forClass(AuthAccount.class);
        verify(authRepository).save(authAccountCaptor.capture());
        assertSame(savedUser, authAccountCaptor.getValue().getUser());
        assertEquals("test@email.com", authAccountCaptor.getValue().getEmail());
        assertEquals("encoded-password", authAccountCaptor.getValue().getPassword());
        verify(passwordEncoder).encode("123456");
    }

    @Test
    void registerUserShouldRejectExistingEmail() {
        when(authRepository.existsByEmail("test@email.com")).thenReturn(true);

        assertThrows(AlreadyExistsException.class,
                () -> authService.registerUser(new RegisterUserRequest("Test", "test@email.com", "123456")));

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
        verify(authRepository, never()).save(any(AuthAccount.class));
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
        ArgumentCaptor<Authentication> authenticationCaptor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(authenticationCaptor.capture());
        assertEquals("test@email.com", authenticationCaptor.getValue().getName());
        assertEquals("123456", authenticationCaptor.getValue().getCredentials());
        verify(tokenConfig).generateToken(1L, "test@email.com");
    }

    @Test
    void loginUserShouldRejectInvalidCredentials() {
        LoginRequest request = new LoginRequest("wrong_email@email.com", "wrong-password");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.loginUser(request));

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(captor.capture());

        assertEquals("wrong_email@email.com", captor.getValue().getName());
        assertEquals("wrong-password", captor.getValue().getCredentials());
    }
}