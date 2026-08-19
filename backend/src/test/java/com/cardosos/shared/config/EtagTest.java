package com.cardosos.shared.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * O ETag so tem valor se o segundo pedido for mesmo respondido com 304 e corpo vazio.
 * Testado num servidor a serio (porta real) e nao com MockMvc: o mapeamento por
 * url-pattern do filtro e coisa do container de servlets, e com MockMvc o teste podia
 * passar sem o filtro estar sequer aplicado onde se pensa.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EtagTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @LocalServerPort
    int port;

    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> get(String path, String ifNoneMatch) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (ifNoneMatch != null) {
            request.header("If-None-Match", ifNoneMatch);
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void publicEndpointsAnswer304WhenNothingChanged() throws Exception {
        HttpResponse<String> primeiro = get("/api/v1/stack", null);

        assertThat(primeiro.statusCode()).isEqualTo(200);
        String etag = primeiro.headers().firstValue("ETag").orElseThrow();

        HttpResponse<String> segundo = get("/api/v1/stack", etag);

        assertThat(segundo.statusCode()).isEqualTo(304);
        assertThat(segundo.body()).isEmpty();
    }

    @Test
    void projectsAndExperienceCarryAnEtagToo() throws Exception {
        assertThat(get("/api/v1/projects", null).headers().firstValue("ETag")).isPresent();
        assertThat(get("/api/v1/experience", null).headers().firstValue("ETag")).isPresent();
    }

    @Test
    void endpointsOutsideThePatternsHaveNoEtag() throws Exception {
        // Se o filtro apanhasse tudo, esta asercao caia — e o /chat passaria a gastar CPU
        // a fazer hash de respostas que nunca se repetem.
        assertThat(get("/api/v1/system/status", null).headers().firstValue("ETag")).isEmpty();
    }
}
