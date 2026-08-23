package com.cardosos.integrations.spotify;

import com.cardosos.integrations.oauth.OAuthProvider;
import com.cardosos.integrations.oauth.OAuthTokenClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * O que está a tocar agora. §9.2 chama-lhe "o único dado verdadeiramente vivo", e por
 * isso não tem SyncJob: guardar de 6 em 6 horas o que estava a tocar seria guardar uma
 * informação que já não é verdade quando alguém a lê.
 *
 * Três respostas normais, e nenhuma é erro: 200 com música, 204 sem nada a tocar, e
 * ausência de autorização (a conta ainda não foi ligada).
 */
@Component
public class SpotifyClient {

    private static final Logger log = LoggerFactory.getLogger(SpotifyClient.class);

    private final RestClient restClient;
    private final OAuthTokenClient tokens;

    SpotifyClient(RestClient.Builder builder, OAuthTokenClient tokens,
                  @Value("${spotify.api-base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.tokens = tokens;
    }

    /** @return o que está a tocar, ou vazio se não houver nada a tocar / conta por ligar. */
    public Optional<NowPlayingDto> currentlyPlaying() {
        Optional<String> token = tokens.validAccessToken(OAuthProvider.SPOTIFY);
        if (token.isEmpty()) {
            return Optional.empty();
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resposta = restClient.get()
                    .uri("/me/player/currently-playing")
                    .header("Authorization", "Bearer " + token.get())
                    .retrieve()
                    .body(Map.class);

            // 204: o Spotify responde sem corpo quando não está a tocar nada.
            if (resposta == null || resposta.get("item") == null) {
                return Optional.empty();
            }
            return Optional.of(converter(resposta));
        } catch (Exception e) {
            log.warn("Falha a ler o Spotify: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @SuppressWarnings("unchecked")
    private static NowPlayingDto converter(Map<String, Object> resposta) {
        Map<String, Object> item = (Map<String, Object>) resposta.get("item");
        List<Map<String, Object>> artistas = (List<Map<String, Object>>) item.get("artists");
        Map<String, Object> album = (Map<String, Object>) item.get("album");
        Map<String, Object> externos = (Map<String, Object>) item.get("external_urls");

        return new NowPlayingDto(
                String.valueOf(item.get("name")),
                artistas == null || artistas.isEmpty() ? null : String.valueOf(artistas.getFirst().get("name")),
                album == null ? null : String.valueOf(album.get("name")),
                externos == null ? null : String.valueOf(externos.get("spotify")),
                numero(resposta.get("progress_ms")),
                numero(item.get("duration_ms")));
    }

    private static int numero(Object valor) {
        return valor == null ? 0 : (int) Double.parseDouble(String.valueOf(valor));
    }
}
