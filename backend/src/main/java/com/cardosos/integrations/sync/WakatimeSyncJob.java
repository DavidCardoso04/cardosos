package com.cardosos.integrations.sync;

import com.cardosos.integrations.wakatime.WakatimeClient;
import com.cardosos.integrations.wakatime.WakatimeStatsDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Le a janela de 7 dias da WakaTime e entrega ao WakatimeSyncStore, que escreve: o
 * snapshot cru para o endpoint publico e uma metrica por dia, para construir historico
 * proprio (§709 — o plano gratuito so devolve 14 dias).
 *
 * Sem chave configurada nao e falha, e fonte por ligar: devolve 0 e nao escreve nada.
 *
 * Sem @Transactional: ate 2026-09-01 a chamada HTTP acontecia dentro da transacao.
 */
@Component
class WakatimeSyncJob implements SyncJob {

    private static final Logger log = LoggerFactory.getLogger(WakatimeSyncJob.class);

    private final WakatimeClient client;
    private final WakatimeSyncStore store;

    WakatimeSyncJob(WakatimeClient client, WakatimeSyncStore store) {
        this.client = client;
        this.store = store;
    }

    @Override
    public SyncSource source() {
        return SyncSource.WAKATIME;
    }

    @Override
    public int run() {
        if (!client.isConfigured()) {
            log.info("WAKATIME_API_KEY nao configurada — sincronizacao ignorada");
            return 0;
        }

        WakatimeStatsDto stats = client.lastSevenDays();
        if (stats == null || stats.data() == null) {
            throw new IllegalStateException("WakaTime respondeu sem dados");
        }
        return store.guardar(stats);
    }
}
