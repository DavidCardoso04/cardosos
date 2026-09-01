package com.cardosos.integrations.github;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class GithubClient {

    /** Maximo que a API do GitHub aceita numa pagina. */
    private static final int POR_PAGINA = 100;

    /** Travao: 10 paginas sao 1000 repositorios. Acima disso ha coisa errada no pedido. */
    private static final int MAX_PAGINAS = 10;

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
     * Todas as paginas, nao so a primeira.
     *
     * Ate 2026-09-01 pedia-se per_page=100 sem paginar. Com mais de 100 repositorios os
     * restantes vinham em falta — e a reconciliacao, que apaga da base de dados o que nao
     * vier na listagem, apagava-os do site. Uma listagem incompleta e destrutiva, nao e so
     * incompleta.
     *
     * Retry por fora do CircuitBreaker: tres tentativas do mesmo pedido contam como UMA
     * falha para o disjuntor, e nao como tres. E o Resilience4j que garante essa ordem —
     * nao depende da ordem em que as anotacoes sao escritas.
     */
    @CircuitBreaker(name = "github")
    @Retry(name = "github")
    public List<GithubRepoDto> listOwnedRepositories() {
        List<GithubRepoDto> todos = new ArrayList<>();
        for (int pagina = 1; pagina <= MAX_PAGINAS; pagina++) {
            GithubRepoDto[] lote = restClient.get()
                    .uri("/user/repos?sort=pushed&type=owner&per_page=" + POR_PAGINA + "&page=" + pagina)
                    .retrieve()
                    .body(GithubRepoDto[].class);
            if (lote == null || lote.length == 0) {
                return List.copyOf(todos);
            }
            todos.addAll(List.of(lote));
            // Pagina incompleta e a ultima; poupa um pedido que viria vazio.
            if (lote.length < POR_PAGINA) {
                return List.copyOf(todos);
            }
        }
        // Chegou ao travao com a ultima pagina cheia: pode faltar gente. Rebenta em vez de
        // devolver uma lista truncada — quem a recebe apaga da base de dados o que nao vier
        // nela, e uma lista truncada apagaria projetos que existem.
        throw new IllegalStateException(
                "Mais de " + (MAX_PAGINAS * POR_PAGINA) + " repositorios: listagem truncada, sincronizacao abortada");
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
     * So o 404 e engolido: um repositorio sem README e estado valido e devolve null.
     *
     * Ate 2026-09-01 o catch apanhava tudo. Uma falha passageira do GitHub — 500, timeout,
     * limite de pedidos — devolvia null tambem, e o applySyncSnapshot escreve esse null
     * por cima do README guardado. Uma intermitencia de segundos apagava do site o texto
     * de um projeto, e a sincronizacao dizia SUCCESS. Agora o resto sobe e faz a
     * sincronizacao falhar, que e o que se ve no sync_log.
     */
    @CircuitBreaker(name = "github")
    @Retry(name = "github")
    public String fetchReadmeMarkdown(String fullName) {
        try {
            return restClient.get()
                    .uri("/repos/" + fullName + "/readme")
                    .header(HttpHeaders.ACCEPT, "application/vnd.github.raw+json")
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}
