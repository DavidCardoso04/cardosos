package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Os dois defeitos que estas chamadas tinham, ambos silenciosos e ambos destrutivos.
 */
class GithubClientPaginationTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    private GithubClient client() {
        return new GithubClient(RestClient.builder(), "test-token", wireMock.baseUrl());
    }

    private static String pagina(int primeiroId, int quantos) {
        return IntStream.range(0, quantos)
                .mapToObj(i -> """
                        {"id": %d, "name": "repo%d", "full_name": "david/repo%d",
                         "html_url": "https://github.com/david/repo%d",
                         "stargazers_count": 0, "forks_count": 0,
                         "fork": false, "archived": false}
                        """.formatted(primeiroId + i, primeiroId + i, primeiroId + i, primeiroId + i))
                .collect(Collectors.joining(",", "[", "]"));
    }

    /**
     * Ate 2026-09-01 pedia-se uma pagina so. Acima de 100 repositorios os restantes nao
     * vinham, e a reconciliacao apagava-os do site por "terem deixado de existir".
     */
    @Test
    void vaiBuscarTodasAsPaginas() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos")).withQueryParam("page", equalTo("1"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody(pagina(1, 100))));
        wireMock.stubFor(get(urlPathEqualTo("/user/repos")).withQueryParam("page", equalTo("2"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody(pagina(101, 7))));

        assertThat(client().listOwnedRepositories()).hasSize(107);
    }

    /**
     * Sem repositorios nenhuns e resposta valida, nao erro. A primeira versao desta
     * paginacao fazia break na pagina vazia e caia no throw do fim do ciclo: uma conta
     * vazia rebentava. Apanhou-o o GithubClientResilienceTest.
     */
    @Test
    void contaSemRepositoriosDevolveListaVazia() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos")).withQueryParam("page", equalTo("1"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("[]")));

        assertThat(client().listOwnedRepositories()).isEmpty();
    }

    /** Uma pagina incompleta e a ultima: nao vale a pena pedir a seguinte. */
    @Test
    void paraNaPrimeiraPaginaIncompleta() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos")).withQueryParam("page", equalTo("1"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody(pagina(1, 3))));

        assertThat(client().listOwnedRepositories()).hasSize(3);
        wireMock.verify(1, com.github.tomakehurst.wiremock.client.WireMock
                .getRequestedFor(urlPathEqualTo("/user/repos")));
    }

    /**
     * Um README ausente e 404 e vale null. Uma falha passageira nao vale null nenhum: o
     * applySyncSnapshot escreve esse null por cima do README guardado, e o texto do
     * projeto desaparecia do site com a sincronizacao a dizer SUCCESS.
     */
    @Test
    void readmeAusenteDaNull() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/david/repo/readme"))
                .willReturn(aResponse().withStatus(404)));

        assertThat(client().fetchReadmeMarkdown("david/repo")).isNull();
    }

    @Test
    void falhaDoServidorNaoApagaOReadme() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/david/repo/readme"))
                .willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> client().fetchReadmeMarkdown("david/repo"))
                .isNotNull();
    }
}
