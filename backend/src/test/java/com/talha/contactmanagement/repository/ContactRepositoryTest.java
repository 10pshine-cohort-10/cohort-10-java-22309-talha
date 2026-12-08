package com.talha.contactmanagement.repository;

import com.talha.contactmanagement.entity.Contact;
import com.talha.contactmanagement.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ContactRepositoryTest {
    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void searchReturnsOnlyContactsOwnedByRequestedUser() {
        User firstUser = createUser("Ayesha", "Khan", "ayesha@example.com");
        User secondUser = createUser("Ali", "Raza", "ali@example.com");

        Contact firstContact = createContact(firstUser, "Sara", "Ahmed");
        createContact(secondUser, "Sara", "Malik");

        var results = contactRepository.searchByUser(
            firstUser.getId(), "sara", org.springframework.data.domain.PageRequest.of(0, 10)
        );

        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent()).extracting(Contact::getLastName)
            .containsExactly(firstContact.getLastName());
    }

    @Test
    void findByIdAndUserIdDoesNotReturnAnotherUsersContact() {
        User owner = createUser("Hina", "Ali", "hina@example.com");
        User otherUser = createUser("Zain", "Ahmed", "zain@example.com");
        Contact contact = createContact(owner, "Usman", "Khan");

        assertThat(contactRepository.findByIdAndUserId(contact.getId(), owner.getId())).isPresent();
        assertThat(contactRepository.findByIdAndUserId(contact.getId(), otherUser.getId())).isEmpty();
    }

    private User createUser(String firstName, String lastName, String email) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPasswordHash("test-hash");
        return userRepository.save(user);
    }

    private Contact createContact(User user, String firstName, String lastName) {
        Contact contact = new Contact();
        contact.setFirstName(firstName);
        contact.setLastName(lastName);
        user.addContact(contact);
        return contactRepository.save(contact);
    }
}
