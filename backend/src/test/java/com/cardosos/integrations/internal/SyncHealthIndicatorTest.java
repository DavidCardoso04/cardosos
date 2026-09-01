package com.cardosos.integrations.internal;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * O que interessa provar aqui e a regra deliberada: dados velhos NAO poem a aplicacao a
 * DOWN. Um DOWN faria o Docker reiniciar o container por causa de uma sincronizacao
 * atrasada — indisponibilidade a fingir de saude, o oposto do RNF-05.
 */
class SyncHealthIndicatorTest {

    private final IntegrationSyncLogRepository repository = mock(IntegrationSyncLogRepository.class);
    private final CircuitBreakerRegistry registry = CircuitBreakerRegistry.ofDefaults();
    private final SyncHealthIndicator indicator = new SyncHealthIndicator(repository, registry, Duration.ofHours(6));

    private static IntegrationSyncLog logTerminadoEm(Instant finishedAt) {
        IntegrationSyncLog log = new IntegrationSyncLog("GITHUB", "MANUAL");
        // finishedAt so e preenchido pelo markSuccess, com o instante real; aqui e preciso
        // controlar a idade para testar a fronteira do "stale".
        ReflectionTestUtils.setField(log, "finishedAt", finishedAt);
        return log;
    }

    @Test
    void staleDataStillReportsUp() {
        when(repository.findFirstBySourceAndStatusOrderByStartedAtDesc(anyString(), anyString()))
                .thenReturn(Optional.of(logTerminadoEm(Instant.now().minusSeconds(60 * 60 * 30))));

        var health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("state", "stale");
    }

    @Test
    void recentSyncIsLive() {
        when(repository.findFirstBySourceAndStatusOrderByStartedAtDesc(anyString(), anyString()))
                .thenReturn(Optional.of(logTerminadoEm(Instant.now().minusSeconds(600))));

        var health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("state", "live");
        assertThat(health.getDetails()).containsKey("lastSuccessfulSync");
    }

    @Test
    void neverSyncedIsStillUpAndSaysSo() {
        when(repository.findFirstBySourceAndStatusOrderByStartedAtDesc(anyString(), anyString()))
                .thenReturn(Optional.empty());

        var health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("lastSuccessfulSync", "never");
        assertThat(health.getDetails()).containsEntry("githubCircuitBreaker", "CLOSED");
    }
}
