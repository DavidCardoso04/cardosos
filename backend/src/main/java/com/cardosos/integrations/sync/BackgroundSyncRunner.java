package com.cardosos.integrations.sync;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * §702: o GitHub tem timeout de 10s, portanto o webhook responde primeiro e sincroniza
 * depois. Dez pushes seguidos disparam dez webhooks; sem guarda, eram dez sincronizacoes
 * a correr ao mesmo tempo sobre a mesma tabela.
 *
 * A guarda e um AtomicBoolean e nao um lock distribuido de proposito: enquanto houver uma
 * instancia, chega. Com varias instancias a pior consequencia sao duas sincronizacoes
 * simultaneas, e essas ja sao idempotentes (SyncIdempotencyTest).
 */
@Component
public class BackgroundSyncRunner {

    private static final Logger log = LoggerFactory.getLogger(BackgroundSyncRunner.class);

    private final SyncOrchestrator orchestrator;
    private final TaskExecutor taskExecutor;
    private final AtomicBoolean aCorrer = new AtomicBoolean(false);

    // @Qualifier obrigatorio: o Spring regista dois TaskExecutor (applicationTaskExecutor
    // e taskScheduler) e sem isto o contexto nem arranca.
    public BackgroundSyncRunner(SyncOrchestrator orchestrator,
                                @Qualifier("applicationTaskExecutor") TaskExecutor taskExecutor) {
        this.orchestrator = orchestrator;
        this.taskExecutor = taskExecutor;
    }

    /** @return true se a sincronizacao arrancou; false se ja havia uma a correr. */
    public boolean trigger(SyncSource source) {
        if (!aCorrer.compareAndSet(false, true)) {
            log.info("Sincronizacao de {} pedida com outra ja a correr — ignorada", source);
            return false;
        }
        taskExecutor.execute(() -> {
            try {
                orchestrator.run(source, TriggerType.WEBHOOK);
            } catch (Exception e) {
                // O orquestrador ja regista a falha no sync_log; aqui so nao se deixa a
                // excecao morrer sem rasto dentro do executor.
                log.warn("Sincronizacao de {} por webhook falhou", source, e);
            } finally {
                aCorrer.set(false);
            }
        });
        return true;
    }
}
