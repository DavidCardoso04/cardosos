package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

        ContributionCalendarDto calendar = cliente().fetchContributionCalendar();

        assertThat(calendar.totalContributions()).isEqualTo(42);
        assertThat(calendar.weeks()).hasSize(1);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).contributionCount()).isEqualTo(3);
    }

    /** O GraphQL responde 200 com `errors`; antes disto dava NullPointerException. */
    @Test
    void failsLoudlyWhenGraphQlReportsErrors() {
        wireMock.stubFor(post(urlEqualTo("/"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": { "user": null },
                          "errors": [ { "type": "NOT_FOUND", "message": "Could not resolve to a User" } ] }
                        """)));

        assertThatThrownBy(() -> cliente().fetchContributionCalendar())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Could not resolve to a User");
    }

    private GithubGraphQlClient cliente() {
        return new GithubGraphQlClient(RestClient.builder(), HttpClientSettings.defaults(),
                "test-token", "davidcardoso", wireMock.baseUrl() + "/");
    }
}
