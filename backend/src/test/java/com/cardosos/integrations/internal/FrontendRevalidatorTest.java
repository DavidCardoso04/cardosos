package com.cardosos.integrations.internal;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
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

    // O cliente HTTP do JDK rebenta com o WireMock em POST (EOFException). Em producao
    // usa-se o builder auto-configurado do Spring; aqui e preciso o factory explicito.
    private RestClient.Builder builder() {
        return RestClient.builder().requestFactory(new SimpleClientHttpRequestFactory());
    }

    @Test
    void sendsTheSecretHeader() {
        wireMock.stubFor(post(urlEqualTo("/api/revalidate")).willReturn(aResponse().withStatus(200)));

        new FrontendRevalidator(builder(), wireMock.baseUrl() + "/api/revalidate", "segredo")
                .onSyncSucceeded();

        wireMock.verify(postRequestedFor(urlEqualTo("/api/revalidate"))
                .withHeader("x-revalidate-secret", equalTo("segredo")));
    }

    @Test
    void doesNotThrowWhenTheFrontendIsDown() {
        wireMock.stubFor(post(urlEqualTo("/api/revalidate")).willReturn(aResponse().withStatus(500)));

        assertThatCode(() -> new FrontendRevalidator(builder(), wireMock.baseUrl() + "/api/revalidate", "segredo")
                .onSyncSucceeded())
                .as("o front-end em baixo nao pode falhar uma sincronizacao ja guardada")
                .doesNotThrowAnyException();
    }

    @Test
    void doesNothingWhenNotConfigured() {
        wireMock.resetRequests();

        new FrontendRevalidator(builder(), "", "").onSyncSucceeded();

        wireMock.verify(0, postRequestedFor(urlEqualTo("/api/revalidate")));
    }
}
