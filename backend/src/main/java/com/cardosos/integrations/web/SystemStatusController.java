package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.web.dto.SourceStatusDto;
import com.cardosos.integrations.web.dto.SystemStatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
public class SystemStatusController {

    // O Strava saiu a 2026-08-23: a API deles exige subscricao paga para este acesso.
    private static final List<String> KNOWN_SOURCES = List.of("GITHUB", "WAKATIME", "SPOTIFY");

    // Intervalo esperado do único sync job que existe hoje (GithubSyncJob, cron de 6h em
    // SyncScheduler) — Documento de Design §5: stale = última sincronização > 2x o
    // intervalo. O SPOTIFY le-se na hora e nao tem SyncJob de proposito, por isso
    // nunca têm log de SUCCESS e caem sempre no ramo "fault" abaixo, independentemente deste
    // valor — reutilizá-lo para elas é só um placeholder inofensivo até essa semana.
    private static final Duration EXPECTED_INTERVAL = Duration.ofHours(6);

    private final IntegrationSyncLogRepository syncLogRepository;

    SystemStatusController(IntegrationSyncLogRepository syncLogRepository) {
        this.syncLogRepository = syncLogRepository;
    }

    @GetMapping("/api/v1/system/status")
    public SystemStatusResponse status() {
        List<SourceStatusDto> sources = KNOWN_SOURCES.stream().map(this::statusFor).toList();
        return new SystemStatusResponse(sources);
    }

    private SourceStatusDto statusFor(String source) {
        return syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc(source, "SUCCESS")
                .map(log -> {
                    Instant syncedAt = log.getFinishedAt();
                    Duration age = Duration.between(syncedAt, Instant.now());
                    boolean stale = age.compareTo(EXPECTED_INTERVAL.multipliedBy(2)) > 0;
                    String state = stale ? "stale" : "live";
                    String summary = (stale ? "dados de " : "sincronizado ") + relativeLabel(age);
                    return new SourceStatusDto(source, state, syncedAt, summary);
                })
                .orElseGet(() -> new SourceStatusDto(source, "fault", null, "ainda sem sincronização"));
    }

    private static String relativeLabel(Duration age) {
        long minutes = age.toMinutes();
        if (minutes < 1) return "agora";
        if (minutes < 60) return "há " + minutes + " min";
        long hours = age.toHours();
        if (hours < 24) return "há " + hours + " h";
        return "há " + age.toDays() + " d";
    }
}
