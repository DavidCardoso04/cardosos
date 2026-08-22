package com.cardosos.contact.internal;

import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 3 mensagens por hora e por IP (§437). A contagem passou para a base de dados na
 * Semana 7: em memoria, duas instancias davam 6/hora a quem abusasse (item 3.4 do
 * PENDENTES.md).
 */
@Component
public class RateLimiter {

    private static final int MAX_PER_WINDOW = 3;
    private static final Duration WINDOW = Duration.ofHours(1);

    private final PersistentRateLimiter limiter;

    RateLimiter(PersistentRateLimiter limiter) {
        this.limiter = limiter;
    }

    /** @return true se o pedido pode passar. */
    public boolean tryAcquire(String key) {
        return limiter.tryAcquire("contact:" + key, MAX_PER_WINDOW, WINDOW);
    }
}
