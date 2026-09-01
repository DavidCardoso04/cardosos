package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntegrationSyncLogRepository extends JpaRepository<IntegrationSyncLog, Long> {

    Optional<IntegrationSyncLog> findFirstBySourceAndStatusOrderByStartedAtDesc(String source, String status);

    /** A ultima tentativa, tenha corrido bem ou mal — e o relogio do SyncScheduler. */
    Optional<IntegrationSyncLog> findFirstBySourceOrderByStartedAtDesc(String source);
}
