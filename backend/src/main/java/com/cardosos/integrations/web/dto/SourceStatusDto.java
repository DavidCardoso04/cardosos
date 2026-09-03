package com.cardosos.integrations.web.dto;

import java.time.Instant;

/**
 * @param state "live", "stale", "fault" (nunca sincronizou) ou "off" (fonte por configurar).
 *              Havia tambem um `summary` em portugues; o front-end nunca o leu — monta o
 *              texto na lingua da pagina — e saiu a 2026-09-03.
 */
public record SourceStatusDto(String source, String state, Instant syncedAt) {
}
