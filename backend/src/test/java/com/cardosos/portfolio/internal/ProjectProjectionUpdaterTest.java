package com.cardosos.portfolio.internal;

import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@ApplicationModuleTest
class ProjectProjectionUpdaterTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ProjectRepository projectRepository;

    @Test
    void createsProjectFromEvent(Scenario scenario) {
        scenario.publish(new RepoSyncedEvent(
                        999L, "novo-projeto", "Novo Projeto", "descrição do GitHub", null,
                        "https://github.com/x/novo-projeto", "Rust", 5, 1,
                        Instant.parse("2026-08-05T10:00:00Z"), Instant.now(), Map.of("Rust", 4000L),
                        null, List.of()))
                .andWaitForStateChange(() -> projectRepository.findByGithubId(999L))
                .andVerify(project -> assertThat(project).isPresent());
    }

    @Test
    void preservesEditorialFieldsOnUpdate(Scenario scenario) {
        Project project = new Project(998L, "outro-projeto");
        project.markFeatured(true);
        projectRepository.save(project);

        scenario.publish(new RepoSyncedEvent(
                        998L, "outro-projeto", "Outro Projeto", "descrição atualizada", null,
                        "https://github.com/x/outro-projeto", "Rust", 8, 2,
                        Instant.parse("2026-08-06T10:00:00Z"), Instant.now(), Map.of("Rust", 5000L),
                        null, List.of()))
                .andWaitForStateChange(() -> projectRepository.findByGithubId(998L).filter(p -> p.getStars() == 8))
                .andVerify(updated -> {
                    assertThat(updated).isPresent();
                    assertThat(updated.get().isFeatured()).isTrue();
                });
    }
}
