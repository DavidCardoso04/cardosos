package com.cardosos.integrations.web;

import com.cardosos.integrations.internal.TtlCache;
import com.cardosos.integrations.spotify.NowPlayingDto;
import com.cardosos.integrations.spotify.SpotifyClient;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

/**
 * A fonte que se lê na hora, em vez de vir de uma sincronização agendada.
 *
 * Cache em memória: "vivo" não quer dizer "uma chamada à API externa por cada
 * visitante". Sessenta segundos chegam — uma música dura minutos.
 *
 * `404` quando não há nada a mostrar — o cliente do front-end distingue "não há" de
 * "não consegui ler" desde a Semana 6, e é essa diferença que faz o cartão dizer
 * "por ligar" em vez de "indisponível".
 */
@RestController
public class NowController {

    private final SpotifyClient spotify;
    private final TtlCache<NowPlayingDto> cacheSpotify;

    NowController(SpotifyClient spotify,
                  @Value("${now.spotify-cache-seconds:60}") long spotifyCacheSeconds) {
        this.spotify = spotify;
        this.cacheSpotify = new TtlCache<>(Duration.ofSeconds(spotifyCacheSeconds));
    }

    @GetMapping("/api/v1/now/spotify")
    public ApiEnvelope<NowPlayingDto> nowPlaying() {
        NowPlayingDto atual = cacheSpotify.get(() -> spotify.currentlyPlaying().orElse(null));
        if (atual == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nada a tocar agora");
        }
        return ApiEnvelope.of(atual, "SPOTIFY", cacheSpotify.lidoEm());
    }
}
