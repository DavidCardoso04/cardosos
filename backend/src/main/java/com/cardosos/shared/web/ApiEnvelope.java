package com.cardosos.shared.web;

import java.time.Instant;

public record ApiEnvelope<T>(T data, Meta meta) {

    public record Meta(String source, Instant syncedAt, boolean isStale) {
    }

    public static <T> ApiEnvelope<T> of(T data, String source, Instant syncedAt) {
        return new ApiEnvelope<>(data, new Meta(source, syncedAt, false));
    }
}
