package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationMetricRepository;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class WakatimeSyncJobIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("wakatime.base-url", wireMock::baseUrl);
        registry.add("wakatime.api-key", () -> "chave-de-teste");
    }

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    IntegrationSnapshotRepository snapshots;

    @Autowired
    IntegrationMetricRepository metrics;

    @Autowired
    IntegrationSyncLogRepository syncLogs;

    @BeforeEach
    void stub() {
        wireMock.resetAll();
        // O summaries devolve um objeto por dia; os dois somam 51720 segundos, que e o
        // valor que o resto do teste espera ver guardado.
        wireMock.stubFor(get(urlPathEqualTo("/users/current/summaries"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": [
                            { "grand_total": { "total_seconds": 32066.0 },
                              "languages": [
                                { "name": "TypeScript", "percent": 100.0, "total_seconds": 32066.0 } ] },
                            { "grand_total": { "total_seconds": 19654.0 },
                              "languages": [
                                { "name": "Java", "percent": 100.0, "total_seconds": 19654.0 } ] }
                        ] }
                        """)));
    }

    @Test
    void storesSnapshotAndDailyMetrics() {
        orchestrator.run(SyncSource.WAKATIME, TriggerType.MANUAL);

        assertThat(snapshots.findFirstBySourceAndKindAndCurrentTrue("WAKATIME", "CODING_LAST_7_DAYS"))
                .isPresent();
        assertThat(syncLogs.findFirstBySourceAndStatusOrderByStartedAtDesc("WAKATIME", "SUCCESS"))
                .isPresent();

        LocalDate hoje = LocalDate.now(ZoneOffset.UTC);
        assertThat(metrics.findBySourceAndMetricKeyAndCapturedFor("WAKATIME", "total_seconds_7d", hoje))
                .get()
                .extracting(m -> m.getMetricValue().compareTo(BigDecimal.valueOf(51720.0)))
                .isEqualTo(0);
        assertThat(metrics.findBySourceAndCapturedForOrderByMetricValueDesc("WAKATIME", hoje))
                .as("uma metrica global mais uma por linguagem")
                .hasSize(3);
    }

    @Test
    void syncingTwiceInTheSameDayUpdatesInsteadOfDuplicating() {
        orchestrator.run(SyncSource.WAKATIME, TriggerType.MANUAL);
        orchestrator.run(SyncSource.WAKATIME, TriggerType.MANUAL);

        LocalDate hoje = LocalDate.now(ZoneOffset.UTC);
        assertThat(metrics.findBySourceAndCapturedForOrderByMetricValueDesc("WAKATIME", hoje))
                .as("a segunda sincronizacao do dia atualiza as linhas, nao as duplica")
                .hasSize(3);
        assertThat(snapshots.findAll().stream()
                .filter(s -> s.getSource().equals("WAKATIME") && s.isCurrent()).toList())
                .as("so pode haver um snapshot corrente")
                .hasSize(1);
    }
}
