package com.cardosos.integrations.web;

import com.cardosos.integrations.web.dto.SourceStatusDto;
import com.cardosos.integrations.web.dto.SystemStatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SystemStatusController {

    private static final List<String> KNOWN_SOURCES = List.of("GITHUB", "WAKATIME", "SPOTIFY", "STRAVA");

    @GetMapping("/api/v1/system/status")
    public SystemStatusResponse status() {
        List<SourceStatusDto> sources = KNOWN_SOURCES.stream()
                .map(source -> new SourceStatusDto(source, "fault", null, "ainda sem sincronização"))
                .toList();
        return new SystemStatusResponse(sources);
    }
}
