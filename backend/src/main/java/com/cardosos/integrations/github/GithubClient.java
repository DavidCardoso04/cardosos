package com.cardosos.integrations.github;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class GithubClient {

    private final RestClient restClient;

    public GithubClient(RestClient.Builder builder,
                         @Value("${github.token}") String token,
                         @Value("${github.api-base-url}") String baseUrl) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .build();
    }

    /**
     * Retry por fora do CircuitBreaker: tres tentativas do mesmo pedido contam como
     * UMA falha para o disjuntor, e nao como tres. E o Resilience4j que garante essa
     * ordem — nao depende da ordem em que as anotacoes sao escritas.
     */
    @CircuitBreaker(name = "github")
    @Retry(name = "github")
    public List<GithubRepoDto> listOwnedRepositories() {
        GithubRepoDto[] repos = restClient.get()
                .uri("/user/repos?sort=pushed&per_page=100&type=owner")
                .retrieve()
                .body(GithubRepoDto[].class);
        return repos == null ? List.of() : List.of(repos);
    }

    @CircuitBreaker(name = "github")
    @Retry(name = "github")
    public Map<String, Long> listLanguages(String fullName) {
        // fullName vem do próprio GitHub ("owner/repo") — não é input de utilizador. Um único
        // placeholder {fullName} seria escapado pelo RestClient (a barra vira %2F), por isso o
        // path é construído diretamente em vez de usar template.
        Map<String, Long> languages = restClient.get()
                .uri("/repos/" + fullName + "/languages")
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Long>>() { });
        return languages == null ? Map.of() : languages;
    }

    /**
     * Sem @CircuitBreaker de proposito: este metodo engole a excecao e devolve null,
     * porque um repo sem README e estado valido. Como nunca deixa passar uma falha,
     * o disjuntor aqui seria decorativo — nunca chegaria a contar nada.
     */
    public String fetchReadmeMarkdown(String fullName) {
        try {
            return restClient.get()
                    .uri("/repos/" + fullName + "/readme")
                    .header(HttpHeaders.ACCEPT, "application/vnd.github.raw+json")
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            return null; // repo sem README — estado válido, não é falha de sync
        }
    }
}
