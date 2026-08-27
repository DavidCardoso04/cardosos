package com.cardosos.integrations.live;

import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.sync.SyncOrchestrator;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.sync.TriggerType;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Testcontainers
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GITHUB_TOKEN", matches = ".+")
class GithubLiveSyncSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    IntegrationSyncLogRepository syncLogRepository;

    @Test
    void syncsAtLeastOneRealRepository() {
        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        assertThat(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "SUCCESS"))
                .isPresent();

        // A projecao dos projetos vem de eventos assincronos: afirmar aqui sem esperar
        // testava a velocidade da maquina, nao a sincronizacao.
        await().atMost(Duration.ofSeconds(20))
                .untilAsserted(() -> assertThat(projectRepository.findAll()).isNotEmpty());
    }
}
