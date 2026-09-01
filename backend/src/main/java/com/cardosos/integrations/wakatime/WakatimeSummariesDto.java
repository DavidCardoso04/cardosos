package com.cardosos.integrations.wakatime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Resposta de /users/current/summaries?range=last_7_days — um objeto por dia.
 *
 * Substitui o /stats/last_7_days a 2026-09-01: nas contas do plano gratuito o stats e
 * pre-calculado e devolve zeros com is_up_to_date=true, enquanto o summaries devolve o
 * tempo verdadeiro dos mesmos dias. A sincronizacao dizia SUCCESS com 0 itens e o site
 * mostrava "ainda sem dados" com uma semana de trabalho registada.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WakatimeSummariesDto(List<Dia> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Dia(@JsonProperty("grand_total") GrandTotal grandTotal, List<Linguagem> languages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GrandTotal(@JsonProperty("total_seconds") double totalSeconds) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Linguagem(String name, @JsonProperty("total_seconds") double totalSeconds) {
    }

    /**
     * Soma os dias num total unico, no formato que o resto do sistema ja consome.
     *
     * As percentagens sao recalculadas aqui: as que vem em cada dia sao a fatia desse
     * dia, e somar percentagens de dias diferentes nao significa nada.
     */
    public WakatimeStatsDto agregar() {
        double total = 0;
        Map<String, Double> porLinguagem = new TreeMap<>();

        for (Dia dia : data == null ? List.<Dia>of() : data) {
            if (dia.grandTotal() != null) {
                total += dia.grandTotal().totalSeconds();
            }
            for (Linguagem linguagem : dia.languages() == null ? List.<Linguagem>of() : dia.languages()) {
                porLinguagem.merge(linguagem.name(), linguagem.totalSeconds(), Double::sum);
            }
        }

        double finalTotal = total;
        List<WakatimeStatsDto.Language> linguagens = porLinguagem.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(e -> new WakatimeStatsDto.Language(e.getKey(),
                        finalTotal > 0 ? e.getValue() * 100 / finalTotal : 0, e.getValue()))
                .toList();

        return new WakatimeStatsDto(new WakatimeStatsDto.Data(total, humano(total), linguagens));
    }

    private static String humano(double segundos) {
        long horas = (long) (segundos / 3600);
        long minutos = (long) ((segundos % 3600) / 60);
        if (horas > 0) {
            return horas + " hrs " + minutos + " mins";
        }
        return minutos + " mins";
    }
}
