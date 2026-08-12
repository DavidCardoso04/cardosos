package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProjectRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ProjectRepository projectRepository;

    @Test
    void savesAndFindsByGithubId() {
        Project project = new Project(123L, "cardosos");
        project.applySyncSnapshot("CardosOS", "Portfólio auto-alimentado", null,
                "https://github.com/davidcardoso/cardosos", "Java", 12, 3,
                Instant.parse("2026-08-01T21:14:03Z"), Instant.now(),
                Map.of("Java", 6000L, "TypeScript", 3000L), null, null);
        projectRepository.save(project);

        Optional<Project> found = projectRepository.findByGithubId(123L);

        assertThat(found).isPresent();
        assertThat(found.get().getSlug()).isEqualTo("cardosos");
        assertThat(found.get().getLanguageBytes()).containsEntry("Java", 6000L);
    }

    @Test
    void neverOverwritesEditorialFieldsViaApplySyncSnapshot() {
        Project project = new Project(456L, "algo");
        project.markFeatured(true);

        project.applySyncSnapshot("Algo", "nova descrição da API", null, "https://github.com/x/algo",
                "Go", 1, 0, Instant.now(), Instant.now(), Map.of(), null, null);

        assertThat(project.isFeatured()).isTrue();
    }
}
