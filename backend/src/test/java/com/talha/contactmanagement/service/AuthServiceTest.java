package com.talha.contactmanagement.service;

import com.talha.contactmanagement.dto.auth.ChangePasswordRequest;
import com.talha.contactmanagement.entity.User;
import com.talha.contactmanagement.exception.BadRequestException;
import com.talha.contactmanagement.repository.UserRepository;
import com.talha.contactmanagement.security.CustomUserDetailsService;
import com.talha.contactmanagement.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void changePasswordShouldSaveNewPasswordHash() {
        User user = new User();
        user.setPasswordHash("old-hash");
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "old-hash")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        authService.changePassword(5L, new ChangePasswordRequest("old-password", "new-password"));

        assertEquals("new-hash", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordShouldRejectIncorrectCurrentPassword() {
        User user = new User();
        user.setPasswordHash("stored-hash");
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "stored-hash")).thenReturn(false);

        assertThrows(BadRequestException.class, () ->
            authService.changePassword(5L, new ChangePasswordRequest("wrong-password", "new-password"))
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePasswordShouldRejectReusingCurrentPassword() {
        User user = new User();
        user.setPasswordHash("stored-hash");
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("same-password", "stored-hash")).thenReturn(true);

        assertThrows(BadRequestException.class, () ->
            authService.changePassword(5L, new ChangePasswordRequest("same-password", "same-password"))
        );

        verify(userRepository, never()).save(any(User.class));
    }
}
