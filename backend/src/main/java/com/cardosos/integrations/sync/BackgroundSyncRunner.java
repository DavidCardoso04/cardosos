package com.cardosos.integrations.sync;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * §702: o GitHub tem timeout de 10s, portanto o webhook responde primeiro e sincroniza
 * depois. Dez pushes seguidos disparam dez webhooks; sem guarda, eram dez sincronizacoes
 * a correr ao mesmo tempo sobre a mesma tabela.
 *
 * A guarda e um AtomicBoolean e nao um lock distribuido de proposito: enquanto houver uma
 * instancia, chega. Com varias instancias a pior consequencia sao duas sincronizacoes
 * simultaneas, e essas ja sao idempotentes (SyncIdempotencyTest).
 *
 * Uma guarda POR FONTE, e nao uma para todas: ate 2026-09-01 era uma so, e pedir GitHub e
 * WakaTime ao mesmo tempo fazia a segunda ser ignorada em silencio. Sao integracoes
 * diferentes, com tabelas diferentes — nao ha razao para uma esperar pela outra.
 */
@Component
public class BackgroundSyncRunner {

    private static final Logger log = LoggerFactory.getLogger(BackgroundSyncRunner.class);

    private final SyncOrchestrator orchestrator;
    private final TaskExecutor taskExecutor;
    private final Map<SyncSource, AtomicBoolean> aCorrer = new EnumMap<>(SyncSource.class);

    // @Qualifier obrigatorio: o Spring regista dois TaskExecutor (applicationTaskExecutor
    // e taskScheduler) e sem isto o contexto nem arranca.
    public BackgroundSyncRunner(SyncOrchestrator orchestrator,
                                @Qualifier("applicationTaskExecutor") TaskExecutor taskExecutor) {
        this.orchestrator = orchestrator;
        this.taskExecutor = taskExecutor;
        for (SyncSource source : SyncSource.values()) {
            aCorrer.put(source, new AtomicBoolean(false));
        }
    }

    /**
     * @return true se a sincronizacao arrancou; false se ja havia uma DESTA fonte a correr.
     *
     * O tipo e um argumento e nao WEBHOOK fixo: ate 2026-09-01 o botao "Sincronizar agora"
     * do painel ficava registado no sync_log como se fosse um webhook do GitHub. Quando se
     * vai ao registo perceber porque e que uma sincronizacao correu, essa mentira custa.
     */
    public boolean trigger(SyncSource source, TriggerType tipo) {
        AtomicBoolean guarda = aCorrer.get(source);
        if (!guarda.compareAndSet(false, true)) {
            log.info("Sincronizacao de {} pedida com outra da mesma fonte a correr — ignorada", source);
            return false;
        }
        try {
            taskExecutor.execute(() -> {
                try {
                    orchestrator.run(source, tipo);
                } catch (Exception e) {
                    // O orquestrador ja regista a falha no sync_log; aqui so nao se deixa a
                    // excecao morrer sem rasto dentro do executor.
                    log.warn("Sincronizacao de {} ({}) falhou", source, tipo, e);
                } finally {
                    guarda.set(false);
                }
            });
        } catch (RuntimeException e) {
            // Executor cheio: a tarefa nunca correu, portanto o finally la de dentro nunca
            // ia libertar a guarda — e a fonte ficava "a correr" ate reiniciar.
            guarda.set(false);
            throw e;
        }
        return true;
    }
}
