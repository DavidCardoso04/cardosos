package com.cardosos.integrations.wakatime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * §7.3: a WakaTime autentica com Basic, e a password e a propria chave em base64.
 *
 * Sem chave configurada devolve null em vez de rebentar — o site tem de arrancar sem esta
 * integracao, e o cartao "AGORA" trata a ausencia como "fonte por ligar", nao como erro.
 */
@Component
public class WakatimeClient {

    private final RestClient restClient;
    private final String apiKey;

    WakatimeClient(RestClient.Builder builder,
                   @Value("${wakatime.base-url}") String baseUrl,
                   @Value("${wakatime.api-key:}") String apiKey) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * @return estatisticas dos ultimos 7 dias, ou null se nao houver chave configurada.
     *
     * Le o /summaries e nao o /stats: o segundo e pre-calculado e, no plano gratuito,
     * devolve zeros com is_up_to_date=true mesmo com tempo registado. Verificado a
     * 2026-09-01 contra a conta real — o stats dizia "0 secs" para a semana em que o
     * summaries dava 2h11 num unico dia.
     */
    public WakatimeStatsDto lastSevenDays() {
        if (!isConfigured()) {
            return null;
        }
        String basic = Base64.getEncoder().encodeToString(apiKey.getBytes(StandardCharsets.UTF_8));
        WakatimeSummariesDto resumo = restClient.get()
                .uri("/users/current/summaries?range=last_7_days")
                .header("Authorization", "Basic " + basic)
                .retrieve()
                .body(WakatimeSummariesDto.class);
        return resumo == null ? null : resumo.agregar();
    }
}
