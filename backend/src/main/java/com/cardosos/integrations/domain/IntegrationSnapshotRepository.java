package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface IntegrationSnapshotRepository extends JpaRepository<IntegrationSnapshot, UUID> {

    Optional<IntegrationSnapshot> findFirstBySourceAndKindAndCurrentTrue(String source, String kind);

    /**
     * Apaga todos os snapshots de uma fonte/tipo, antes de guardar o novo. Substituiu o
     * markAllNotCurrent: os antigos nunca eram lidos e a tabela so crescia.
     */
    @Modifying
    @Query("delete from IntegrationSnapshot s where s.source = :source and s.kind = :kind")
    void deleteBySourceAndKind(String source, String kind);
}
