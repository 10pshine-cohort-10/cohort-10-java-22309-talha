package com.talha.contactmanagement.repository;

import com.talha.contactmanagement.entity.ContactPhone;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactPhoneRepository extends JpaRepository<ContactPhone, Long> {
}
