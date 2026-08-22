package com.cardosos.integrations.wakatime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Resposta de /users/current/stats/last_7_days (§7.3 do Documento Tecnico). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WakatimeStatsDto(Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            @JsonProperty("total_seconds") double totalSeconds,
            @JsonProperty("human_readable_total") String humanReadableTotal,
            List<Language> languages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Language(String name, double percent, @JsonProperty("total_seconds") double totalSeconds) {
    }
}
