package com.cardosos.integrations.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "integration_sync_log")
public class IntegrationSyncLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(name = "trigger_type", nullable = false, length = 16)
    private String triggerType;

    @Column(name = "items_synced")
    private Integer itemsSynced;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    protected IntegrationSyncLog() {
        // JPA
    }

    public IntegrationSyncLog(String source, String triggerType) {
        this.source = source;
        this.triggerType = triggerType;
        this.status = "RUNNING";
        this.startedAt = Instant.now();
    }

    public void markSuccess(int itemsSynced, long durationMs) {
        this.status = "SUCCESS";
        this.itemsSynced = itemsSynced;
        this.durationMs = (int) durationMs;
        this.finishedAt = Instant.now();
    }

    public void markFailed(String errorMessage, long durationMs) {
        this.status = "FAILED";
        this.errorMessage = errorMessage;
        this.durationMs = (int) durationMs;
        this.finishedAt = Instant.now();
    }

    public String getStatus() { return status; }
    public String getSource() { return source; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
}
