package com.talha.contactmanagement.controller;

import com.talha.contactmanagement.dto.auth.AuthResponse;
import com.talha.contactmanagement.dto.auth.ChangePasswordRequest;
import com.talha.contactmanagement.dto.auth.LoginRequest;
import com.talha.contactmanagement.dto.auth.RegisterRequest;
import com.talha.contactmanagement.dto.user.UserProfileResponse;
import com.talha.contactmanagement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/profile")
    public UserProfileResponse profile(Authentication authentication) {
        return authService.getProfile((Long) authentication.getPrincipal());
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(
        Authentication authentication, @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword((Long) authentication.getPrincipal(), request);
        return ResponseEntity.noContent().build();
    }
}
