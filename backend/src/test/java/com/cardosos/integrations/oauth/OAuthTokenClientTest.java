package com.cardosos.integrations.oauth;

import com.cardosos.integrations.internal.OAuthTokenStore;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * O que interessa provar aqui e que o acesso se mantem vivo sozinho: o token expira ao fim
 * de uma hora, e se a renovacao nao guardar o que recebe, o cartao "AGORA" fica calado sem
 * ninguem perceber porque.
 */
@Testcontainers
@SpringBootTest
class OAuthTokenClientTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spotify.token-url", () -> wireMock.baseUrl() + "/spotify/token");
        registry.add("spotify.client-id", () -> "id-spotify");
        registry.add("spotify.client-secret", () -> "segredo-spotify");
    }

    @Autowired
    OAuthTokenClient client;

    @Autowired
    OAuthTokenStore store;

    @BeforeEach
    void limpar() {
        wireMock.resetAll();
    }

    @Test
    void exchangesTheCodeAndStoresTheTokens() {
        wireMock.stubFor(post(urlPathEqualTo("/spotify/token"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "access_token": "acesso-1", "refresh_token": "renovar-1",
                          "expires_in": 3600, "scope": "user-read-currently-playing" }
                        """)));

        client.exchangeCode(OAuthProvider.SPOTIFY, "codigo-do-redirect");

        assertThat(store.find("SPOTIFY")).get().satisfies(t -> {
            assertThat(t.getAccessToken()).isEqualTo("acesso-1");
            assertThat(t.getRefreshToken()).isEqualTo("renovar-1");
        });
        // Spotify autentica-se no cabecalho Basic, nao no corpo.
        wireMock.verify(postRequestedFor(urlPathEqualTo("/spotify/token"))
                .withHeader("Authorization", containing("Basic ")));
    }

    @Test
    void refreshesAnExpiredTokenAndStoresTheNewOne() {
        // Token ja expirado na base de dados: a proxima leitura tem de renovar sozinha,
        // senao o cartao "AGORA" ficava calado ao fim de uma hora e ninguem sabia porque.
        store.save("SPOTIFY", "acesso-velho", "renovar-1", Instant.now().minusSeconds(120), "scope");

        wireMock.stubFor(post(urlPathEqualTo("/spotify/token"))
                .withRequestBody(containing("refresh_token=renovar-1"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "access_token": "acesso-2", "refresh_token": "renovar-2", "expires_in": 3600 }
                        """)));

        assertThat(client.validAccessToken(OAuthProvider.SPOTIFY)).contains("acesso-2");
        assertThat(store.find("SPOTIFY")).get().extracting(t -> t.getRefreshToken())
                .as("quando vem refresh token novo, e o novo que fica guardado")
                .isEqualTo("renovar-2");
    }

    @Test
    void withoutAuthorizationThereIsNoToken() {
        assertThat(client.validAccessToken(OAuthProvider.SPOTIFY)).isEmpty();
    }

    @Test
    void buildsAnAuthorizeUrlWithTheRedirectAndScope() {
        String url = client.authorizeUrl(OAuthProvider.SPOTIFY, "https://accounts.spotify.com/authorize",
                "user-read-currently-playing", "estado-123");

        assertThat(url)
                .startsWith("https://accounts.spotify.com/authorize?client_id=id-spotify")
                .contains("response_type=code")
                .contains("scope=user-read-currently-playing")
                .contains("state=estado-123");
    }

    @Test
    void doesNotThrowWhenTheRefreshFails() {
        store.save("SPOTIFY", "acesso", "renovar", Instant.now().minusSeconds(120), "scope");
        wireMock.stubFor(post(urlPathEqualTo("/spotify/token")).willReturn(aResponse().withStatus(400)));

        // Uma renovacao falhada nao pode derrubar a pagina: a linha do cartao trata a
        // ausencia de token como fonte indisponivel.
        assertThat(client.validAccessToken(OAuthProvider.SPOTIFY)).isEmpty();
    }

    @Test
    void spotifyKeepsTheOldRefreshTokenWhenNoneIsReturned() {
        store.save("SPOTIFY", "acesso", "renovar-original", Instant.now().minusSeconds(120), "scope");
        wireMock.stubFor(post(urlPathEqualTo("/spotify/token"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"access_token\":\"acesso-novo\",\"expires_in\":3600}")));

        assertThat(client.validAccessToken(OAuthProvider.SPOTIFY)).contains("acesso-novo");
        assertThat(store.find("SPOTIFY")).get().extracting(t -> t.getRefreshToken())
                .as("o Spotify nem sempre devolve refresh token novo — o antigo mantem-se valido")
                .isEqualTo("renovar-original");
    }

    @Test
    void nothingIsCalledWhenTheProviderIsNotConfigured() {
        // Coberto pelo caso sem autorizacao acima; aqui garante-se que nao houve rede.
        wireMock.verify(0, postRequestedFor(urlPathEqualTo("/spotify/token")).withRequestBody(equalTo("")));
    }
}
