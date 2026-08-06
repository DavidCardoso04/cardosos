package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class GithubClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @Test
    void listsOwnedRepositoriesExcludingResponseFieldsItDoesNotNeed() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        [
                          {
                            "id": 1,
                            "name": "cardosos",
                            "full_name": "davidcardoso/cardosos",
                            "description": "Portfolio auto-alimentado",
                            "html_url": "https://github.com/davidcardoso/cardosos",
                            "homepage": "https://cardosos.dev",
                            "language": "Java",
                            "stargazers_count": 12,
                            "forks_count": 3,
                            "pushed_at": "2026-08-01T21:14:03Z",
                            "fork": false,
                            "archived": false
                          }
                        ]
                        """)));

        GithubClient client = new GithubClient(RestClient.builder(), "test-token", wireMock.baseUrl());
        List<GithubRepoDto> repos = client.listOwnedRepositories();

        assertThat(repos).hasSize(1);
        assertThat(repos.get(0).name()).isEqualTo("cardosos");
        assertThat(repos.get(0).fullName()).isEqualTo("davidcardoso/cardosos");
    }

    @Test
    void listsLanguagesForARepository() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/davidcardoso/cardosos/languages"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"Java\": 6000, \"TypeScript\": 3000}")));

        GithubClient client = new GithubClient(RestClient.builder(), "test-token", wireMock.baseUrl());
        Map<String, Long> languages = client.listLanguages("davidcardoso/cardosos");

        assertThat(languages).containsEntry("Java", 6000L).containsEntry("TypeScript", 3000L);
    }
}
