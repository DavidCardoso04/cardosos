package com.cardosos.contact.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, UUID> {

    List<ContactMessage> findTop50ByOrderBySubmittedAtDesc();

    long countByReadAtIsNull();
}
