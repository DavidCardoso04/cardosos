package com.cardosos.integrations.web;

import com.cardosos.integrations.internal.TtlCache;
import com.cardosos.integrations.spotify.NowPlayingDto;
import com.cardosos.integrations.spotify.SpotifyClient;
import com.cardosos.integrations.strava.LastActivityDto;
import com.cardosos.integrations.strava.StravaClient;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

/**
 * As duas fontes que se leem na hora, em vez de virem de uma sincronização agendada.
 *
 * Cache em memória por endpoint: "vivo" não quer dizer "uma chamada à API externa por
 * cada visitante". Sessenta segundos no Spotify (uma música dura minutos) e quinze
 * minutos no Strava (uma corrida por semana, com sorte).
 *
 * `404` quando não há nada a mostrar — o cliente do front-end distingue "não há" de
 * "não consegui ler" desde a Semana 6, e é essa diferença que faz o cartão dizer
 * "por ligar" em vez de "indisponível".
 */
@RestController
public class NowController {

    private final SpotifyClient spotify;
    private final StravaClient strava;

    private final TtlCache<NowPlayingDto> cacheSpotify;
    private final TtlCache<LastActivityDto> cacheStrava;

    NowController(SpotifyClient spotify, StravaClient strava,
                  @Value("${now.spotify-cache-seconds:60}") long spotifyCacheSeconds,
                  @Value("${now.strava-cache-seconds:900}") long stravaCacheSeconds) {
        this.spotify = spotify;
        this.strava = strava;
        this.cacheSpotify = new TtlCache<>(Duration.ofSeconds(spotifyCacheSeconds));
        this.cacheStrava = new TtlCache<>(Duration.ofSeconds(stravaCacheSeconds));
    }

    @GetMapping("/api/v1/now/spotify")
    public ApiEnvelope<NowPlayingDto> nowPlaying() {
        NowPlayingDto atual = cacheSpotify.get(() -> spotify.currentlyPlaying().orElse(null));
        if (atual == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nada a tocar agora");
        }
        return ApiEnvelope.of(atual, "SPOTIFY", cacheSpotify.lidoEm());
    }

    @GetMapping("/api/v1/now/strava")
    public ApiEnvelope<LastActivityDto> lastActivity() {
        LastActivityDto atual = cacheStrava.get(() -> strava.lastActivity().orElse(null));
        if (atual == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ainda sem atividades");
        }
        return ApiEnvelope.of(atual, "STRAVA", cacheStrava.lidoEm());
    }
}
