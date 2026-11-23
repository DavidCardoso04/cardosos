package com.cardosos.integrations.wakatime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Autentica com um token OAuth da propria conta, em Bearer.
 *
 * Ate 2026-11 era a API key em Basic (§7.3). A WakaTime passou a responder 403 "API Keys
 * are only for plugins, use your personal oauth token instead" — a chave so serve para os
 * plugins dos editores enviarem tempo, nao para ler. O site deixou de sincronizar a
 * 2026-11-01 sem nada mudar do nosso lado. Para uma conta so, nao e preciso app OAuth nem
 * fluxo de redirecionamento: o token pessoal tira-se em wakatime.com/oauth, e os tokens
 * desse tipo nao expiram na pratica (100 anos, segundo a documentacao).
 *
 * Sem token configurado devolve null em vez de rebentar — o site tem de arrancar sem esta
 * integracao, e o cartao "AGORA" trata a ausencia como "fonte por ligar", nao como erro.
 */
@Component
public class WakatimeClient {

    private final RestClient restClient;
    private final String token;

    WakatimeClient(RestClient.Builder builder,
                   @Value("${wakatime.base-url}") String baseUrl,
                   @Value("${wakatime.token:}") String token) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.token = token;
    }

    public boolean isConfigured() {
        return token != null && !token.isBlank();
    }

    /**
     * @return estatisticas dos ultimos 7 dias, ou null se nao houver token configurado.
     *
     * Le o /summaries e nao o /stats: o segundo e pre-calculado e, no plano gratuito,
     * devolve zeros com is_up_to_date=true mesmo com tempo registado. Verificado a
     * 2026-09-01 contra a conta real — o stats dizia "0 secs" para a semana em que o
     * summaries dava 2h11 num unico dia. O token precisa do ambito read_summaries.
     */
    public WakatimeStatsDto lastSevenDays() {
        if (!isConfigured()) {
            return null;
        }
        WakatimeSummariesDto resumo = restClient.get()
                .uri("/users/current/summaries?range=last_7_days")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(WakatimeSummariesDto.class);
        return resumo == null ? null : resumo.agregar();
    }
}
