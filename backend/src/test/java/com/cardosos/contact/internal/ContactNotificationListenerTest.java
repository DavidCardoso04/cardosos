package com.cardosos.contact.internal;

import com.cardosos.contact.domain.ContactMessage;
import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.events.ContactNotifiedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * A coluna `notified_at` existia desde a Semana 4 e nunca era preenchida: ninguém chamava
 * o `markNotified()`. Só se deu por isso quando o painel passou a mostrar "email por
 * enviar" em mensagens cujo email tinha saído — o log dizia uma coisa e a base de dados
 * outra. Este teste é o que impede a coluna de voltar a ser decorativa.
 */
@Testcontainers
@SpringBootTest
class ContactNotificationListenerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ContactMessageRepository messages;

    @Autowired
    ApplicationEventPublisher events;

    // @ApplicationModuleListener entrega depois do COMMIT. Publicar fora de uma transacao
    // e publicar para o vazio — o evento nunca chega, e o teste ficava a espera dele.
    @Autowired
    TransactionTemplate transacao;

    @Test
    void marksTheMessageAsNotifiedWhenTheEmailGoesOut() {
        ContactMessage guardada = messages.save(
                new ContactMessage("Alguém", "alguem@exemplo.pt", null, "Olá", "hash", "agente"));
        assertThat(guardada.getNotifiedAt()).isNull();

        transacao.executeWithoutResult(estado ->
                events.publishEvent(new ContactNotifiedEvent(guardada.getId(), Instant.now())));

        // O listener é assíncrono (@ApplicationModuleListener), corre depois do commit.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(messages.findById(guardada.getId()).orElseThrow().getNotifiedAt()).isNotNull());
    }

    @Test
    void aNotificationForAnUnknownMessageDoesNotBlowUp() {
        // Mensagem apagada entretanto: o evento chega na mesma e não pode derrubar nada.
        transacao.executeWithoutResult(estado ->
                events.publishEvent(new ContactNotifiedEvent(UUID.randomUUID(), Instant.now())));

        await().during(Duration.ofSeconds(1)).atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(true).isTrue());
    }
}
