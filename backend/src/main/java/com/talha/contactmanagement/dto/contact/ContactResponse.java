package com.talha.contactmanagement.dto.contact;

import java.time.LocalDateTime;
import java.util.List;

public record ContactResponse(
    Long id,
    String firstName,
    String lastName,
    String title,
    List<ContactEmailResponse> emails,
    List<ContactPhoneResponse> phones,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record ContactEmailResponse(Long id, String email, String label) {}
    public record ContactPhoneResponse(Long id, String phone, String label) {}
}
