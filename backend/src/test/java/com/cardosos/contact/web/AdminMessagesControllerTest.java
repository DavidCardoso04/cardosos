package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessage;
import com.cardosos.contact.domain.ContactMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * São mensagens de pessoas reais, com o email delas. O primeiro teste aqui é o de estarem
 * fechadas — o resto só interessa depois disso.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class AdminMessagesControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ContactMessageRepository messages;

    @BeforeEach
    void limpar() {
        messages.deleteAll();
    }

    private ContactMessage guardar(String nome) {
        return messages.save(new ContactMessage(nome, nome.toLowerCase() + "@exemplo.pt",
                "Assunto", "Mensagem de " + nome, "hash", "agente"));
    }

    @Test
    void rejectsWithoutToken() throws Exception {
        guardar("Recrutadora");

        mockMvc.perform(get("/api/v1/admin/messages")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsTokenWithoutAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/messages").with(jwt().authorities(() -> "ROLE_VISITANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminSeesTheMessagesNewestFirst() throws Exception {
        guardar("Antiga");
        Thread.sleep(10);
        guardar("Recente");

        mockMvc.perform(get("/api/v1/admin/messages").with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("Recente"))
                .andExpect(jsonPath("$.unread").value(2));
    }

    @Test
    void neverExposesTheIpHashOrUserAgent() throws Exception {
        guardar("Alguem");

        // Existem para limitar abusos, não para serem lidos a par da mensagem.
        mockMvc.perform(get("/api/v1/admin/messages").with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].ipHash").doesNotExist())
                .andExpect(jsonPath("$.data[0].userAgent").doesNotExist());
    }

    @Test
    void markingAsReadIsIdempotent() throws Exception {
        ContactMessage guardada = guardar("Alguem");

        mockMvc.perform(patch("/api/v1/admin/messages/" + guardada.getId() + "/read")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNoContent());

        var primeiraLeitura = messages.findById(guardada.getId()).orElseThrow().getReadAt();
        assertThat(primeiraLeitura).isNotNull();

        mockMvc.perform(patch("/api/v1/admin/messages/" + guardada.getId() + "/read")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNoContent());

        // Reler não pode reescrever a data: perdia-se a informação de quando foi vista
        // pela primeira vez, que é a única que interessa.
        assertThat(messages.findById(guardada.getId()).orElseThrow().getReadAt())
                .isEqualTo(primeiraLeitura);
        assertThat(messages.countByReadAtIsNull()).isZero();
    }

    @Test
    void markingAnUnknownMessageIs404() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/messages/" + java.util.UUID.randomUUID() + "/read")
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNotFound());
    }
}
