package com.cardosos.chat.internal;

import com.cardosos.chat.domain.ChatMessageRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatRateLimiterTest {

    private ChatRateLimiter limiterWithUsage(long usedToday) {
        ChatMessageRepository messages = mock(ChatMessageRepository.class);
        when(messages.countByRoleAndCreatedAtAfter(eq("USER"), any(Instant.class))).thenReturn(usedToday);
        return new ChatRateLimiter(messages);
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
    void blocksAnIpAfterTwentyRequestsInTheSameHour() {
        ChatRateLimiter limiter = limiterWithUsage(0);
        String ip = "hash-de-teste";

        for (int i = 1; i <= 20; i++) {
            assertThat(limiter.allowIp(ip)).as("pedido %d", i).isTrue();
        }
        assertThat(limiter.allowIp(ip)).isFalse();
    }

    @Test
    void countsEachIpSeparately() {
        ChatRateLimiter limiter = limiterWithUsage(0);

        for (int i = 0; i < 20; i++) {
            limiter.allowIp("abusador");
        }

        assertThat(limiter.allowIp("abusador")).isFalse();
        assertThat(limiter.allowIp("outra-pessoa")).isTrue();
    }
}
