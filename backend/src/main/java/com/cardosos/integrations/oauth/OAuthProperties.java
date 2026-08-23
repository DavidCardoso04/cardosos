package com.cardosos.integrations.oauth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Credenciais das duas aplicacoes. Sem elas configuradas, nada e chamado. */
@Component
public class OAuthProperties {

    private final String spotifyClientId;
    private final String spotifyClientSecret;
    private final String spotifyRedirectUri;

    OAuthProperties(
            @Value("${spotify.client-id:}") String spotifyClientId,
            @Value("${spotify.client-secret:}") String spotifyClientSecret,
            @Value("${spotify.redirect-uri:}") String spotifyRedirectUri) {
        this.spotifyClientId = spotifyClientId;
        this.spotifyClientSecret = spotifyClientSecret;
        this.spotifyRedirectUri = spotifyRedirectUri;
    }

    // O provider fica na assinatura de proposito: e o que mantem a forma pronta para o
    // proximo servico, sem obrigar a mexer em quem chama.
    public String clientId(OAuthProvider provider) {
        return spotifyClientId;
    }

    public String clientSecret(OAuthProvider provider) {
        return spotifyClientSecret;
    }

    public String redirectUri(OAuthProvider provider) {
        return spotifyRedirectUri;
    }

    public boolean isConfigured(OAuthProvider provider) {
        return !clientId(provider).isBlank() && !clientSecret(provider).isBlank();
    }
}
