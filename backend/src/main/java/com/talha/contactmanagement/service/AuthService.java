package com.talha.contactmanagement.service;

import com.talha.contactmanagement.dto.auth.AuthResponse;
import com.talha.contactmanagement.dto.auth.ChangePasswordRequest;
import com.talha.contactmanagement.dto.auth.LoginRequest;
import com.talha.contactmanagement.dto.auth.RegisterRequest;
import com.talha.contactmanagement.dto.user.UserProfileResponse;
import com.talha.contactmanagement.entity.User;
import com.talha.contactmanagement.exception.BadRequestException;
import com.talha.contactmanagement.exception.ResourceNotFoundException;
import com.talha.contactmanagement.repository.UserRepository;
import com.talha.contactmanagement.security.CustomUserDetailsService;
import com.talha.contactmanagement.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        CustomUserDetailsService userDetailsService,
        JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        String phone = normalize(request.phone());

        if (email != null && userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with this email already exists");
        }
        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new BadRequestException("An account with this phone number already exists");
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User
            .withUsername("user:" + savedUser.getId())
            .password(savedUser.getPasswordHash())
            .authorities("ROLE_USER")
            .build();
        return createAuthResponse(savedUser, userDetails);
    }

    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();
        User user;
        try {
            user = userDetailsService.findAccountByIdentifier(identifier);
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException exception) {
            throw new BadRequestException("Invalid email/phone number or password");
        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken("user:" + user.getId(), request.password())
            );
        } catch (AuthenticationException exception) {
            throw new BadRequestException("Invalid email/phone number or password");
        }

        UserDetails userDetails = org.springframework.security.core.userdetails.User
            .withUsername("user:" + user.getId())
            .password(user.getPasswordHash())
            .authorities("ROLE_USER")
            .build();
        return createAuthResponse(user, userDetails);
    }

    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User account was not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User account was not found"));
        return toProfile(user);
    }

    private AuthResponse createAuthResponse(User user, UserDetails userDetails) {
        return new AuthResponse(jwtService.generateToken(userDetails), "Bearer", toProfile(user));
    }

    private UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhone());
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
