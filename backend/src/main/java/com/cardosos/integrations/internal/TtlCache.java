package com.cardosos.integrations.internal;

import java.time.Duration;
import java.time.Instant;
import java.util.function.Supplier;

/**
 * Cache de um valor so, com tempo de vida. Dez linhas em vez de uma biblioteca — a mesma
 * proporcao do cache do system prompt na Semana 5.
 *
 * Guarda tambem o resultado vazio: sem isso, uma conta por ligar levava uma chamada a
 * API externa por cada visita ao site.
 */
public final class TtlCache<T> {

    private final Duration ttl;
    private volatile T valor;
    private volatile Instant lidoEm;

    public TtlCache(Duration ttl) {
        this.ttl = ttl;
    }

    public T get(Supplier<T> carregar) {
        Instant agora = Instant.now();
        if (lidoEm == null || Duration.between(lidoEm, agora).compareTo(ttl) >= 0) {
            valor = carregar.get();
            lidoEm = agora;
        }
        return valor;
    }

    /** Instante da ultima leitura real da fonte; agora, se ainda nao houve nenhuma. */
    public Instant lidoEm() {
        Instant instante = lidoEm;
        return instante == null ? Instant.now() : instante;
    }
}
