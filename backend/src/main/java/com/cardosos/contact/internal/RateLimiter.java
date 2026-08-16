package com.cardosos.contact.internal;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Janela fixa por chave, em memória. Sem Bucket4j nem Redis de propósito: é um
 * endpoint, numa instância só, com um limite baixo. A mesma lógica de proporção do
 * ADR-003 — a solução tem de ser do tamanho do problema.
 *
 * Nota para a Semana 7: se passar a haver mais de uma instância, isto deixa de contar
 * bem e passa a precisar de estado partilhado.
 */
@Component
public class RateLimiter {

    private static final int MAX_PER_WINDOW = 3;
    private static final Duration WINDOW = Duration.ofHours(1);

    private record Counter(Instant windowStart, AtomicInteger count) {
    }

    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    /** @return true se o pedido pode passar. */
    public boolean tryAcquire(String key) {
        Instant now = Instant.now();
        Counter counter = counters.compute(key, (k, existing) -> {
            if (existing == null || existing.windowStart().plus(WINDOW).isBefore(now)) {
                return new Counter(now, new AtomicInteger(0));
            }
            return existing;
        });
        return counter.count().incrementAndGet() <= MAX_PER_WINDOW;
    }

    @Scheduled(fixedDelay = 900_000) // 15 min
    void evictExpired() {
        Instant cutoff = Instant.now().minus(WINDOW);
        counters.entrySet().removeIf(entry -> entry.getValue().windowStart().isBefore(cutoff));
    }
}
