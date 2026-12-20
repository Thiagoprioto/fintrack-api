package com.thiago.fintrack.controller.auth;

import com.thiago.fintrack.dto.request.auth.LoginRequest;
import com.thiago.fintrack.dto.request.auth.RegisterUserRequest;
import com.thiago.fintrack.dto.response.auth.LoginResponse;
import com.thiago.fintrack.dto.response.auth.RegisterUserResponse;
import com.thiago.fintrack.service.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.loginUser(request));
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> createUser(@RequestBody @Valid RegisterUserRequest request){
        RegisterUserResponse created = authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
