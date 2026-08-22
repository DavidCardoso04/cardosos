package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationMetric;
import com.cardosos.integrations.domain.IntegrationMetricRepository;
import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.wakatime.WakatimeClient;
import com.cardosos.integrations.wakatime.WakatimeStatsDto;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Guarda a janela de 7 dias da WakaTime: o snapshot cru para o endpoint publico, e uma
 * metrica por dia para construir historico proprio (§709 — o plano gratuito so devolve
 * 14 dias).
 *
 * Sem chave configurada nao e falha, e fonte por ligar: devolve 0 e nao escreve nada.
 */
@Component
class WakatimeSyncJob implements SyncJob {

    private static final Logger log = LoggerFactory.getLogger(WakatimeSyncJob.class);
    static final String KIND = "CODING_LAST_7_DAYS";

    private final WakatimeClient client;
    private final IntegrationSnapshotRepository snapshots;
    private final IntegrationMetricRepository metrics;
    private final ObjectMapper objectMapper;

    WakatimeSyncJob(WakatimeClient client, IntegrationSnapshotRepository snapshots,
                    IntegrationMetricRepository metrics, ObjectMapper objectMapper) {
        this.client = client;
        this.snapshots = snapshots;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    @Override
    public SyncSource source() {
        return SyncSource.WAKATIME;
    }

    @Override
    @Transactional
    public int run() {
        if (!client.isConfigured()) {
            log.info("WAKATIME_API_KEY nao configurada — sincronizacao ignorada");
            return 0;
        }

        WakatimeStatsDto stats = client.lastSevenDays();
        if (stats == null || stats.data() == null) {
            throw new IllegalStateException("WakaTime respondeu sem dados");
        }

        guardarSnapshot(stats);

        LocalDate hoje = LocalDate.now(ZoneOffset.UTC);
        guardarMetrica("total_seconds_7d", BigDecimal.valueOf(stats.data().totalSeconds()), "seconds", hoje);

        int linguagens = 0;
        if (stats.data().languages() != null) {
            for (WakatimeStatsDto.Language lang : stats.data().languages()) {
                guardarMetrica("language_seconds_7d:" + lang.name(),
                        BigDecimal.valueOf(lang.totalSeconds()), "seconds", hoje);
                linguagens++;
            }
        }
        return linguagens;
    }

    private void guardarSnapshot(WakatimeStatsDto stats) {
        try {
            snapshots.markAllNotCurrent(source().name(), KIND);
            snapshots.save(new IntegrationSnapshot(source().name(), KIND,
                    objectMapper.writeValueAsString(stats.data())));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao serializar snapshot " + KIND, e);
        }
    }

    /** Upsert por (source, metric_key, captured_for): sincronizar duas vezes no mesmo dia
     *  atualiza o valor em vez de duplicar a linha. */
    private void guardarMetrica(String chave, BigDecimal valor, String unidade, LocalDate dia) {
        metrics.findBySourceAndMetricKeyAndCapturedFor(source().name(), chave, dia)
                .ifPresentOrElse(
                        existente -> existente.updateValue(valor),
                        () -> metrics.save(new IntegrationMetric(source().name(), chave, valor, unidade, dia)));
    }
}
