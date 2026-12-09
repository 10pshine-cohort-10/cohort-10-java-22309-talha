package com.talha.contactmanagement.controller;

import com.talha.contactmanagement.dto.common.PageResponse;
import com.talha.contactmanagement.dto.contact.ContactRequest;
import com.talha.contactmanagement.dto.contact.ContactResponse;
import com.talha.contactmanagement.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public PageResponse<ContactResponse> getAll(
        Authentication authentication,
        @RequestParam(required = false) String search,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return contactService.getAll((Long) authentication.getPrincipal(), search, page, size);
    }

    @GetMapping("/{contactId}")
    public ContactResponse getById(Authentication authentication, @PathVariable Long contactId) {
        return contactService.getById((Long) authentication.getPrincipal(), contactId);
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(
        Authentication authentication, @Valid @RequestBody ContactRequest request
    ) {
        ContactResponse response = contactService.create((Long) authentication.getPrincipal(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{contactId}")
    public ContactResponse update(
        Authentication authentication,
        @PathVariable Long contactId,
        @Valid @RequestBody ContactRequest request
    ) {
        return contactService.update((Long) authentication.getPrincipal(), contactId, request);
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable Long contactId) {
        contactService.delete((Long) authentication.getPrincipal(), contactId);
        return ResponseEntity.noContent().build();
    }
}
