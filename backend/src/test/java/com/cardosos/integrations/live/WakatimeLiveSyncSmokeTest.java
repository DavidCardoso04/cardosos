package com.cardosos.integrations.live;

import com.cardosos.integrations.domain.IntegrationMetricRepository;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.sync.SyncOrchestrator;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.sync.TriggerType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sincronizacao real contra a WakaTime. Salta sem WAKATIME_API_KEY no ambiente — mesmo
 * padrao do GithubLiveSyncSmokeTest, para o CI nao depender de rede externa.
 */
@Testcontainers
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "WAKATIME_API_KEY", matches = ".+")
class WakatimeLiveSyncSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    IntegrationSnapshotRepository snapshots;

    @Autowired
    IntegrationMetricRepository metrics;

    @Test
    void syncsRealCodingStats() {
        orchestrator.run(SyncSource.WAKATIME, TriggerType.MANUAL);

        assertThat(snapshots.findFirstBySourceAndKindAndCurrentTrue("WAKATIME", "CODING_LAST_7_DAYS"))
                .isPresent();
        assertThat(metrics.findBySourceAndMetricKeyAndCapturedFor(
                "WAKATIME", "total_seconds_7d", LocalDate.now(ZoneOffset.UTC)))
                .isPresent();
    }
}
