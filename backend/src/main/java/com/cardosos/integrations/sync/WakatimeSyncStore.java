package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationMetric;
import com.cardosos.integrations.domain.IntegrationMetricRepository;
import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.wakatime.WakatimeStatsDto;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * As escritas da WakaTime, sem chamada externa la dentro.
 *
 * Num bean proprio e nao num metodo do WakatimeSyncJob: o @Transactional so vale quando a
 * chamada passa pelo proxy do Spring, e job.run() a chamar this.guardar() nao passa —
 * ficaria sem transacao nenhuma, em silencio.
 */
@Component
class WakatimeSyncStore {

    static final String KIND = "CODING_LAST_7_DAYS";

    private final IntegrationSnapshotRepository snapshots;
    private final IntegrationMetricRepository metrics;
    private final ObjectMapper objectMapper;

    WakatimeSyncStore(IntegrationSnapshotRepository snapshots, IntegrationMetricRepository metrics,
                      ObjectMapper objectMapper) {
        this.snapshots = snapshots;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    /** @return quantas linguagens ficaram registadas. */
    @Transactional
    int guardar(WakatimeStatsDto stats) {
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

    /** Um so snapshot por fonte: o historico proprio esta nas metricas, nao aqui (ver GithubSyncStore). */
    private void guardarSnapshot(WakatimeStatsDto stats) {
        try {
            snapshots.deleteBySourceAndKind(SyncSource.WAKATIME.name(), KIND);
            snapshots.save(new IntegrationSnapshot(SyncSource.WAKATIME.name(), KIND,
                    objectMapper.writeValueAsString(stats.data())));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao serializar snapshot " + KIND, e);
        }
    }

    /** Upsert por (source, metric_key, captured_for): sincronizar duas vezes no mesmo dia
     *  atualiza o valor em vez de duplicar a linha. */
    private void guardarMetrica(String chave, BigDecimal valor, String unidade, LocalDate dia) {
        metrics.findBySourceAndMetricKeyAndCapturedFor(SyncSource.WAKATIME.name(), chave, dia)
                .ifPresentOrElse(
                        existente -> existente.updateValue(valor),
                        () -> metrics.save(new IntegrationMetric(SyncSource.WAKATIME.name(), chave, valor, unidade, dia)));
    }
}
