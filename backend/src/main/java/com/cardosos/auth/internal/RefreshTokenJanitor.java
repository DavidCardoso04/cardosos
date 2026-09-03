package com.cardosos.auth.internal;

import com.cardosos.auth.domain.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * A tabela auth_refresh_token so crescia: cada login e cada refresh acrescentam uma linha
 * e nada apagava as antigas. Os revogados ficam 30 dias para a detecao de reutilizacao no
 * AuthController ter com que comparar; depois disso, e um token expirado de qualquer forma.
 */
@Component
class RefreshTokenJanitor {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenJanitor.class);
    private static final Duration RETENCAO = Duration.ofDays(30);

    private final RefreshTokenRepository refreshTokens;

    RefreshTokenJanitor(RefreshTokenRepository refreshTokens) {
        this.refreshTokens = refreshTokens;
    }

    @Scheduled(fixedDelay = 24 * 60 * 60 * 1000L, initialDelay = 5 * 60 * 1000L)
    @Transactional
    void limpar() {
        int apagados = refreshTokens.deleteStale(Instant.now().minus(RETENCAO));
        if (apagados > 0) {
            log.info("Apagados {} refresh tokens antigos", apagados);
        }
    }
}
