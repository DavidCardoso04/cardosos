package com.cardosos.integrations.oauth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Credenciais das duas aplicacoes. Sem elas configuradas, nada e chamado. */
@Component
public class OAuthProperties {

    private final String spotifyClientId;
    private final String spotifyClientSecret;
    private final String spotifyRedirectUri;
    private final String stravaClientId;
    private final String stravaClientSecret;
    private final String stravaRedirectUri;

    OAuthProperties(
            @Value("${spotify.client-id:}") String spotifyClientId,
            @Value("${spotify.client-secret:}") String spotifyClientSecret,
            @Value("${spotify.redirect-uri:}") String spotifyRedirectUri,
            @Value("${strava.client-id:}") String stravaClientId,
            @Value("${strava.client-secret:}") String stravaClientSecret,
            @Value("${strava.redirect-uri:}") String stravaRedirectUri) {
        this.spotifyClientId = spotifyClientId;
        this.spotifyClientSecret = spotifyClientSecret;
        this.spotifyRedirectUri = spotifyRedirectUri;
        this.stravaClientId = stravaClientId;
        this.stravaClientSecret = stravaClientSecret;
        this.stravaRedirectUri = stravaRedirectUri;
    }

    public String clientId(OAuthProvider provider) {
        return provider == OAuthProvider.SPOTIFY ? spotifyClientId : stravaClientId;
    }

    public String clientSecret(OAuthProvider provider) {
        return provider == OAuthProvider.SPOTIFY ? spotifyClientSecret : stravaClientSecret;
    }

    public String redirectUri(OAuthProvider provider) {
        return provider == OAuthProvider.SPOTIFY ? spotifyRedirectUri : stravaRedirectUri;
    }

    public boolean isConfigured(OAuthProvider provider) {
        return !clientId(provider).isBlank() && !clientSecret(provider).isBlank();
    }
}
