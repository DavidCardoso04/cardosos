package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * A regra e a idade dos dados, nao a hora do relogio. Ate 2026-09-01 eram dois cron
 * fixos, e fora das horas deles nao havia nada: servidor desligado as 03:30 esperava
 * 24 horas pela WakaTime.
 */
class SyncSchedulerTest {

    private static final Duration DUAS_HORAS = Duration.ofHours(2);

    private IntegrationSyncLogRepository logs;
    private BackgroundSyncRunner runner;
    private SyncScheduler scheduler;

    @BeforeEach
    void preparar() {
        logs = mock(IntegrationSyncLogRepository.class);
        runner = mock(BackgroundSyncRunner.class);
        scheduler = new SyncScheduler(List.of(job(SyncSource.GITHUB)), runner, logs, DUAS_HORAS);
    }

    /** Um mock de SyncJob devolve false no isEnabled(), e uma fonte desligada nunca corre. */
    private SyncJob job(SyncSource fonte) {
        SyncJob job = mock(SyncJob.class);
        when(job.source()).thenReturn(fonte);
        when(job.isEnabled()).thenReturn(true);
        return job;
    }

    private void ultimaTentativaHa(Duration idade) {
        IntegrationSyncLog log = mock(IntegrationSyncLog.class);
        when(log.getStartedAt()).thenReturn(Instant.now().minus(idade));
        when(logs.findFirstBySourceOrderByStartedAtDesc("GITHUB")).thenReturn(Optional.of(log));
    }

    @Test
    void sincronizaQuandoPassaramMaisDeDuasHoras() {
        ultimaTentativaHa(Duration.ofHours(2).plusMinutes(1));

        scheduler.sincronizarOQueEstiverVelho();

        verify(runner).trigger(SyncSource.GITHUB, TriggerType.SCHEDULED);
    }

    @Test
    void naoSincronizaQuandoAindaNaoPassaramDuasHoras() {
        ultimaTentativaHa(Duration.ofMinutes(119));

        scheduler.sincronizarOQueEstiverVelho();

        verify(runner, never()).trigger(any(), any());
    }

    /** Primeiro arranque, ou fonte acabada de ligar: sincroniza sem esperar. */
    @Test
    void sincronizaQuandoNuncaHouveSincronizacao() {
        when(logs.findFirstBySourceOrderByStartedAtDesc("GITHUB")).thenReturn(Optional.empty());

        scheduler.sincronizarOQueEstiverVelho();

        verify(runner).trigger(SyncSource.GITHUB, TriggerType.SCHEDULED);
    }

    /**
     * Conta a ultima TENTATIVA, nao o ultimo SUCESSO. Com o sucesso, uma fonte avariada
     * era repetida a cada verificacao — de 10 em 10 minutos, tres chamadas de cada vez
     * por causa do @Retry.
     */
    @Test
    void umaFalhaRecenteContaParaORelogio() {
        IntegrationSyncLog falhada = mock(IntegrationSyncLog.class);
        when(falhada.getStartedAt()).thenReturn(Instant.now().minus(Duration.ofMinutes(10)));
        when(logs.findFirstBySourceOrderByStartedAtDesc("GITHUB")).thenReturn(Optional.of(falhada));

        scheduler.sincronizarOQueEstiverVelho();

        verify(runner, never()).trigger(any(), any());
        // E o log de sucesso nem chega a ser consultado: a decisao e so pela tentativa.
        verify(logs, never()).findFirstBySourceAndStatusOrderByStartedAtDesc(any(), eq("SUCCESS"));
    }

    /** Uma fonte velha nao arrasta outra que esteja fresca. */
    @Test
    void cadaFonteTemOSeuRelogio() {
        scheduler = new SyncScheduler(
                List.of(job(SyncSource.GITHUB), job(SyncSource.WAKATIME)), runner, logs, DUAS_HORAS);

        ultimaTentativaHa(Duration.ofHours(5));
        IntegrationSyncLog fresca = mock(IntegrationSyncLog.class);
        when(fresca.getStartedAt()).thenReturn(Instant.now().minus(Duration.ofMinutes(5)));
        when(logs.findFirstBySourceOrderByStartedAtDesc("WAKATIME")).thenReturn(Optional.of(fresca));

        scheduler.sincronizarOQueEstiverVelho();

        verify(runner).trigger(SyncSource.GITHUB, TriggerType.SCHEDULED);
        verify(runner, never()).trigger(eq(SyncSource.WAKATIME), any());
    }

    /** Fonte por configurar: nem se chega a perguntar pela idade dos dados. */
    @Test
    void naoSincronizaFonteDesligada() {
        SyncJob desligado = mock(SyncJob.class);
        when(desligado.source()).thenReturn(SyncSource.WAKATIME);
        when(desligado.isEnabled()).thenReturn(false);
        scheduler = new SyncScheduler(List.of(desligado), runner, logs, DUAS_HORAS);

        scheduler.sincronizarOQueEstiverVelho();

        verify(runner, never()).trigger(any(), any());
        verify(logs, never()).findFirstBySourceOrderByStartedAtDesc(any());
    }
}
