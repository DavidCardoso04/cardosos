package com.cardosos.integrations.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "integration_snapshot")
public class IntegrationSnapshot {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(nullable = false, length = 64)
    private String kind;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_json", nullable = false, columnDefinition = "jsonb")
    private String rawJson;

    @CreationTimestamp
    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @Column(name = "is_current", nullable = false)
    private boolean current;

    protected IntegrationSnapshot() {
        // JPA
    }

    public IntegrationSnapshot(String source, String kind, String rawJson) {
        this.source = source;
        this.kind = kind;
        this.rawJson = rawJson;
        this.current = true;
    }

    public UUID getId() { return id; }
    public String getSource() { return source; }
    public String getKind() { return kind; }
    public String getRawJson() { return rawJson; }
    public Instant getCapturedAt() { return capturedAt; }
    public boolean isCurrent() { return current; }
}
