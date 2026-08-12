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
}
