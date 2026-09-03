package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.sync.SyncJob;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.web.dto.SourceStatusDto;
import com.cardosos.integrations.web.dto.SystemStatusResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@RestController
public class SystemStatusController {

    private final IntegrationSyncLogRepository syncLogRepository;
    private final List<SyncJob> jobs;
    // O mesmo sync.max-age do agendador — Documento de Design §5: stale = última
    // sincronização > 2x o intervalo esperado.
    private final Duration intervaloEsperado;

    SystemStatusController(IntegrationSyncLogRepository syncLogRepository,
                           List<SyncJob> jobs,
                           @Value("${sync.max-age}") Duration intervaloEsperado) {
        this.syncLogRepository = syncLogRepository;
        this.jobs = jobs;
        this.intervaloEsperado = intervaloEsperado;
    }

    /** As fontes sao as do enumerado — havia aqui uma lista escrita a mao a duplica-lo. */
    @GetMapping("/api/v1/system/status")
    public SystemStatusResponse status() {
        List<SourceStatusDto> sources = Arrays.stream(SyncSource.values()).map(this::statusFor).toList();
        return new SystemStatusResponse(sources);
    }

    private SourceStatusDto statusFor(SyncSource source) {
        // Uma fonte sem chave configurada nao e avaria: e "off". Ate 2026-09-03 a WakaTime
        // sem chave gravava SUCCESS de 2 em 2 horas e aparecia aqui como "live" enquanto o
        // /stats/coding dava 404.
        if (!ligada(source)) {
            return new SourceStatusDto(source.name(), "off", null);
        }
        return syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc(source.name(), "SUCCESS")
                .map(log -> {
                    Instant syncedAt = log.getFinishedAt();
                    boolean stale = Duration.between(syncedAt, Instant.now())
                            .compareTo(intervaloEsperado.multipliedBy(2)) > 0;
                    return new SourceStatusDto(source.name(), stale ? "stale" : "live", syncedAt);
                })
                .orElseGet(() -> new SourceStatusDto(source.name(), "fault", null));
    }

    private boolean ligada(SyncSource fonte) {
        return jobs.stream().filter(j -> j.source() == fonte).findFirst().map(SyncJob::isEnabled).orElse(true);
    }
}
