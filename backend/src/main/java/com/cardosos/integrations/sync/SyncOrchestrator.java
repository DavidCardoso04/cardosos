package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.internal.FrontendRevalidator;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class SyncOrchestrator {

    private static final Logger logger = LoggerFactory.getLogger(SyncOrchestrator.class);

    private final List<SyncJob> jobs;
    private final IntegrationSyncLogRepository syncLogRepository;
    private final FrontendRevalidator revalidator;

    public SyncOrchestrator(List<SyncJob> jobs, IntegrationSyncLogRepository syncLogRepository,
                            FrontendRevalidator revalidator) {
        this.jobs = jobs;
        this.syncLogRepository = syncLogRepository;
        this.revalidator = revalidator;
    }

    public void run(SyncSource source, TriggerType triggerType) {
        SyncJob job = jobs.stream()
                .filter(j -> j.source() == source)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sem SyncJob registado para " + source));

        if (!job.isEnabled()) {
            logger.info("{} por configurar — sincronizacao ({}) ignorada", source, triggerType);
            return;
        }

        IntegrationSyncLog log = new IntegrationSyncLog(source.name(), triggerType.name());
        syncLogRepository.save(log);
        Instant start = Instant.now();
        try {
            int items = job.run();
            log.markSuccess(items, Duration.between(start, Instant.now()).toMillis());
            // So no caminho de sucesso: uma sincronizacao falhada nao muda dados, e
            // revalidar ai so apagava cache boa. Quando o run() devolve, a projecao ja
            // esta guardada — os listeners do portfolio sao sincronos (ver
            // ProjectProjectionUpdater); revalidar antes disso servia dados velhos.
            revalidator.onSyncSucceeded();
        } catch (Exception e) {
            // toString e nao getMessage: um NullPointerException sem mensagem deixava a
            // coluna error_message a NULL e a falha sem rasto nenhum no log da aplicacao.
            logger.warn("Sincronizacao de {} ({}) falhou", source, triggerType, e);
            log.markFailed(e.toString(), Duration.between(start, Instant.now()).toMillis());
        } finally {
            syncLogRepository.save(log);
        }
    }
}
