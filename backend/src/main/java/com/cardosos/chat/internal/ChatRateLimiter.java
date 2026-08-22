package com.cardosos.chat.internal;

import com.cardosos.chat.domain.ChatMessageRepository;
import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Dois limites, com origens diferentes de proposito (§437):
 *
 *  - 200/dia global, contado na BASE DE DADOS. Protege a carteira, e tem de sobreviver
 *    a reinicios — um contador em memoria zerava a cada deploy e o teto deixava de
 *    existir na pratica, que e exatamente quando a fatura dispara.
 *  - 20/hora por IP, tambem na BASE DE DADOS desde a Semana 7. Em memoria, duas
 *    instancias davam 40/hora ao mesmo abusador — cada uma contava a sua metade.
 */
@Component
public class ChatRateLimiter {

    static final int MAX_PER_DAY_GLOBAL = 200;
    private static final int MAX_PER_HOUR_PER_IP = 20;
    private static final Duration IP_WINDOW = Duration.ofHours(1);

    private final ChatMessageRepository messages;
    private final PersistentRateLimiter limiter;

    ChatRateLimiter(ChatMessageRepository messages, PersistentRateLimiter limiter) {
        this.messages = messages;
        this.limiter = limiter;
    }

    /** Conta so as perguntas (USER); as respostas do modelo nao gastam quota. */
    private long usedToday() {
        return messages.countByRoleAndCreatedAtAfter("USER", Instant.now().minus(Duration.ofDays(1)));
    }

    public boolean allowGlobal() {
        return usedToday() < MAX_PER_DAY_GLOBAL;
    }

    public long remainingToday() {
        return Math.max(0, MAX_PER_DAY_GLOBAL - usedToday());
    }

    public boolean allowIp(String ipHash) {
        return limiter.tryAcquire("chat-ip:" + ipHash, MAX_PER_HOUR_PER_IP, IP_WINDOW);
    }
}
