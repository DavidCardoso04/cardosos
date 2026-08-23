package com.cardosos.integrations.web;

import com.cardosos.integrations.internal.OAuthTokenStore;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class NowControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spotify.api-base-url", () -> wireMock.baseUrl() + "/spotify");
        registry.add("strava.api-base-url", () -> wireMock.baseUrl() + "/strava");
        registry.add("spotify.client-id", () -> "id");
        registry.add("spotify.client-secret", () -> "segredo");
        registry.add("strava.client-id", () -> "id");
        registry.add("strava.client-secret", () -> "segredo");
        // Cache desligada: o controlador e um singleton e o valor de um teste vazava
        // para o seguinte. O comportamento da cache e testado no TtlCacheTest.
        registry.add("now.spotify-cache-seconds", () -> "0");
        registry.add("now.strava-cache-seconds", () -> "0");
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    OAuthTokenStore store;

    @BeforeEach
    void autorizado() {
        wireMock.resetAll();
        // Tokens validos por uma hora: o caminho da renovacao e testado no
        // OAuthTokenClientTest, aqui interessa o que o endpoint devolve.
        store.save("SPOTIFY", "acesso", "renovar", Instant.now().plusSeconds(3600), "scope");
        store.save("STRAVA", "acesso", "renovar", Instant.now().plusSeconds(3600), "scope");
    }

    @Test
    void returnsWhatIsPlaying() throws Exception {
        wireMock.stubFor(get(urlPathEqualTo("/spotify/me/player/currently-playing"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "progress_ms": 61000, "is_playing": true,
                          "item": { "name": "Glue", "duration_ms": 348000,
                                    "artists": [ { "name": "Bicep" } ],
                                    "album": { "name": "Bicep" },
                                    "external_urls": { "spotify": "https://open.spotify.com/track/x" } } }
                        """)));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/now/spotify"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Glue"))
                .andExpect(jsonPath("$.data.artist").value("Bicep"))
                .andExpect(jsonPath("$.meta.source").value("SPOTIFY"));
    }

    @Test
    void answers404WhenNothingIsPlaying() throws Exception {
        // 204 sem corpo e a resposta normal do Spotify quando nao ha nada a tocar — nao
        // e erro, e o cartao mostra a linha sem valor em vez de um aviso de falha.
        wireMock.stubFor(get(urlPathEqualTo("/spotify/me/player/currently-playing"))
                .willReturn(aResponse().withStatus(204)));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/now/spotify")).andExpect(status().isNotFound());
    }

    @Test
    void returnsTheLastActivity() throws Exception {
        wireMock.stubFor(get(urlPathEqualTo("/strava/athlete/activities"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        [ { "name": "Corrida ao fim da tarde", "type": "Run", "distance": 8400.0,
                            "moving_time": 2467, "start_date": "2026-08-21T18:12:00Z" } ]
                        """)));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/now/strava"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("Run"))
                .andExpect(jsonPath("$.data.distanceMeters").value(8400.0))
                .andExpect(jsonPath("$.data.movingTimeSeconds").value(2467));
    }

    @Test
    void answers404WithoutActivities() throws Exception {
        wireMock.stubFor(get(urlPathEqualTo("/strava/athlete/activities"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("[]")));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/now/strava")).andExpect(status().isNotFound());
    }

    @Test
    void withoutAuthorizationTheEndpointsAnswer404() throws Exception {
        // Conta por ligar: 404 e nao 500, porque o front-end traduz 404 para "por ligar"
        // e 5xx/rede em baixo para "indisponivel".
        store.apagar("SPOTIFY");
        store.apagar("STRAVA");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/now/spotify")).andExpect(status().isNotFound());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/now/strava")).andExpect(status().isNotFound());
    }
}
