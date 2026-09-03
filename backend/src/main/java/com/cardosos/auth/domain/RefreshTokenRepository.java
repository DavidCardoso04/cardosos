package com.cardosos.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /**
     * Revoga so se ainda estiver ativo e diz quantas linhas mudou: 1 ou 0. E esta condicao
     * no UPDATE que resolve a corrida de dois refresh com o mesmo token ao mesmo tempo — os
     * dois liam "ativo", os dois revogavam, os dois recebiam um par novo. Agora o segundo
     * encontra a linha ja revogada e leva 0.
     */
    @Modifying
    @Query("update RefreshToken t set t.revokedAt = :now where t.id = :id and t.revokedAt is null")
    int revokeIfActive(UUID id, Instant now);

    /** Todos os tokens ativos de um utilizador — usado quando aparece um token reutilizado. */
    @Modifying
    @Query("update RefreshToken t set t.revokedAt = :now where t.userId = :userId and t.revokedAt is null")
    int revokeAllOf(UUID userId, Instant now);

    /** Expirados, ou revogados ha tempo suficiente para a detecao de reutilizacao ja nao interessar. */
    @Modifying
    @Query("delete from RefreshToken t where t.expiresAt < :corte or t.revokedAt < :corte")
    int deleteStale(Instant corte);
}
