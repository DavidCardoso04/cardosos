package com.cardosos.integrations.oauth;

import com.cardosos.integrations.domain.IntegrationOAuthToken;
import com.cardosos.integrations.internal.OAuthTokenStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

/**
 * Troca de codigos por tokens e renovacao, para os dois servicos com OAuth manual (§7.4).
 *
 * A autorizacao inicial e feita uma unica vez a mao; a partir dai e este cliente que
 * mantem o acesso vivo.
 */
@Component
public class OAuthTokenClient {

    private static final Logger log = LoggerFactory.getLogger(OAuthTokenClient.class);

    private final RestClient restClient;
    private final OAuthProperties properties;
    private final OAuthTokenStore store;
    private final String spotifyTokenUrl;
    private final String stravaTokenUrl;

    OAuthTokenClient(RestClient.Builder builder, OAuthProperties properties, OAuthTokenStore store,
                     @Value("${spotify.token-url}") String spotifyTokenUrl,
                     @Value("${strava.token-url}") String stravaTokenUrl) {
        // Factory explicito: o cliente HTTP do JDK ja falhou POSTs contra o WireMock e
        // contra o servidor do Next neste projeto.
        this.restClient = builder.requestFactory(new SimpleClientHttpRequestFactory()).build();
        this.properties = properties;
        this.store = store;
        this.spotifyTokenUrl = spotifyTokenUrl;
        this.stravaTokenUrl = stravaTokenUrl;
    }

    public String authorizeUrl(OAuthProvider provider, String authorizeBase, String scope, String state) {
        return authorizeBase
                + "?client_id=" + enc(properties.clientId(provider))
                + "&response_type=code"
                + "&redirect_uri=" + enc(properties.redirectUri(provider))
                + "&scope=" + enc(scope)
                + (provider == OAuthProvider.STRAVA ? "&approval_prompt=force" : "")
                + "&state=" + enc(state);
    }

    /** Troca o `code` do redirect por tokens e guarda-os. */
    public void exchangeCode(OAuthProvider provider, String code) {
        MultiValueMap<String, String> corpo = new LinkedMultiValueMap<>();
        corpo.add("grant_type", "authorization_code");
        corpo.add("code", code);
        corpo.add("redirect_uri", properties.redirectUri(provider));

        OAuthTokens tokens = pedirTokens(provider, corpo);
        guardar(provider, tokens);
        log.info("Tokens de {} guardados", provider);
    }

    /**
     * @return um access token valido, renovando se preciso; vazio se o servico nao estiver
     *         configurado ou ainda nao tiver sido autorizado.
     */
    public Optional<String> validAccessToken(OAuthProvider provider) {
        if (!properties.isConfigured(provider)) {
            return Optional.empty();
        }
        Optional<IntegrationOAuthToken> guardado = store.find(provider.name());
        if (guardado.isEmpty()) {
            return Optional.empty();
        }
        IntegrationOAuthToken token = guardado.get();
        if (!token.isExpired()) {
            return Optional.of(token.getAccessToken());
        }

        try {
            MultiValueMap<String, String> corpo = new LinkedMultiValueMap<>();
            corpo.add("grant_type", "refresh_token");
            corpo.add("refresh_token", token.getRefreshToken());

            OAuthTokens novos = pedirTokens(provider, corpo);
            guardar(provider, novos);
            return Optional.of(novos.accessToken());
        } catch (Exception e) {
            // Nao rebenta: a linha do cartao "AGORA" trata a ausencia como fonte
            // indisponivel, e o resto do site nao tem nada que ver com isto.
            log.warn("Falha ao renovar o token de {}: {}", provider, e.getMessage());
            return Optional.empty();
        }
    }

    private OAuthTokens pedirTokens(OAuthProvider provider, MultiValueMap<String, String> corpo) {
        String url = provider == OAuthProvider.SPOTIFY ? spotifyTokenUrl : stravaTokenUrl;

        RestClient.RequestBodySpec pedido = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED);

        if (provider == OAuthProvider.SPOTIFY) {
            // Spotify: credenciais no cabecalho Basic.
            String basic = Base64.getEncoder().encodeToString(
                    (properties.clientId(provider) + ":" + properties.clientSecret(provider))
                            .getBytes(StandardCharsets.UTF_8));
            pedido = pedido.header("Authorization", "Basic " + basic);
        } else {
            // Strava: credenciais no corpo.
            corpo.add("client_id", properties.clientId(provider));
            corpo.add("client_secret", properties.clientSecret(provider));
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> resposta = pedido.body(corpo).retrieve().body(Map.class);
        if (resposta == null || resposta.get("access_token") == null) {
            throw new IllegalStateException("Resposta de token sem access_token para " + provider);
        }

        String accessToken = String.valueOf(resposta.get("access_token"));
        String refreshToken = resposta.get("refresh_token") == null
                // O Spotify pode nao devolver refresh token novo na renovacao: mantem-se o
                // que ja estava. O Strava devolve sempre, e e sempre outro.
                ? store.find(provider.name()).map(IntegrationOAuthToken::getRefreshToken).orElse(null)
                : String.valueOf(resposta.get("refresh_token"));
        Instant expiresAt = calcularExpiracao(resposta);
        String scope = resposta.get("scope") == null ? null : String.valueOf(resposta.get("scope"));

        if (refreshToken == null) {
            throw new IllegalStateException("Sem refresh token para " + provider + " — reautorizar a mao");
        }
        return new OAuthTokens(accessToken, refreshToken, expiresAt, scope);
    }

    private static Instant calcularExpiracao(Map<String, Object> resposta) {
        // O Spotify devolve expires_in (segundos); o Strava devolve expires_at (epoch).
        if (resposta.get("expires_at") != null) {
            return Instant.ofEpochSecond(Long.parseLong(String.valueOf(resposta.get("expires_at"))));
        }
        if (resposta.get("expires_in") != null) {
            return Instant.now().plusSeconds(Long.parseLong(String.valueOf(resposta.get("expires_in"))));
        }
        return null;
    }

    private void guardar(OAuthProvider provider, OAuthTokens tokens) {
        store.save(provider.name(), tokens.accessToken(), tokens.refreshToken(),
                tokens.expiresAt(), tokens.scope());
    }

    private static String enc(String valor) {
        return java.net.URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
