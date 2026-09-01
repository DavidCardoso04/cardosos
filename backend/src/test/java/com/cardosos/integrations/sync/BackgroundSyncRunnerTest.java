package com.cardosos.integrations.sync;

import org.junit.jupiter.api.Test;
import org.springframework.core.task.SyncTaskExecutor;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BackgroundSyncRunnerTest {

    /** Orquestrador falso: regista as chamadas em vez de tocar em rede ou base de dados. */
    private static class OrquestradorFalso extends SyncOrchestrator {
        final List<TriggerType> chamadas = new ArrayList<>();

        OrquestradorFalso() {
            super(List.of(), null, null);
        }

        @Override
        public void run(SyncSource source, TriggerType triggerType) {
            chamadas.add(triggerType);
        }
    }

    @Test
    void triggersTheSyncWithTheWebhookTriggerType() {
        OrquestradorFalso orquestrador = new OrquestradorFalso();
        BackgroundSyncRunner runner = new BackgroundSyncRunner(orquestrador, new SyncTaskExecutor());

        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK)).isTrue();
        assertThat(orquestrador.chamadas).containsExactly(TriggerType.WEBHOOK);
    }

    @Test
    void doesNotPileUpWhenOneIsAlreadyRunning() {
        OrquestradorFalso orquestrador = new OrquestradorFalso();
        // Executor que guarda a tarefa sem a correr: simula uma sincronizacao em curso.
        List<Runnable> pendentes = new ArrayList<>();
        BackgroundSyncRunner runner = new BackgroundSyncRunner(orquestrador, pendentes::add);

        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK)).isTrue();
        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK))
                .as("com uma sincronizacao em curso, a segunda e ignorada")
                .isFalse();
        assertThat(pendentes).hasSize(1);
    }

    @Test
    void releasesTheGuardAfterFinishing() {
        OrquestradorFalso orquestrador = new OrquestradorFalso();
        BackgroundSyncRunner runner = new BackgroundSyncRunner(orquestrador, new SyncTaskExecutor());

        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK)).isTrue();
        // Se a guarda ficasse presa, o webhook deixava de sincronizar para sempre depois
        // do primeiro push — e nada no site daria por isso.
        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK)).isTrue();
        assertThat(orquestrador.chamadas).hasSize(2);
    }

    /**
     * A guarda era uma so para todas as fontes: pedir GitHub e WakaTime ao mesmo tempo
     * fazia a segunda ser ignorada em silencio. Apareceu quando o botao do painel passou
     * a sincronizar as duas — o GitHub corria, a WakaTime dizia 200 e nao fazia nada.
     */
    @Test
    void differentSourcesDoNotBlockEachOther() {
        OrquestradorFalso orquestrador = new OrquestradorFalso();
        List<Runnable> pendentes = new ArrayList<>();
        BackgroundSyncRunner runner = new BackgroundSyncRunner(orquestrador, pendentes::add);

        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK)).isTrue();
        assertThat(runner.trigger(SyncSource.WAKATIME, TriggerType.WEBHOOK))
                .as("fontes diferentes correm em paralelo")
                .isTrue();

        // A mesma fonte, essa sim, continua a ser ignorada enquanto a anterior nao acaba.
        assertThat(runner.trigger(SyncSource.GITHUB, TriggerType.WEBHOOK)).isFalse();
        assertThat(pendentes).hasSize(2);
    }
}
