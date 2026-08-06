package com.cardosos.integrations.web.dto;

import java.time.Instant;

public record SourceStatusDto(String source, String state, Instant syncedAt, String summary) {
}
