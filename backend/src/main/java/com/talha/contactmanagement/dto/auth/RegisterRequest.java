package com.talha.contactmanagement.dto.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank @Size(max = 80) String firstName,
    @NotBlank @Size(max = 80) String lastName,
    @Email @Size(max = 255) String email,
    @Pattern(regexp = "^\\+?[0-9\\s()\\-]{7,30}$", message = "Phone number format is invalid")
    @Size(max = 30) String phone,
    @NotBlank @Size(min = 8, max = 72, message = "Password must contain 8 to 72 characters")
    String password
) {
    @AssertTrue(message = "Provide at least an email address or a phone number")
    public boolean isContactMethodProvided() {
        return (email != null && !email.isBlank()) || (phone != null && !phone.isBlank());
    }
}
