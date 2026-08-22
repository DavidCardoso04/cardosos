package com.cardosos.integrations.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TESTE NAO NEGOCIAVEL 3 (Documento Tecnico §1365): webhook com assinatura invalida
 * devolve 401 e nao processa nada.
 *
 * Precisa do contexto completo (@SpringBootTest): com @WebMvcTest a seguranca nao carrega
 * e um teste destes devolve 200 onde devia dar 401 — ja aconteceu neste projeto.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class GithubWebhookControllerTest {

    private static final String SEGREDO = "segredo-de-teste";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("github.webhook-secret", () -> SEGREDO);
    }

    @Autowired
    MockMvc mockMvc;

    private static String assinar(String corpo) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SEGREDO.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(corpo.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void invalidSignatureIsRejected() throws Exception {
        String corpo = "{\"ref\":\"refs/heads/main\"}";

        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .header("X-Hub-Signature-256",
                                "sha256=0000000000000000000000000000000000000000000000000000000000000000")
                        .content(corpo))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingSignatureIsRejected() throws Exception {
        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .content("{\"ref\":\"refs/heads/main\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signatureOfAnotherBodyIsRejected() throws Exception {
        // O ataque obvio: apanhar uma assinatura valida e reutiliza-la noutro corpo.
        String assinaturaDeOutroCorpo = assinar("{\"ref\":\"refs/heads/outra\"}");

        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .header("X-Hub-Signature-256", assinaturaDeOutroCorpo)
                        .content("{\"ref\":\"refs/heads/main\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validSignatureIsAccepted() throws Exception {
        String corpo = "{\"ref\":\"refs/heads/main\"}";

        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .header("X-Hub-Signature-256", assinar(corpo))
                        .content(corpo))
                .andExpect(status().isAccepted());
    }
}
