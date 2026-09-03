package com.cardosos.integrations.internal;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThatCode;

class FrontendRevalidatorTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    private FrontendRevalidator revalidator(String url, String secret) {
        return new FrontendRevalidator(RestClient.builder(), HttpClientSettings.defaults(), url, secret);
    }

    @Test
    void sendsTheSecretHeader() {
        wireMock.stubFor(post(urlEqualTo("/api/revalidate")).willReturn(aResponse().withStatus(200)));

        revalidator(wireMock.baseUrl() + "/api/revalidate", "segredo").onSyncSucceeded();

        wireMock.verify(postRequestedFor(urlEqualTo("/api/revalidate"))
                .withHeader("x-revalidate-secret", equalTo("segredo")));
    }

    @Test
    void doesNotThrowWhenTheFrontendIsDown() {
        wireMock.stubFor(post(urlEqualTo("/api/revalidate")).willReturn(aResponse().withStatus(500)));

        assertThatCode(() -> revalidator(wireMock.baseUrl() + "/api/revalidate", "segredo").onSyncSucceeded())
                .as("o front-end em baixo nao pode falhar uma sincronizacao ja guardada")
                .doesNotThrowAnyException();
    }

    @Test
    void doesNothingWhenNotConfigured() {
        wireMock.resetRequests();

        revalidator("", "").onSyncSucceeded();

        wireMock.verify(0, postRequestedFor(urlEqualTo("/api/revalidate")));
    }
}
