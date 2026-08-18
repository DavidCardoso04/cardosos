package com.cardosos.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_message")
public class ChatMessage {

    /** A coluna e BIGSERIAL, logo a geracao e da base de dados. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(nullable = false, length = 16)
    private String role;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(length = 64)
    private String model;

    @Column(name = "prompt_tokens")
    private Integer promptTokens;

    @Column(name = "completion_tokens")
    private Integer completionTokens;

    @Column(name = "latency_ms")
    private Integer latencyMs;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ChatMessage() {
        // JPA
    }

    /** Pergunta do visitante: sem modelo, sem tokens, sem latencia. */
    public static ChatMessage user(UUID conversationId, String content) {
        ChatMessage m = new ChatMessage();
        m.conversationId = conversationId;
        m.role = "USER";
        m.content = content;
        m.createdAt = Instant.now();
        return m;
    }

    public static ChatMessage assistant(UUID conversationId, String content, String model,
                                        Integer promptTokens, Integer completionTokens, Integer latencyMs) {
        ChatMessage m = new ChatMessage();
        m.conversationId = conversationId;
        m.role = "ASSISTANT";
        m.content = content;
        m.model = model;
        m.promptTokens = promptTokens;
        m.completionTokens = completionTokens;
        m.latencyMs = latencyMs;
        m.createdAt = Instant.now();
        return m;
    }

    public Long getId() { return id; }
    public UUID getConversationId() { return conversationId; }
    public String getRole() { return role; }
    public String getContent() { return content; }
    public String getModel() { return model; }
    public Integer getPromptTokens() { return promptTokens; }
    public Integer getCompletionTokens() { return completionTokens; }
    public Instant getCreatedAt() { return createdAt; }
}
