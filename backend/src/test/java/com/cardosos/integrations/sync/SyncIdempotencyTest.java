package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectRepository;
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

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * TESTE NAO NEGOCIAVEL 4 (Documento Tecnico §1361): duas sincronizacoes consecutivas
 * com a mesma resposta deixam o estado identico.
 *
 * Cobre tres coisas de uma vez: nao duplica linhas, nao recria o `id` do projeto, e os
 * campos editoriais sobrevivem. A comparacao e feita por um record com os campos que
 * interessam — o `equals` da entidade JPA compara por identidade e passaria sempre,
 * mesmo com duplicacao.
 *
 * O `ProjectEditorialTest` ja cobre uma sincronizacao; este cobre duas seguidas, que e
 * onde a idempotencia se parte.
 */
@Testcontainers
@SpringBootTest
class SyncIdempotencyTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("github.api-base-url", wireMock::baseUrl);
        registry.add("github.graphql-url", () -> wireMock.baseUrl() + "/");
        registry.add("github.token", () -> "token-de-teste");
        registry.add("github.username", () -> "davidcardoso");
    }

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    IntegrationSnapshotRepository snapshotRepository;

    @BeforeEach
    void reporStubs() {
        wireMock.resetAll();
    }

    /** Os campos que tem de sobreviver a uma segunda sincronizacao, comparados por valor. */
    private record Estado(UUID id, String slug, int stars, boolean featured, Integer sortOrder) {
        static Estado de(Project p) {
            return new Estado(p.getId(), p.getSlug(), p.getStars(), p.isFeatured(), p.getSortOrder());
        }
    }

    @Test
    void twoConsecutiveSyncsLeaveTheSameState() {
        stubGithubSaudavel();

        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);
        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> assertThat(projectRepository.findAll()).hasSize(2));

        // Edicao manual no painel admin: e isto que uma sincronizacao nao pode desfazer.
        Project destacado = projectRepository.findAll().stream()
                .filter(p -> p.getSlug().equals("cardosos")).findFirst().orElseThrow();
        destacado.applyEditorial(new ProjectEditorial(true, null, 1, null,
                "Descricao escrita a mao", null, null, null));
        projectRepository.save(destacado);

        List<Estado> depoisDaPrimeira = estadoAtual();
        Instant sincronizadoNaPrimeira = projectRepository.findAll().getFirst().getSourceSyncedAt();

        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        // A projecao e assincrona. Sem esperar por ela, o teste comparava o estado com ele
        // proprio e passava sem a segunda sincronizacao ter chegado a tocar em nada.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(projectRepository.findAll())
                        .allSatisfy(p -> assertThat(p.getSourceSyncedAt()).isAfter(sincronizadoNaPrimeira)));

        assertThat(estadoAtual())
                .as("segunda sincronizacao identica nao pode mudar nada")
                .isEqualTo(depoisDaPrimeira);

        assertThat(snapshotRepository.findAll().stream()
                .filter(s -> s.getKind().equals("REPOSITORIES") && s.isCurrent()).toList())
                .as("so pode haver um snapshot corrente por tipo")
                .hasSize(1)
                .first().extracting(IntegrationSnapshot::getSource).isEqualTo("GITHUB");
    }

    private List<Estado> estadoAtual() {
        return projectRepository.findAll().stream()
                .sorted((a, b) -> a.getSlug().compareTo(b.getSlug()))
                .map(Estado::de)
                .toList();
    }

    private void stubGithubSaudavel() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        [
                          { "id": 1, "name": "cardosos", "full_name": "davidcardoso/cardosos",
                            "description": "Portfolio", "html_url": "https://github.com/davidcardoso/cardosos",
                            "homepage": null, "language": "Java", "stargazers_count": 12, "forks_count": 3,
                            "pushed_at": "2026-08-01T21:14:03Z", "fork": false, "archived": false },
                          { "id": 2, "name": "outro-projeto", "full_name": "davidcardoso/outro-projeto",
                            "description": "Outro", "html_url": "https://github.com/davidcardoso/outro-projeto",
                            "homepage": null, "language": "TypeScript", "stargazers_count": 4, "forks_count": 0,
                            "pushed_at": "2026-07-11T09:02:00Z", "fork": false, "archived": false }
                        ]
                        """)));
        wireMock.stubFor(get(urlPathMatching("/repos/.*/languages"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"Java\": 6000}")));
        wireMock.stubFor(get(urlPathMatching("/repos/.*/readme"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("# cardosos")));
        wireMock.stubFor(post(urlEqualTo("/"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": { "user": { "contributionsCollection": { "contributionCalendar":
                          { "totalContributions": 1, "weeks": [] } } } } }
                        """)));
    }
}
