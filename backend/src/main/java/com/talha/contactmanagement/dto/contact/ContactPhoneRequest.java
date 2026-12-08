package com.talha.contactmanagement.dto.contact;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactPhoneRequest(
    @NotBlank
    @Pattern(regexp = "^\\+?[0-9\\s()\\-]{7,30}$", message = "Phone number format is invalid")
    @Size(max = 30) String phone,
    @NotBlank @Size(max = 40) String label
) {}
