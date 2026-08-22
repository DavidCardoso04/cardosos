package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.internal.FrontendRevalidator;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class SyncOrchestrator {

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

        IntegrationSyncLog log = new IntegrationSyncLog(source.name(), triggerType.name());
        syncLogRepository.save(log);
        Instant start = Instant.now();
        try {
            int items = job.run();
            log.markSuccess(items, Duration.between(start, Instant.now()).toMillis());
            // So no caminho de sucesso: uma sincronizacao falhada nao muda dados, e
            // revalidar ai so apagava cache boa.
            if (revalidator != null) {
                revalidator.onSyncSucceeded();
            }
        } catch (Exception e) {
            log.markFailed(e.getMessage(), Duration.between(start, Instant.now()).toMillis());
        } finally {
            syncLogRepository.save(log);
        }
    }
}
