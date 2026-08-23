package com.cardosos.integrations.strava;

import java.time.Instant;

/** Ultima atividade registada. Distancia em metros e tempo em segundos, tal como a API
 *  do Strava os devolve — a formatacao e do front-end, que sabe a lingua. */
public record LastActivityDto(String name, String type, double distanceMeters,
                              int movingTimeSeconds, Instant startedAt) {
}
