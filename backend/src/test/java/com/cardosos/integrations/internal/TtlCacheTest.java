package com.cardosos.integrations.internal;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class TtlCacheTest {

    @Test
    void loadsOnceWithinTheWindow() {
        AtomicInteger chamadas = new AtomicInteger();
        TtlCache<String> cache = new TtlCache<>(Duration.ofMinutes(15));

        cache.get(() -> "valor-" + chamadas.incrementAndGet());
        cache.get(() -> "valor-" + chamadas.incrementAndGet());

        // Sem isto, cada visitante do site gastava uma chamada ao limite da API externa.
        assertThat(chamadas.get()).isEqualTo(1);
    }

    @Test
    void reloadsWhenTheWindowIsZero() {
        AtomicInteger chamadas = new AtomicInteger();
        TtlCache<String> cache = new TtlCache<>(Duration.ZERO);

        cache.get(() -> "valor-" + chamadas.incrementAndGet());
        cache.get(() -> "valor-" + chamadas.incrementAndGet());

        assertThat(chamadas.get()).isEqualTo(2);
    }

    @Test
    void anEmptyResultIsCachedToo() {
        AtomicInteger chamadas = new AtomicInteger();
        TtlCache<String> cache = new TtlCache<>(Duration.ofMinutes(15));

        assertThat(cache.get(() -> { chamadas.incrementAndGet(); return null; })).isNull();
        assertThat(cache.get(() -> { chamadas.incrementAndGet(); return null; })).isNull();

        // Uma conta por ligar devolve sempre vazio; sem guardar o vazio, era uma chamada
        // a API por cada visita, para sempre.
        assertThat(chamadas.get()).isEqualTo(1);
    }
}
