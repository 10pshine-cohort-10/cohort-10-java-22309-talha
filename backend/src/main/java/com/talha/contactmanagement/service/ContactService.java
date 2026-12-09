package com.talha.contactmanagement.service;

import com.talha.contactmanagement.dto.common.PageResponse;
import com.talha.contactmanagement.dto.contact.ContactEmailRequest;
import com.talha.contactmanagement.dto.contact.ContactPhoneRequest;
import com.talha.contactmanagement.dto.contact.ContactRequest;
import com.talha.contactmanagement.dto.contact.ContactResponse;
import com.talha.contactmanagement.entity.Contact;
import com.talha.contactmanagement.entity.ContactEmail;
import com.talha.contactmanagement.entity.ContactPhone;
import com.talha.contactmanagement.entity.User;
import com.talha.contactmanagement.exception.ResourceNotFoundException;
import com.talha.contactmanagement.repository.ContactRepository;
import com.talha.contactmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ContactService {
    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public ContactService(ContactRepository contactRepository, UserRepository userRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    public ContactResponse create(Long userId, ContactRequest request) {
        User user = findUser(userId);
        Contact contact = new Contact();
        contact.setUser(user);
        applyRequest(contact, request);
        return toResponse(contactRepository.save(contact));
    }

    @Transactional(readOnly = true)
    public ContactResponse getById(Long userId, Long contactId) {
        return toResponse(findContact(userId, contactId));
    }

    @Transactional(readOnly = true)
    public PageResponse<ContactResponse> getAll(
        Long userId, String search, int page, int size
    ) {
        findUser(userId);
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String searchTerm = search == null || search.isBlank() ? null : search.trim();

        Page<ContactResponse> result = contactRepository.searchByUser(
            userId,
            searchTerm,
            PageRequest.of(safePage, safeSize, Sort.by("lastName").ascending().and(Sort.by("firstName").ascending()))
        ).map(this::toResponse);

        return new PageResponse<>(
            result.getContent(),
            result.getNumber(),
            result.getSize(),
            result.getTotalElements(),
            result.getTotalPages(),
            result.isLast()
        );
    }

    public ContactResponse update(Long userId, Long contactId, ContactRequest request) {
        Contact contact = findContact(userId, contactId);
        applyRequest(contact, request);
        return toResponse(contactRepository.save(contact));
    }

    public void delete(Long userId, Long contactId) {
        Contact contact = findContact(userId, contactId);
        contactRepository.delete(contact);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User account was not found"));
    }

    private Contact findContact(Long userId, Long contactId) {
        return contactRepository.findByIdAndUserId(contactId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Contact was not found"));
    }

    private void applyRequest(Contact contact, ContactRequest request) {
        contact.setFirstName(request.firstName().trim());
        contact.setLastName(request.lastName().trim());
        contact.setTitle(request.title() == null || request.title().isBlank() ? null : request.title().trim());

        contact.getEmails().clear();
        if (request.emails() != null) {
            for (ContactEmailRequest item : request.emails()) {
                ContactEmail email = new ContactEmail();
                email.setEmail(item.email().trim());
                email.setLabel(item.label().trim());
                contact.addEmail(email);
            }
        }

        contact.getPhones().clear();
        if (request.phones() != null) {
            for (ContactPhoneRequest item : request.phones()) {
                ContactPhone phone = new ContactPhone();
                phone.setPhone(item.phone().trim());
                phone.setLabel(item.label().trim());
                contact.addPhone(phone);
            }
        }
    }

    private ContactResponse toResponse(Contact contact) {
        List<ContactResponse.ContactEmailResponse> emails = contact.getEmails().stream()
            .map(item -> new ContactResponse.ContactEmailResponse(item.getId(), item.getEmail(), item.getLabel()))
            .toList();
        List<ContactResponse.ContactPhoneResponse> phones = contact.getPhones().stream()
            .map(item -> new ContactResponse.ContactPhoneResponse(item.getId(), item.getPhone(), item.getLabel()))
            .toList();

        return new ContactResponse(
            contact.getId(),
            contact.getFirstName(),
            contact.getLastName(),
            contact.getTitle(),
            emails,
            phones,
            contact.getCreatedAt(),
            contact.getUpdatedAt()
        );
    }
}
