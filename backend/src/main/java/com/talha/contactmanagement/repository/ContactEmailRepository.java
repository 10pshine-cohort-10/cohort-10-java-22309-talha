package com.talha.contactmanagement.repository;

import com.talha.contactmanagement.entity.ContactEmail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactEmailRepository extends JpaRepository<ContactEmail, Long> {
}
