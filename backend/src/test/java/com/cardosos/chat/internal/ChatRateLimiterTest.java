package com.cardosos.chat.internal;

import com.cardosos.chat.domain.ChatMessageRepository;
import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatRateLimiterTest {

    private final PersistentRateLimiter persistente = mock(PersistentRateLimiter.class);

    private ChatRateLimiter limiterWithUsage(long usedToday) {
        ChatMessageRepository messages = mock(ChatMessageRepository.class);
        when(messages.countByRoleAndCreatedAtAfter(eq("USER"), any(Instant.class))).thenReturn(usedToday);
        return new ChatRateLimiter(messages, persistente);
    }

    @Test
    void allowsWhileUnderTheDailyCap() {
        assertThat(limiterWithUsage(199).allowGlobal()).isTrue();
    }

    @Test
    void blocksOnceTheDailyCapIsReached() {
        assertThat(limiterWithUsage(200).allowGlobal()).isFalse();
    }

    @Test
    void reportsHowManyRequestsAreLeftToday() {
        assertThat(limiterWithUsage(0).remainingToday()).isEqualTo(200);
        assertThat(limiterWithUsage(183).remainingToday()).isEqualTo(17);
        // nunca negativo, mesmo que a contagem ultrapasse por corrida
        assertThat(limiterWithUsage(250).remainingToday()).isZero();
    }

    @Test
    void asksTheSharedCounterForTwentyPerHourPerIp() {
        // A contagem em si passou para a base de dados na Semana 7 e e testada la
        // (PersistentRateLimiterTest). O que interessa provar aqui e que o limite pedido
        // continua a ser 20 por hora, e por IP — nao por instancia, nao global.
        when(persistente.tryAcquire(anyString(), anyInt(), any(Duration.class))).thenReturn(true);
        ChatRateLimiter limiter = limiterWithUsage(0);

        assertThat(limiter.allowIp("hash-de-teste")).isTrue();

        verify(persistente).tryAcquire("chat-ip:hash-de-teste", 20, Duration.ofHours(1));
    }

    @Test
    void blocksTheIpWhenTheSharedCounterSaysNo() {
        when(persistente.tryAcquire(anyString(), anyInt(), any(Duration.class))).thenReturn(false);

        assertThat(limiterWithUsage(0).allowIp("abusador")).isFalse();
    }
}
