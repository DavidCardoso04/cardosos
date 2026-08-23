package com.cardosos.integrations.web;

import com.cardosos.integrations.oauth.OAuthProvider;
import com.cardosos.integrations.oauth.OAuthTokenClient;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

/**
 * A autorizacao inicial destes dois servicos e manual e feita uma unica vez (§720). Estes
 * dois endpoints sao o que a torna praticavel sem scripts avulsos: um devolve o URL a
 * abrir no browser, o outro recebe o `code` do redirect.
 *
 * Vivem sob /api/v1/admin/**, que o SecurityConfig ja exige ROLE_ADMIN — um endpoint que
 * troca codigos OAuth aberto ao mundo seria um convite. Ha um teste que o prova.
 */
@RestController
@RequestMapping("/api/v1/admin/oauth")
class OAuthAdminController {

    private static final Map<OAuthProvider, String> SCOPES = Map.of(
            OAuthProvider.SPOTIFY, "user-read-currently-playing user-top-read",
            OAuthProvider.STRAVA, "activity:read,read");

    private final OAuthTokenClient tokenClient;
    private final String spotifyAuthorizeUrl;
    private final String stravaAuthorizeUrl;

    OAuthAdminController(OAuthTokenClient tokenClient,
                         @Value("${spotify.authorize-url}") String spotifyAuthorizeUrl,
                         @Value("${strava.authorize-url}") String stravaAuthorizeUrl) {
        this.tokenClient = tokenClient;
        this.spotifyAuthorizeUrl = spotifyAuthorizeUrl;
        this.stravaAuthorizeUrl = stravaAuthorizeUrl;
    }

    record ExchangeRequest(@NotBlank String code) {
    }

    @GetMapping("/{provider}/authorize-url")
    Map<String, String> authorizeUrl(@PathVariable String provider) {
        OAuthProvider p = parse(provider);
        String base = p == OAuthProvider.SPOTIFY ? spotifyAuthorizeUrl : stravaAuthorizeUrl;
        return Map.of("url", tokenClient.authorizeUrl(p, base, SCOPES.get(p), UUID.randomUUID().toString()));
    }

    @PostMapping("/{provider}/exchange")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void exchange(@PathVariable String provider, @RequestBody ExchangeRequest request) {
        tokenClient.exchangeCode(parse(provider), request.code());
    }

    private static OAuthProvider parse(String provider) {
        try {
            return OAuthProvider.from(provider);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider desconhecido: " + provider);
        }
    }
}
