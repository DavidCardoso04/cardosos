package com.cardosos.chat.web;

import com.cardosos.chat.domain.ChatConversation;
import com.cardosos.chat.domain.ChatConversationRepository;
import com.cardosos.chat.domain.ChatMessage;
import com.cardosos.chat.domain.ChatMessageRepository;
import com.cardosos.chat.internal.ChatRateLimiter;
import com.cardosos.chat.internal.LlmClient;
import com.cardosos.chat.internal.PromptBuilder;
import com.cardosos.chat.web.dto.ChatRequest;
import com.cardosos.chat.web.dto.ChatResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;

@RestController
class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatConversationRepository conversations;
    private final ChatMessageRepository messages;
    private final ChatRateLimiter rateLimiter;
    private final PromptBuilder promptBuilder;
    private final LlmClient llm;
    private final String ipSalt;

    ChatController(ChatConversationRepository conversations, ChatMessageRepository messages,
                   ChatRateLimiter rateLimiter, PromptBuilder promptBuilder, LlmClient llm,
                   @Value("${contact.ip-salt:cardosos-local}") String ipSalt) {
        this.conversations = conversations;
        this.messages = messages;
        this.rateLimiter = rateLimiter;
        this.promptBuilder = promptBuilder;
        this.llm = llm;
        this.ipSalt = ipSalt;
    }

    @PostMapping("/api/v1/chat")
    @Transactional
    ChatResponse ask(@Valid @RequestBody ChatRequest request, HttpServletRequest http) {
        String ipHash = hashIp(clientIp(http));

        if (!rateLimiter.allowGlobal()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "O assistente atingiu o limite diario de perguntas. Tenta amanha, ou usa o formulario de contacto.");
        }
        if (!rateLimiter.allowIp(ipHash)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiadas perguntas seguidas. Espera um pouco antes de continuar.");
        }

        ChatConversation conversation = conversations.findBySessionKey(request.sessionKey())
                .orElseGet(() -> conversations.save(
                        new ChatConversation(request.sessionKey(), request.locale(), ipHash)));
        conversation.touch();

        List<LlmClient.ChatTurn> history = recentHistory(conversation);

        // A pergunta e guardada ANTES de chamar o modelo: se a chamada falhar, fica
        // registada na mesma, e conta para o limite diario — senao um modelo em baixo
        // transformava-se em quota infinita.
        messages.save(ChatMessage.user(conversation.getId(), request.message()));

        long started = System.currentTimeMillis();
        LlmClient.LlmResponse response = llm.complete(promptBuilder.systemPrompt(), history, request.message());
        long latency = System.currentTimeMillis() - started;

        if (response == null) {
            log.warn("Modelo indisponivel — pergunta guardada, sem resposta");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "O assistente esta indisponivel de momento. Tenta daqui a pouco, ou usa o formulario de contacto.");
        }

        messages.save(ChatMessage.assistant(conversation.getId(), response.reply(), response.model(),
                response.promptTokens(), response.completionTokens(), (int) latency));

        return new ChatResponse(response.reply(), conversation.getSessionKey(),
                new ChatResponse.Meta(response.model(), latency, rateLimiter.remainingToday()));
    }

    /** Ultimas 6 mensagens, por ordem cronologica — limite de custo do §749. */
    private List<LlmClient.ChatTurn> recentHistory(ChatConversation conversation) {
        List<ChatMessage> recent = new ArrayList<>(
                messages.findTop6ByConversationIdOrderByCreatedAtDesc(conversation.getId()));
        recent.sort(Comparator.comparing(ChatMessage::getCreatedAt));
        return recent.stream()
                .map(m -> new LlmClient.ChatTurn("USER".equals(m.getRole()) ? "user" : "assistant", m.getContent()))
                .toList();
    }

    private String clientIp(HttpServletRequest http) {
        String forwarded = http.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return http.getRemoteAddr();
    }

    private String hashIp(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest((ipSalt + ip).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }
}
