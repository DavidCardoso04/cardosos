package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class GithubGraphQlClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @Test
    void fetchesContributionCalendar() {
        wireMock.stubFor(post(urlEqualTo("/"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        {
                          "data": {
                            "user": {
                              "contributionsCollection": {
                                "contributionCalendar": {
                                  "totalContributions": 42,
                                  "weeks": [
                                    { "contributionDays": [
                                        { "date": "2026-08-01", "contributionCount": 3, "color": "#216e39", "weekday": 6 }
                                    ] }
                                  ]
                                }
                              }
                            }
                          }
                        }
                        """)));

        GithubGraphQlClient client = new GithubGraphQlClient(RestClient.builder(), "test-token", "davidcardoso",
                wireMock.baseUrl() + "/");
        ContributionCalendarDto calendar = client.fetchContributionCalendar();

        assertThat(calendar.totalContributions()).isEqualTo(42);
        assertThat(calendar.weeks()).hasSize(1);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).contributionCount()).isEqualTo(3);
    }
}
