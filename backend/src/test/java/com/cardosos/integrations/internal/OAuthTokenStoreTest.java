package com.cardosos.integrations.internal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class OAuthTokenStoreTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    OAuthTokenStore store;

    @Test
    void savesAndReadsBack() {
        store.save("TESTE_A", "acesso", "renovacao", Instant.parse("2026-09-01T10:00:00Z"), "scope-a");

        assertThat(store.find("TESTE_A")).get().satisfies(t -> {
            assertThat(t.getAccessToken()).isEqualTo("acesso");
            assertThat(t.getRefreshToken()).isEqualTo("renovacao");
            assertThat(t.getScope()).isEqualTo("scope-a");
        });
    }

    @Test
    void savingTheSameProviderTwiceUpdatesInsteadOfFailing() {
        // E isto que acontece a cada renovacao: o Strava devolve um refresh token novo e
        // grava-se por cima. Sem o update, a segunda gravacao rebentava por chave duplicada.
        store.save("TESTE_B", "acesso-1", "renovacao-1", Instant.now().plusSeconds(3600), "scope");
        store.save("TESTE_B", "acesso-2", "renovacao-2", Instant.now().plusSeconds(3600), "scope");

        assertThat(store.find("TESTE_B")).get().satisfies(t -> {
            assertThat(t.getAccessToken()).isEqualTo("acesso-2");
            assertThat(t.getRefreshToken()).isEqualTo("renovacao-2");
        });
    }

    @Test
    void aTokenAboutToExpireCountsAsExpired() {
        store.save("TESTE_C", "acesso", "renovacao", Instant.now().plusSeconds(30), "scope");

        // Margem de 60s: um token com 30 segundos de vida nao serve para a chamada
        // seguinte, e descobrir isso a meio dava um 401 evitavel.
        assertThat(store.find("TESTE_C")).get().extracting(t -> t.isExpired()).isEqualTo(true);
    }

    @Test
    void unknownProviderIsEmpty() {
        assertThat(store.find("NAO_EXISTE")).isEmpty();
    }
}
