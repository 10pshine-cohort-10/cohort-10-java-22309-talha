package com.talha.contactmanagement.dto.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactEmailRequest(
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(max = 40) String label
) {}
