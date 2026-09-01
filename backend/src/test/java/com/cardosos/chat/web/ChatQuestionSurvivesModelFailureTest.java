package com.cardosos.chat.web;

import com.cardosos.chat.domain.ChatMessageRepository;
import com.cardosos.chat.internal.ChatStore;
import com.cardosos.chat.internal.LlmClient;
import com.cardosos.chat.internal.PromptBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pelo endpoint a serio e contra a base de dados a serio, que e a unica maneira de ver
 * esta garantia: se alguem repuser @Transactional no ChatController, a excecao do modelo
 * em baixo volta a desfazer a gravacao e este teste falha.
 *
 * Havia um teste no ChatControllerTest, "persistsTheQuestionEvenWhenTheModelIsDown", que
 * verificava messages.save(...) num @WebMvcTest. Passava sempre: com o repositorio em mock
 * nao ha transacao para desfazer. A producao fazia o contrario do que ele dizia proteger —
 * a pergunta desaparecia e o limite diario nao contava a tentativa.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class ChatQuestionSurvivesModelFailureTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @MockitoBean
    LlmClient llm;

    @MockitoBean
    PromptBuilder promptBuilder;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ChatStore store;

    @Autowired
    ChatMessageRepository messages;

    @Test
    void aPerguntaFicaGravadaQuandoOModeloFalha() throws Exception {
        when(promptBuilder.systemPrompt()).thenReturn("regras");
        when(llm.complete(any(), any(), any())).thenReturn(null);

        Instant antes = Instant.now();
        long perguntasAntes = messages.countByRoleAndCreatedAtAfter("USER", antes.minus(Duration.ofHours(1)));
        String sessao = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionKey\":\"" + sessao + "\",\"message\":\"O David sabe Java?\",\"locale\":\"pt\"}"))
                .andExpect(status().isServiceUnavailable());

        // O visitante levou 503, mas a pergunta ficou. E o que faz o limite diario contar
        // tentativas falhadas em vez de as oferecer de graca.
        assertThat(messages.countByRoleAndCreatedAtAfter("USER", antes.minus(Duration.ofHours(1))))
                .isEqualTo(perguntasAntes + 1);
    }

    @Test
    void oHistoricoNaoIncluiAPerguntaQueEstaASerFeita() {
        String sessao = UUID.randomUUID().toString();

        store.registarPergunta(sessao, "pt", "hash-de-teste", "primeira");
        ChatStore.Pergunta segunda = store.registarPergunta(sessao, "pt", "hash-de-teste", "segunda");

        // A primeira aparece no historico da segunda; a segunda nao aparece no seu
        // proprio. Senao ia ao modelo duas vezes.
        assertThat(segunda.historico()).hasSize(1);
        assertThat(segunda.historico().get(0).getContent()).isEqualTo("primeira");
    }
}
