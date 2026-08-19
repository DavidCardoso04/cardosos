package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TESTE NAO NEGOCIAVEL 1 (Documento Tecnico §1361): com o GitHub em baixo, o site
 * continua a servir os ultimos dados validos.
 *
 * Nada aqui e codigo novo: o desenho das Semanas 1 e 2 ja separava a leitura publica
 * (base de dados) da sincronizacao (rede). Este teste transforma esse desenho numa
 * garantia — se alguem, um dia, apagar os projetos antes de sincronizar, ou marcar o
 * snapshot anterior como nao-corrente antes de saber se a chamada resultou, o site
 * ficaria vazio quando o GitHub tivesse um mau dia. Isto falha primeiro.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class SyncResilienceTest {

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
        // O disjuntor da Tarefa 1 abre a 5 falhas. Aqui a falha e o objeto do teste,
        // nao o disjuntor: sem isto o teste passaria a medir a coisa errada.
        registry.add("resilience4j.circuitbreaker.instances.github.minimum-number-of-calls", () -> "100");
        // Retry a 1 tentativa: 3 tentativas com espera exponencial so arrastavam o teste.
        registry.add("resilience4j.retry.instances.github.max-attempts", () -> "1");
    }

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    IntegrationSnapshotRepository snapshotRepository;

    @Autowired
    IntegrationSyncLogRepository syncLogRepository;

    @Autowired
    CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    MockMvc mockMvc;

    @BeforeEach
    void reporEstado() {
        circuitBreakerRegistry.circuitBreaker("github").reset();
        wireMock.resetAll();
    }

    @Test
    void failedSyncKeepsPreviousDataAndSiteKeepsServing() throws Exception {
        stubGithubSaudavel();

        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        // O projetor de projetos e um @ApplicationModuleListener — corre assincronamente
        // depois do commit da sincronizacao.
        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> assertThat(projectRepository.findAll()).hasSize(1));

        List<Project> estadoAnterior = projectRepository.findAll();
        int estrelasAntes = estadoAnterior.getFirst().getStars();
        Instant capturaOriginal = snapshotRepository
                .findFirstBySourceAndKindAndCurrentTrue("GITHUB", "REPOSITORIES")
                .map(IntegrationSnapshot::getCapturedAt)
                .orElseThrow();

        // --- o GitHub vai abaixo ---
        wireMock.resetAll();
        wireMock.stubFor(get(urlPathEqualTo("/user/repos")).willReturn(aResponse().withStatus(500)));

        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        assertThat(projectRepository.findAll())
                .as("nenhum projeto apagado por a sincronizacao ter falhado")
                .hasSize(estadoAnterior.size());
        assertThat(projectRepository.findAll().getFirst().getStars())
                .as("nenhum projeto esvaziado")
                .isEqualTo(estrelasAntes);

        assertThat(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "FAILED"))
                .as("a falha tem de ficar registada no sync_log")
                .isPresent();

        assertThat(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "REPOSITORIES"))
                .get().extracting(IntegrationSnapshot::getCapturedAt)
                .as("o snapshot corrente continua a ser o da primeira sincronizacao")
                .isEqualTo(capturaOriginal);

        // E o que interessa mesmo ao visitante: o endpoint publico continua a servir.
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].slug").value("cardosos"))
                .andExpect(jsonPath("$.data[0].stars").value(estrelasAntes));
    }

    private void stubGithubSaudavel() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        [
                          { "id": 1, "name": "cardosos", "full_name": "davidcardoso/cardosos",
                            "description": "Portfolio", "html_url": "https://github.com/davidcardoso/cardosos",
                            "homepage": null, "language": "Java", "stargazers_count": 12, "forks_count": 3,
                            "pushed_at": "2026-08-01T21:14:03Z", "fork": false, "archived": false }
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
