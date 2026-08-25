package com.cardosos.contact.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contact_message")
public class ContactMessage {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(length = 200)
    private String subject;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Column(name = "ip_hash", length = 64)
    private String ipHash;

    @Column(name = "user_agent", length = 400)
    private String userAgent;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    @Column(name = "read_at")
    private Instant readAt;

    protected ContactMessage() {
        // JPA
    }

    public ContactMessage(String name, String email, String subject, String message,
                          String ipHash, String userAgent) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.ipHash = ipHash;
        this.userAgent = userAgent;
        this.submittedAt = Instant.now();
    }

    public void markNotified() {
        this.notifiedAt = Instant.now();
    }

    /** Marcar como lida no painel. Idempotente: reler nao muda a data da primeira vez. */
    public void markRead() {
        if (readAt == null) {
            this.readAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getNotifiedAt() { return notifiedAt; }
    public Instant getReadAt() { return readAt; }
}
