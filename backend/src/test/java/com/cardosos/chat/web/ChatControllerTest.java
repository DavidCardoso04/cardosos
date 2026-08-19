package com.cardosos.chat.web;

import com.cardosos.auth.internal.SecurityConfig;
import com.cardosos.chat.domain.ChatConversation;
import com.cardosos.chat.domain.ChatConversationRepository;
import com.cardosos.chat.domain.ChatMessage;
import com.cardosos.chat.domain.ChatMessageRepository;
import com.cardosos.chat.internal.ChatRateLimiter;
import com.cardosos.chat.internal.LlmClient;
import com.cardosos.chat.internal.PromptBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @Import obrigatorio: sem a cadeia de filtros real o @WebMvcTest deixa tudo passar.
@WebMvcTest(ChatController.class)
@Import(SecurityConfig.class)
class ChatControllerTest {

    private static final String SESSION = "0f4a1b2c-3d4e-5f60-7a8b-9c0d1e2f3a4b";

    @Autowired
    MockMvc mockMvc;

    @MockitoBean ChatConversationRepository conversations;
    @MockitoBean ChatMessageRepository messages;
    @MockitoBean ChatRateLimiter rateLimiter;
    @MockitoBean PromptBuilder promptBuilder;
    @MockitoBean LlmClient llm;
    @MockitoBean JwtDecoder jwtDecoder;

    @BeforeEach
    void permitirPorOmissao() {
        when(rateLimiter.allowGlobal()).thenReturn(true);
        when(rateLimiter.allowIp(anyString())).thenReturn(true);
        when(rateLimiter.remainingToday()).thenReturn(183L);
        when(promptBuilder.systemPrompt()).thenReturn("regras + contexto");
        when(conversations.findBySessionKey(SESSION)).thenReturn(Optional.empty());
        when(conversations.save(any())).thenAnswer(i -> i.getArgument(0));
        when(messages.findTop6ByConversationIdOrderByCreatedAtDesc(any())).thenReturn(List.of());
    }

    private String body(String message) {
        return "{\"sessionKey\":\"" + SESSION + "\",\"message\":\"" + message + "\",\"locale\":\"pt\"}";
    }

    @Test
    void answersWithTheModelReplyAndMeta() throws Exception {
        when(llm.complete(any(), any(), any()))
                .thenReturn(new LlmClient.LlmResponse("O David trabalha com Java.", "deepseek-chat", 1200, 42));

        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON).content(body("Java?")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("O David trabalha com Java."))
                .andExpect(jsonPath("$.sessionKey").value(SESSION))
                .andExpect(jsonPath("$.meta.model").value("deepseek-chat"))
                .andExpect(jsonPath("$.meta.remainingToday").value(183));
    }

    @Test
    void rejectsEmptyMessage() throws Exception {
        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON).content(body("")))
                .andExpect(status().isBadRequest());

        verify(llm, never()).complete(any(), any(), any());
    }

    @Test
    void rejectsMalformedSessionKey() throws Exception {
        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionKey\":\"'; DROP TABLE chat_message; --\",\"message\":\"ola\",\"locale\":\"pt\"}"))
                .andExpect(status().isBadRequest());

        verify(llm, never()).complete(any(), any(), any());
    }

    @Test
    void returns429WhenTheDailyCapIsReached() throws Exception {
        when(rateLimiter.allowGlobal()).thenReturn(false);

        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON).content(body("Java?")))
                .andExpect(status().isTooManyRequests());

        verify(llm, never()).complete(any(), any(), any());
    }

    @Test
    void returns429WhenTheSameIpAsksTooOften() throws Exception {
        when(rateLimiter.allowIp(anyString())).thenReturn(false);

        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON).content(body("Java?")))
                .andExpect(status().isTooManyRequests());
    }

    /**
     * Modelo em baixo: 503 para o visitante, mas a pergunta fica guardada. Sem isto,
     * uma falha do modelo apagaria o registo de que alguem perguntou — e o limite
     * diario deixaria de contar essas tentativas.
     */
    @Test
    void persistsTheQuestionEvenWhenTheModelIsDown() throws Exception {
        when(llm.complete(any(), any(), any())).thenReturn(null);

        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON).content(body("Java?")))
                .andExpect(status().isServiceUnavailable());

        verify(messages).save(any(ChatMessage.class));
    }
}
