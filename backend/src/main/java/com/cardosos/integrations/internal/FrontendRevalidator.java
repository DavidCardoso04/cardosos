package com.cardosos.integrations.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Fecha o ciclo "push -> site atualizado": sem isto, os dados novos ficavam na base de
 * dados ate a cache do Next expirar sozinha (5 min por pagina).
 *
 * Nunca lanca. Uma sincronizacao bem-sucedida nao pode ser dada como falhada porque o
 * front-end esta em baixo — sao dois sistemas, e o dado ja esta guardado.
 */
@Component
public class FrontendRevalidator {

    private static final Logger log = LoggerFactory.getLogger(FrontendRevalidator.class);

    private final RestClient restClient;
    private final String url;
    private final String secret;

    public FrontendRevalidator(RestClient.Builder builder,
                               HttpClientSettings settings,
                               @Value("${frontend.revalidate-url:}") String url,
                               @Value("${frontend.revalidate-secret:}") String secret) {
        // Factory explicito: o cliente HTTP do JDK falha o POST sem corpo contra o
        // servidor do Next com "header parser received no bytes". Mesma familia de
        // problema que ja tinha aparecido nos testes com o WireMock. Os timeouts globais
        // (spring.http.clients.*) entram pelos settings — uma fabrica propria nao os herda.
        this.restClient = builder.requestFactory(ClientHttpRequestFactoryBuilder.simple().build(settings)).build();
        this.url = url;
        this.secret = secret;
    }

    public void onSyncSucceeded() {
        if (url == null || url.isBlank() || secret == null || secret.isBlank()) {
            log.debug("Revalidacao do front-end nao configurada — ignorada");
            return;
        }
        try {
            restClient.post()
                    .uri(url)
                    .header("x-revalidate-secret", secret)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{}")
                    .retrieve()
                    .toBodilessEntity();
            log.info("Front-end revalidado");
        } catch (Exception e) {
            log.warn("Nao foi possivel revalidar o front-end: {}", e.getMessage());
        }
    }
}
