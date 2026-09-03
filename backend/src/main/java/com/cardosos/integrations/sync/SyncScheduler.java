package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Sincroniza por idade dos dados, nao a horas fixas.
 *
 * Ate 2026-09-01 eram dois cron: GitHub de 6 em 6h, WakaTime as 03:30. O problema das
 * horas fixas e o que acontece fora delas — servidor desligado as 03:30 queria dizer
 * esperar 24 horas pela WakaTime, e um arranque as 06:05 esperava quase seis pelo GitHub.
 * Agora ha uma verificacao frequente que so dispara o que estiver velho, e um arranque
 * atualiza logo o que precisar.
 *
 * Compara-se com a ultima TENTATIVA e nao com o ultimo SUCESSO, de proposito. Com o
 * sucesso, uma fonte avariada era repetida a cada verificacao — de 10 em 10 minutos, e
 * cada tentativa faz ate tres chamadas por causa do @Retry. Com a tentativa, uma falha
 * conta para o relogio e ha nova daqui a duas horas. Que os dados estao velhos ve-se no
 * painel e no /actuator/health, que e onde deve ver-se.
 *
 * Quem dispara e o BackgroundSyncRunner e nao o orquestrador diretamente: com uma
 * verificacao frequente e sincronizacoes que demoram, e preciso a guarda por fonte para
 * nao empilhar duas da mesma.
 */
@Component
class SyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncScheduler.class);

    private final List<SyncJob> jobs;
    private final BackgroundSyncRunner runner;
    private final IntegrationSyncLogRepository syncLogs;
    private final Duration idadeMaxima;

    SyncScheduler(List<SyncJob> jobs, BackgroundSyncRunner runner,
                  IntegrationSyncLogRepository syncLogs,
                  @Value("${sync.max-age}") Duration idadeMaxima) {
        this.jobs = jobs;
        this.runner = runner;
        this.syncLogs = syncLogs;
        this.idadeMaxima = idadeMaxima;
    }

    /**
     * Percorre as fontes registadas — nao ha lista escrita a mao aqui: uma implementacao
     * nova de SyncJob entra sozinha, como no orquestrador.
     */
    @Scheduled(fixedDelayString = "${sync.check-interval}", initialDelayString = "${sync.initial-delay}")
    void sincronizarOQueEstiverVelho() {
        for (SyncJob job : jobs) {
            SyncSource fonte = job.source();
            if (job.isEnabled() && precisaDeSincronizar(fonte)) {
                runner.trigger(fonte, TriggerType.SCHEDULED);
            }
        }
    }

    private boolean precisaDeSincronizar(SyncSource fonte) {
        return syncLogs.findFirstBySourceOrderByStartedAtDesc(fonte.name())
                .map(IntegrationSyncLog::getStartedAt)
                .map(ultima -> {
                    Duration idade = Duration.between(ultima, Instant.now());
                    boolean velho = idade.compareTo(idadeMaxima) >= 0;
                    if (velho) {
                        log.info("{} sem sincronizar ha {} min — a disparar", fonte, idade.toMinutes());
                    }
                    return velho;
                })
                // Nunca sincronizada: e o primeiro arranque, ou uma fonte acabada de ligar.
                .orElseGet(() -> {
                    log.info("{} ainda sem sincronizacao nenhuma — a disparar", fonte);
                    return true;
                });
    }
}
