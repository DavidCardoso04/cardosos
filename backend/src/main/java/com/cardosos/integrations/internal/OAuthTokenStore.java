package com.cardosos.integrations.internal;

import com.cardosos.integrations.domain.IntegrationOAuthToken;
import com.cardosos.integrations.domain.IntegrationOAuthTokenRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/** Unico sitio que escreve tokens OAuth. Guardar duas vezes o mesmo provider atualiza a
 *  linha em vez de rebentar por chave duplicada — e o que acontece a cada renovacao. */
@Component
public class OAuthTokenStore {

    private final IntegrationOAuthTokenRepository repository;

    OAuthTokenStore(IntegrationOAuthTokenRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Optional<IntegrationOAuthToken> find(String provider) {
        return repository.findById(provider);
    }

    /** Usado para desligar uma integracao — e pelos testes, para simular conta por ligar. */
    @Transactional
    public void apagar(String provider) {
        repository.deleteById(provider);
    }

    @Transactional
    public void save(String provider, String accessToken, String refreshToken, Instant expiresAt, String scope) {
        IntegrationOAuthToken token = repository.findById(provider)
                .map(existente -> {
                    existente.update(accessToken, refreshToken, expiresAt, scope);
                    return existente;
                })
                .orElseGet(() -> new IntegrationOAuthToken(provider, accessToken, refreshToken, expiresAt, scope));
        repository.save(token);
    }
}
