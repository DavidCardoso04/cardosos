package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.web.dto.SourceStatusDto;
import com.cardosos.integrations.web.dto.SystemStatusResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
public class SystemStatusController {

    // Strava e Spotify sairam a 2026-08-24: ambas as APIs exigem subscricao paga.
    private static final List<String> KNOWN_SOURCES = List.of("GITHUB", "WAKATIME");

    private final IntegrationSyncLogRepository syncLogRepository;
    // O mesmo sync.max-age do agendador — Documento de Design §5: stale = última
    // sincronização > 2x o intervalo esperado. Uma fonte sem SyncJob nunca tem log de
    // SUCCESS e cai sempre no ramo "fault" abaixo, seja qual for este valor.
    private final Duration intervaloEsperado;

    SystemStatusController(IntegrationSyncLogRepository syncLogRepository,
                           @Value("${sync.max-age}") Duration intervaloEsperado) {
        this.syncLogRepository = syncLogRepository;
        this.intervaloEsperado = intervaloEsperado;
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
                    boolean stale = age.compareTo(intervaloEsperado.multipliedBy(2)) > 0;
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
