package com.cardosos.integrations.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Tokens de um servico com OAuth manual (Spotify, Strava). Uma linha por provider.
 *
 * Guardados em claro: cifra-los exigiria uma chave que viveria no mesmo `.env` que ja
 * guarda os segredos das aplicacoes, portanto nao acrescenta seguranca real contra quem
 * tenha acesso a base de dados — acrescenta uma chave para gerir. Decisao consciente,
 * registada no PENDENTES.md.
 */
@Entity
@Table(name = "integration_oauth_token")
public class IntegrationOAuthToken {

    @Id
    @Column(length = 32)
    private String provider;

    @Column(name = "access_token", nullable = false, columnDefinition = "text")
    private String accessToken;

    @Column(name = "refresh_token", nullable = false, columnDefinition = "text")
    private String refreshToken;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(columnDefinition = "text")
    private String scope;

    @Column(name = "obtained_at", nullable = false)
    private Instant obtainedAt = Instant.now();

    protected IntegrationOAuthToken() {
        // JPA
    }

    public IntegrationOAuthToken(String provider, String accessToken, String refreshToken,
                                 Instant expiresAt, String scope) {
        this.provider = provider;
        update(accessToken, refreshToken, expiresAt, scope);
    }

    /** O Strava devolve um refresh token novo a cada renovacao — tem de ser gravado. */
    public final void update(String accessToken, String refreshToken, Instant expiresAt, String scope) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
        this.scope = scope;
        this.obtainedAt = Instant.now();
    }

    /** Margem de 60s: um token que expira "daqui a dois segundos" ja nao serve. */
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(Instant.now().plusSeconds(60));
    }

    public String getProvider() { return provider; }
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public Instant getExpiresAt() { return expiresAt; }
    public String getScope() { return scope; }
    public Instant getObtainedAt() { return obtainedAt; }
}
