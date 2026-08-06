package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface IntegrationSnapshotRepository extends JpaRepository<IntegrationSnapshot, UUID> {

    Optional<IntegrationSnapshot> findFirstBySourceAndKindAndCurrentTrue(String source, String kind);

    @Modifying
    @Query("update IntegrationSnapshot s set s.current = false where s.source = :source and s.kind = :kind and s.current = true")
    void markAllNotCurrent(String source, String kind);
}
