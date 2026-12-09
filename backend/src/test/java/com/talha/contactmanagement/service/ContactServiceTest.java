package com.talha.contactmanagement.service;

import com.talha.contactmanagement.dto.contact.ContactRequest;
import com.talha.contactmanagement.entity.Contact;
import com.talha.contactmanagement.entity.User;
import com.talha.contactmanagement.exception.ResourceNotFoundException;
import com.talha.contactmanagement.repository.ContactRepository;
import com.talha.contactmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {
    @Mock
    private ContactRepository contactRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ContactService contactService;

    @Test
    void createShouldAttachContactToRequestedUser() {
        User user = new User();
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(contactRepository.save(any(Contact.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ContactRequest request = new ContactRequest("Ada", "Lovelace", "Engineer", List.of(), List.of());
        Contact result = null;
        var response = contactService.create(7L, request);

        ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
        verify(contactRepository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertEquals("Ada", response.firstName());
        assertEquals("Lovelace", response.lastName());
    }

    @Test
    void getByIdShouldOnlyUseUserScopedRepositoryLookup() {
        Contact contact = new Contact();
        contact.setFirstName("Grace");
        contact.setLastName("Hopper");
        when(contactRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.of(contact));

        var response = contactService.getById(7L, 12L);

        assertEquals("Grace", response.firstName());
        verify(contactRepository).findByIdAndUserId(12L, 7L);
        verify(contactRepository, never()).findById(12L);
    }

    @Test
    void deleteShouldRejectContactOwnedByAnotherUser() {
        when(contactRepository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contactService.delete(7L, 12L));

        verify(contactRepository, never()).delete(any(Contact.class));
    }

    @Test
    void getAllShouldCapPageSizeAtOneHundred() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(new User()));
        when(contactRepository.searchByUser(eq(7L), isNull(), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of()));

        contactService.getAll(7L, " ", -1, 500);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(contactRepository).searchByUser(eq(7L), isNull(), pageableCaptor.capture());
        PageRequest pageable = (PageRequest) pageableCaptor.getValue();
        assertEquals(0, pageable.getPageNumber());
        assertEquals(100, pageable.getPageSize());
    }
}
