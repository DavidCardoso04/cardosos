package com.cardosos.integrations.sync;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class SyncScheduler {

    private final SyncOrchestrator orchestrator;

    SyncScheduler(SyncOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @Scheduled(cron = "0 0 */6 * * *")
    void syncGithub() {
        orchestrator.run(SyncSource.GITHUB, TriggerType.SCHEDULED);
    }

    // Uma vez por dia chega: a janela da WakaTime e de 7 dias e so muda ao dia.
    @Scheduled(cron = "0 30 3 * * *")
    void syncWakatime() {
        orchestrator.run(SyncSource.WAKATIME, TriggerType.SCHEDULED);
    }
}
