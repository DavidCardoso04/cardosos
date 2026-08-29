package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.ExperienceRepository;
import com.cardosos.portfolio.web.dto.ExperienceDto;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class ExperienceController {

    private final ExperienceRepository experiences;

    ExperienceController(ExperienceRepository experiences) {
        this.experiences = experiences;
    }

    @GetMapping("/api/v1/experience")
    @Transactional(readOnly = true)
    ApiEnvelope<List<ExperienceDto>> list(@RequestParam(required = false) String locale) {
        List<ExperienceDto> dtos = experiences.findAllByOrderByStartDateDesc().stream()
                .map(e -> ExperienceDto.from(e, locale)).toList();
        // EDITORIAL e nao GITHUB: estes dados sao escritos a mao, nao sincronizados.
        return ApiEnvelope.of(dtos, "EDITORIAL", null);
    }
}
