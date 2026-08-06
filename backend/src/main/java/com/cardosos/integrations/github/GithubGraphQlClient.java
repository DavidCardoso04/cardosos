package com.cardosos.integrations.github;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Component
public class GithubGraphQlClient {

    private static final String QUERY = """
            query($login: String!, $from: DateTime!, $to: DateTime!) {
              user(login: $login) {
                contributionsCollection(from: $from, to: $to) {
                  contributionCalendar {
                    totalContributions
                    weeks { contributionDays { date contributionCount color weekday } }
                  }
                }
              }
            }
            """;

    private final RestClient restClient;
    private final String username;

    public GithubGraphQlClient(RestClient.Builder builder,
                                @Value("${github.token}") String token,
                                @Value("${github.username}") String username,
                                @Value("${github.graphql-url}") String graphQlUrl) {
        // Força HTTP/1.1: o HttpClient do JDK negoceia HTTP/2 por omissão, e o suporte do
        // WireMock a POST/PUT em HTTP/2 é instável (EOFException em pedidos com corpo maior).
        this.restClient = builder
                .baseUrl(graphQlUrl)
                .requestFactory(new JdkClientHttpRequestFactory(
                        HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()))
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        this.username = username;
    }

    public ContributionCalendarDto fetchContributionCalendar() {
        Instant to = Instant.now();
        Instant from = to.minus(365, ChronoUnit.DAYS);

        Map<String, Object> body = Map.of(
                "query", QUERY,
                "variables", Map.of("login", username, "from", from.toString(), "to", to.toString()));

        GithubGraphQlResponse response = restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(GithubGraphQlResponse.class);

        return response.data().user().contributionsCollection().contributionCalendar();
    }
}
