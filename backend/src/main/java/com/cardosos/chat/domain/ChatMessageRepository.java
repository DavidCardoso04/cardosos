package com.cardosos.chat.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    /** Historico enviado ao modelo — limitado a 6 por controlo de custo. */
    List<ChatMessage> findTop6ByConversationIdOrderByCreatedAtDesc(UUID conversationId);

    /**
     * Sustenta o limite global de 200/dia. A contagem vem da base de dados, e nao de
     * memoria, para o teto sobreviver a reinicios — um contador em memoria zerava a
     * cada deploy e o limite deixava de existir na pratica.
     */
    long countByRoleAndCreatedAtAfter(String role, Instant since);
}
