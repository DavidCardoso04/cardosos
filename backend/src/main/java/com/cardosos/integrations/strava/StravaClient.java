package com.cardosos.integrations.strava;

import com.cardosos.integrations.oauth.OAuthProvider;
import com.cardosos.integrations.oauth.OAuthTokenClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Última atividade registada no Strava.
 *
 * Sem SyncJob de propósito: muda poucas vezes por semana, o limite da API é largo
 * (200 pedidos/15 min) e o histórico de atividades não é conteúdo deste site. Uma
 * chamada com cache curta é mais simples do que mais um job, mais um snapshot e mais
 * uma linha no `sync_log`.
 */
@Component
public class StravaClient {

    private static final Logger log = LoggerFactory.getLogger(StravaClient.class);

    private final RestClient restClient;
    private final OAuthTokenClient tokens;

    StravaClient(RestClient.Builder builder, OAuthTokenClient tokens,
                 @Value("${strava.api-base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.tokens = tokens;
    }

    public Optional<LastActivityDto> lastActivity() {
        Optional<String> token = tokens.validAccessToken(OAuthProvider.STRAVA);
        if (token.isEmpty()) {
            return Optional.empty();
        }

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> atividades = restClient.get()
                    .uri("/athlete/activities?per_page=1")
                    .header("Authorization", "Bearer " + token.get())
                    .retrieve()
                    .body(List.class);

            if (atividades == null || atividades.isEmpty()) {
                return Optional.empty();
            }
            Map<String, Object> a = atividades.getFirst();
            return Optional.of(new LastActivityDto(
                    String.valueOf(a.get("name")),
                    String.valueOf(a.get("type")),
                    a.get("distance") == null ? 0 : Double.parseDouble(String.valueOf(a.get("distance"))),
                    a.get("moving_time") == null ? 0 : (int) Double.parseDouble(String.valueOf(a.get("moving_time"))),
                    a.get("start_date") == null ? null : Instant.parse(String.valueOf(a.get("start_date")))));
        } catch (Exception e) {
            log.warn("Falha a ler o Strava: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
