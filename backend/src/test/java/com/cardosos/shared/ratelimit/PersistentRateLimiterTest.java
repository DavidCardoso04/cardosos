package com.cardosos.shared.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class PersistentRateLimiterTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    PersistentRateLimiter limiter;

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void allowsUpToTheLimitAndThenBlocks() {
        String chave = "teste-" + UUID.randomUUID();

        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1)))
                .as("o quarto pedido na mesma janela e bloqueado")
                .isFalse();
    }

    @Test
    void countsAreSharedNotPerInstance() {
        // Duas instancias sobre a mesma base de dados: e este o cenario que o contador em
        // memoria falhava (item 3.4 do PENDENTES.md).
        String chave = "partilhado-" + UUID.randomUUID();
        PersistentRateLimiter outraInstancia = new PersistentRateLimiter(jdbcClient);

        assertThat(limiter.tryAcquire(chave, 2, Duration.ofHours(1))).isTrue();
        assertThat(outraInstancia.tryAcquire(chave, 2, Duration.ofHours(1))).isTrue();
        assertThat(outraInstancia.tryAcquire(chave, 2, Duration.ofHours(1)))
                .as("a segunda instancia conta o que a primeira ja gastou")
                .isFalse();
    }

    @Test
    void windowsAreAlignedToTheClock() {
        Instant meio = Instant.parse("2026-08-19T14:37:12Z");

        assertThat(PersistentRateLimiter.inicioDaJanela(meio, Duration.ofHours(1)))
                .isEqualTo(Instant.parse("2026-08-19T14:00:00Z"));
    }

    @Test
    void differentKeysDoNotShareCounts() {
        String a = "a-" + UUID.randomUUID();
        String b = "b-" + UUID.randomUUID();

        assertThat(limiter.tryAcquire(a, 1, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(b, 1, Duration.ofHours(1))).isTrue();
    }

    @Test
    void oldWindowsAreCleanedUp() {
        String chave = "antigo-" + UUID.randomUUID();
        jdbcClient.sql("insert into rate_limit_hit (bucket_key, window_start, hits) values (:chave, :janela, 5)")
                .param("chave", chave)
                .param("janela", java.sql.Timestamp.from(Instant.now().minus(Duration.ofDays(3))))
                .update();

        limiter.limparAntigas();

        Integer restantes = jdbcClient.sql("select count(*) from rate_limit_hit where bucket_key = :chave")
                .param("chave", chave)
                .query(Integer.class)
                .single();
        assertThat(restantes)
                .as("a tabela nao pode crescer sem fim com janelas que ja ninguem consulta")
                .isZero();
    }
}
