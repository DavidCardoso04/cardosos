package com.cardosos.integrations.web.dto;

import java.util.List;

/**
 * Estatisticas de codigo dos ultimos 7 dias, na forma que o front-end consome.
 * Nao expoe a resposta da WakaTime tal e qual: o site nao tem de mudar se eles mudarem
 * o formato deles.
 */
public record CodingStatsDto(
        double totalSeconds,
        String humanReadable,
        List<LanguageShare> languages) {

    public record LanguageShare(String name, double percentage) {
    }
}
