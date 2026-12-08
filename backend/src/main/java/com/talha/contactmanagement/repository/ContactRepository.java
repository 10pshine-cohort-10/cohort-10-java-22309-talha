package com.talha.contactmanagement.repository;

import com.talha.contactmanagement.entity.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    @Query("""
        SELECT c FROM Contact c
        WHERE c.user.id = :userId
          AND (:search IS NULL
               OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Contact> searchByUser(
        @Param("userId") Long userId,
        @Param("search") String search,
        Pageable pageable
    );

    Optional<Contact> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);
}
