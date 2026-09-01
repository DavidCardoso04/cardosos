package com.cardosos.integrations.wakatime;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class WakatimeClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    private WakatimeClient client(String apiKey) {
        return new WakatimeClient(
                RestClient.builder().requestFactory(new SimpleClientHttpRequestFactory()),
                wireMock.baseUrl(), apiKey);
    }

    /**
     * O summaries devolve um objeto por dia. A soma e feita do nosso lado, e as
     * percentagens sao recalculadas: as que vem em cada dia sao a fatia desse dia, e
     * somar percentagens de dias diferentes nao significa nada.
     */
    @Test
    void addsUpTheDaysOfTheSevenDayWindow() {
        wireMock.stubFor(get(urlPathEqualTo("/users/current/summaries"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": [
                            { "grand_total": { "total_seconds": 3600 },
                              "languages": [
                                { "name": "Java", "percent": 100.0, "total_seconds": 3600 } ] },
                            { "grand_total": { "total_seconds": 1800 },
                              "languages": [
                                { "name": "Java", "percent": 50.0, "total_seconds": 900 },
                                { "name": "TypeScript", "percent": 50.0, "total_seconds": 900 } ] }
                        ] }
                        """)));

        WakatimeStatsDto stats = client("chave").lastSevenDays();

        assertThat(stats.data().totalSeconds()).isEqualTo(5400);
        assertThat(stats.data().humanReadableTotal()).isEqualTo("1 hrs 30 mins");
        // Ordenado por tempo: Java com 4500s a frente de TypeScript com 900s.
        assertThat(stats.data().languages()).extracting(WakatimeStatsDto.Language::name)
                .containsExactly("Java", "TypeScript");
        assertThat(stats.data().languages().get(0).totalSeconds()).isEqualTo(4500);
        assertThat(stats.data().languages().get(0).percent()).isEqualTo(4500 * 100.0 / 5400);
    }

    /** Semana sem tempo nenhum: total a zero e nenhuma linguagem inventada. */
    @Test
    void anEmptyWeekIsZeroAndNotAnError() {
        wireMock.stubFor(get(urlPathEqualTo("/users/current/summaries"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": [ { "grand_total": { "total_seconds": 0 }, "languages": [] } ] }
                        """)));

        WakatimeStatsDto stats = client("chave").lastSevenDays();

        assertThat(stats.data().totalSeconds()).isZero();
        assertThat(stats.data().languages()).isEmpty();
    }

    @Test
    void authenticatesWithBasicAndTheKeyInBase64() {
        wireMock.stubFor(get(urlPathEqualTo("/users/current/summaries"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"data\":[]}")));

        client("chave-secreta").lastSevenDays();

        String esperado = "Basic " + Base64.getEncoder()
                .encodeToString("chave-secreta".getBytes(StandardCharsets.UTF_8));
        wireMock.verify(getRequestedFor(urlPathEqualTo("/users/current/summaries"))
                .withHeader("Authorization", equalTo(esperado)));
    }

    @Test
    void withoutAKeyItDoesNotEvenCallTheApi() {
        wireMock.resetRequests();

        assertThat(client("").isConfigured()).isFalse();
        assertThat(client("").lastSevenDays()).isNull();

        // Sem chave, chamar dava 401 da WakaTime e uma sincronizacao falhada por dia,
        // para sempre. Fonte por ligar nao e fonte avariada.
        wireMock.verify(0, getRequestedFor(urlPathEqualTo("/users/current/summaries")));
    }
}
