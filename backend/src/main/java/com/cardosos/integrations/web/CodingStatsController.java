package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.wakatime.WakatimeStatsDto;
import com.cardosos.integrations.web.dto.CodingStatsDto;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.Comparator;
import java.util.List;

@RestController
public class CodingStatsController {

    private final IntegrationSnapshotRepository snapshots;
    private final ObjectMapper objectMapper;

    CodingStatsController(IntegrationSnapshotRepository snapshots, ObjectMapper objectMapper) {
        this.snapshots = snapshots;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/api/v1/stats/coding")
    public ApiEnvelope<CodingStatsDto> coding() {
        // 404 e nao 200-com-vazio: o cliente do front-end distingue "nao ha" de
        // "nao consegui ler" desde a Semana 6, e o cartao AGORA precisa dessa diferenca
        // para dizer "por ligar" em vez de "indisponivel".
        IntegrationSnapshot snapshot = snapshots
                .findFirstBySourceAndKindAndCurrentTrue("WAKATIME", "CODING_LAST_7_DAYS")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Ainda sem dados de tempo de codigo"));

        WakatimeStatsDto.Data data;
        try {
            data = objectMapper.readValue(snapshot.getRawJson(), WakatimeStatsDto.Data.class);
        } catch (Exception e) {
            throw new IllegalStateException("Snapshot da WakaTime corrompido", e);
        }

        List<CodingStatsDto.LanguageShare> linguagens = data.languages() == null ? List.of()
                : data.languages().stream()
                        .sorted(Comparator.comparingDouble(WakatimeStatsDto.Language::percent).reversed())
                        .map(l -> new CodingStatsDto.LanguageShare(l.name(), l.percent()))
                        .toList();

        return ApiEnvelope.of(
                new CodingStatsDto(data.totalSeconds(), data.humanReadableTotal(), linguagens),
                "WAKATIME", snapshot.getCapturedAt());
    }
}
