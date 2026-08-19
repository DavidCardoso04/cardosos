package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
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

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TESTE NAO NEGOCIAVEL 2 (Documento Tecnico §1364): o circuit breaker abre apos
 * falhas consecutivas e DEIXA DE CHAMAR a API externa.
 *
 * Precisa do contexto do Spring: as anotacoes do Resilience4j sao AOP e nao fazem
 * nada num objeto construido a mao.
 */
@Testcontainers
@SpringBootTest
class GithubClientResilienceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("github.api-base-url", wireMock::baseUrl);
        registry.add("github.token", () -> "token-de-teste");
        registry.add("github.username", () -> "davidcardoso");
        // Retry desligado neste teste: com 3 tentativas por chamada, o tempo de espera
        // exponencial arrastava o teste sem acrescentar nada ao que se quer provar.
        registry.add("resilience4j.retry.instances.github.max-attempts", () -> "1");
    }

    @Autowired
    GithubClient client;

    @Autowired
    CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void fecharDisjuntor() {
        // Os testes partilham o contexto do Spring, portanto o disjuntor guarda estado
        // entre eles. Sem isto, a ordem de execucao decidiria o resultado.
        circuitBreakerRegistry.circuitBreaker("github").reset();
        wireMock.resetAll();
    }

    @Test
    void opensAfterRepeatedFailuresAndStopsCallingTheApi() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos")).willReturn(aResponse().withStatus(500)));

        // esgota a janela minima de 5 chamadas
        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> client.listOwnedRepositories()).isInstanceOf(Exception.class);
        }

        int chamadasQueChegaramAApi = wireMock.getAllServeEvents().size();

        assertThatThrownBy(() -> client.listOwnedRepositories())
                .isInstanceOf(CallNotPermittedException.class);

        // O ponto todo do teste: com o disjuntor aberto, a chamada NAO sai para a rede.
        // Sem esta asercao, o teste passaria mesmo com o disjuntor desligado — bastava
        // a excecao do 500.
        assertThat(wireMock.getAllServeEvents())
                .as("com o disjuntor aberto, nao pode haver mais nenhuma chamada")
                .hasSize(chamadasQueChegaramAApi);
    }

    @Test
    void staysClosedWhileTheApiIsHealthy() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("[]")));

        for (int i = 0; i < 6; i++) {
            assertThat(client.listOwnedRepositories()).isEmpty();
        }

        assertThat(circuitBreakerRegistry.circuitBreaker("github").getState())
                .isEqualTo(io.github.resilience4j.circuitbreaker.CircuitBreaker.State.CLOSED);
    }
}
