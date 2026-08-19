package com.cardosos.chat.internal;

import com.cardosos.chat.domain.ChatMessageRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Dois limites, com origens diferentes de proposito (§437):
 *
 *  - 200/dia global, contado na BASE DE DADOS. Protege a carteira, e tem de sobreviver
 *    a reinicios — um contador em memoria zerava a cada deploy e o teto deixava de
 *    existir na pratica, que e exatamente quando a fatura dispara.
 *  - 20/hora por IP, contado em MEMORIA. Protege contra um abusador individual; perder
 *    a contagem num reinicio e aceitavel porque o teto global continua de pe.
 *
 * Nota para a Semana 7: com mais do que uma instancia, a parte em memoria deixa de
 * contar bem. O limite global, esse, continua correto por vir da base de dados.
 */
@Component
public class ChatRateLimiter {

    static final int MAX_PER_DAY_GLOBAL = 200;
    private static final int MAX_PER_HOUR_PER_IP = 20;
    private static final Duration IP_WINDOW = Duration.ofHours(1);

    private record Counter(Instant windowStart, AtomicInteger count) {}

    private final Map<String, Counter> perIp = new ConcurrentHashMap<>();
    private final ChatMessageRepository messages;

    ChatRateLimiter(ChatMessageRepository messages) {
        this.messages = messages;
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
        Instant now = Instant.now();
        Counter counter = perIp.compute(ipHash, (k, existing) -> {
            if (existing == null || existing.windowStart().plus(IP_WINDOW).isBefore(now)) {
                return new Counter(now, new AtomicInteger(0));
            }
            return existing;
        });
        return counter.count().incrementAndGet() <= MAX_PER_HOUR_PER_IP;
    }

    @Scheduled(fixedDelay = 900_000) // 15 min
    void evictExpired() {
        Instant cutoff = Instant.now().minus(IP_WINDOW);
        perIp.entrySet().removeIf(entry -> entry.getValue().windowStart().isBefore(cutoff));
    }
}
