package com.talha.contactmanagement.dto.auth;

import com.talha.contactmanagement.dto.user.UserProfileResponse;

public record AuthResponse(
    String token,
    String tokenType,
    UserProfileResponse user
) {}
