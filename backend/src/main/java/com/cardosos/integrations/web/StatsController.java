package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.github.ContributionCalendarDto;
import com.cardosos.shared.web.ApiEnvelope;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StatsController {

    private final IntegrationSnapshotRepository snapshotRepository;
    private final ObjectMapper objectMapper;

    StatsController(IntegrationSnapshotRepository snapshotRepository, ObjectMapper objectMapper) {
        this.snapshotRepository = snapshotRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/api/v1/stats/github")
    public ApiEnvelope<ContributionCalendarDto> github() {
        IntegrationSnapshot snapshot = snapshotRepository
                .findFirstBySourceAndKindAndCurrentTrue("GITHUB", "CONTRIBUTIONS")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ainda sem dados de contribuições"));

        ContributionCalendarDto calendar;
        try {
            calendar = objectMapper.readValue(snapshot.getRawJson(), ContributionCalendarDto.class);
        } catch (Exception e) {
            throw new IllegalStateException("Snapshot de contribuições corrompido", e);
        }
        return ApiEnvelope.of(calendar, "GITHUB", snapshot.getCapturedAt());
    }
}
