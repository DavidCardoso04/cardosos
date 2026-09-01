package com.cardosos.integrations.internal;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Estado da sincronizacao no /actuator/health. O indicador da base de dados ja vem do
 * Spring; o que falta e o que e proprio deste sistema: quando foi a ultima sincronizacao
 * com sucesso e se o disjuntor do GitHub esta aberto.
 *
 * REGRA DELIBERADA: nunca devolve DOWN por dados velhos. Um DOWN poe o Docker a
 * reiniciar o container e o balanceador a tirar a instancia de servico — quando o
 * servico esta perfeitamente capaz de continuar a servir os ultimos dados validos.
 * Seria transformar degradacao graciosa em indisponibilidade, o oposto do RNF-05.
 * A informacao de que os dados estao velhos vai nos detalhes, para quem monitoriza ver.
 */
@Component("sync")
class SyncHealthIndicator implements HealthIndicator {

    private final IntegrationSyncLogRepository syncLogRepository;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    // O mesmo sync.max-age que manda no agendador: "stale" e passar do dobro dele
    // (Documento de Design §5). Estava escrito 6h aqui e no SystemStatusController, e
    // mudar a cadencia sem mexer nos dois deixava o painel a dizer que dados velhos
    // estavam frescos.
    private final Duration intervaloEsperado;

    SyncHealthIndicator(IntegrationSyncLogRepository syncLogRepository,
                        CircuitBreakerRegistry circuitBreakerRegistry,
                        @Value("${sync.max-age}") Duration intervaloEsperado) {
        this.syncLogRepository = syncLogRepository;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.intervaloEsperado = intervaloEsperado;
    }

    @Override
    public Health health() {
        Health.Builder health = Health.up()
                .withDetail("githubCircuitBreaker", circuitBreakerRegistry.circuitBreaker("github").getState().name());

        return syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "SUCCESS")
                .map(IntegrationSyncLog::getFinishedAt)
                .map(syncedAt -> {
                    boolean stale = Duration.between(syncedAt, Instant.now())
                            .compareTo(intervaloEsperado.multipliedBy(2)) > 0;
                    return health
                            .withDetail("lastSuccessfulSync", syncedAt.toString())
                            .withDetail("state", stale ? "stale" : "live")
                            .build();
                })
                .orElseGet(() -> health
                        .withDetail("lastSuccessfulSync", "never")
                        .withDetail("state", "never")
                        .build());
    }
}
