package com.talha.contactmanagement.dto.user;

public record UserProfileResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phone
) {}
