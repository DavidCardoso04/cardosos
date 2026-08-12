package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.modulith.test.PublishedEvents;
import org.springframework.modulith.test.PublishedEventsExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@ExtendWith(PublishedEventsExtension.class)
class GithubSyncJobIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void githubProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api-base-url", wireMock::baseUrl);
        registry.add("github.graphql-url", () -> wireMock.baseUrl() + "/");
        registry.add("github.token", () -> "test-token");
        registry.add("github.username", () -> "davidcardoso");
    }

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    IntegrationSnapshotRepository snapshotRepository;

    @Autowired
    IntegrationSyncLogRepository syncLogRepository;

    @Test
    void syncsRepositoriesAndPublishesEventPerRepo(PublishedEvents events) {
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
        wireMock.stubFor(post(urlEqualTo("/"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": { "user": { "contributionsCollection": { "contributionCalendar":
                          { "totalContributions": 1, "weeks": [] } } } } }
                        """)));

        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        assertThat(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "REPOSITORIES"))
                .isPresent();
        assertThat(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "SUCCESS"))
                .isPresent();
        assertThat(events.ofType(RepoSyncedEvent.class)).hasSize(1)
                .first().extracting(RepoSyncedEvent::slug).isEqualTo("cardosos");
    }
}
