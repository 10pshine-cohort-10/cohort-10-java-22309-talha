package com.talha.contactmanagement.dto.contact;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ContactRequest(
    @NotBlank @Size(max = 80) String firstName,
    @NotBlank @Size(max = 80) String lastName,
    @Size(max = 120) String title,
    @Size(max = 20) List<@Valid ContactEmailRequest> emails,
    @Size(max = 20) List<@Valid ContactPhoneRequest> phones
) {}
