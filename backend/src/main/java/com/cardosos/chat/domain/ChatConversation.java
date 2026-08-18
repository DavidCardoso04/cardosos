package com.cardosos.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_conversation")
public class ChatConversation {

    @Id
    private UUID id;

    @Column(name = "session_key", nullable = false, unique = true, length = 64)
    private String sessionKey;

    @Column(length = 8)
    private String locale;

    @Column(name = "ip_hash", length = 64)
    private String ipHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    protected ChatConversation() {
        // JPA
    }

    public ChatConversation(String sessionKey, String locale, String ipHash) {
        this.id = UUID.randomUUID();
        this.sessionKey = sessionKey;
        this.locale = locale;
        this.ipHash = ipHash;
        this.createdAt = Instant.now();
        this.lastSeenAt = this.createdAt;
    }

    public void touch() {
        this.lastSeenAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getSessionKey() { return sessionKey; }
    public String getLocale() { return locale; }
    public Instant getLastSeenAt() { return lastSeenAt; }
}
