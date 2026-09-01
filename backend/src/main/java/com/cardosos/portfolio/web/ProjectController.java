package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.cardosos.portfolio.web.dto.ProjectDetailDto;
import com.cardosos.portfolio.web.dto.ProjectSummaryDto;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

@RestController
public class ProjectController {

    private final ProjectRepository projectRepository;

    ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    // @Transactional: languageBytes é @ElementCollection lazy e open-in-view está desligado
    // (application.yml) — sem sessão aberta, ler languageBytes fora do repositório lança
    // LazyInitializationException.
    @Transactional(readOnly = true)
    @GetMapping("/api/v1/projects")
    public ApiEnvelope<List<ProjectSummaryDto>> list(
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String lang,
            // locale (idioma do texto) nao e o mesmo que lang (linguagem de programacao,
            // filtro que ja existia). Nomes parecidos, coisas diferentes.
            @RequestParam(required = false) String locale) {

        List<Project> projects = Boolean.TRUE.equals(featured)
                ? projectRepository.findByHiddenFalseAndFeaturedTrueOrderBySortOrderAscPushedAtDesc()
                : projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc();

        Stream<Project> stream = projects.stream();
        if (lang != null && !lang.isBlank()) {
            stream = stream.filter(p -> p.getLanguageBytes().containsKey(lang));
        }
        if (limit != null) {
            // Stream.limit rebenta com negativos: ?limit=-1 dava 500 em vez de 400.
            if (limit < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limit nao pode ser negativo");
            }
            stream = stream.limit(limit);
        }

        List<ProjectSummaryDto> dtos = stream.map(p -> ProjectSummaryDto.from(p, locale)).toList();
        Instant syncedAt = projects.stream().map(Project::getSourceSyncedAt).filter(java.util.Objects::nonNull)
                .max(Instant::compareTo).orElse(null);
        return ApiEnvelope.of(dtos, "GITHUB", syncedAt);
    }

    @Transactional(readOnly = true)
    @GetMapping("/api/v1/projects/{slug}")
    public ApiEnvelope<ProjectDetailDto> detail(@PathVariable String slug,
            @RequestParam(required = false) String locale) {
        Project project = projectRepository.findBySlugAndHiddenFalse(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado: " + slug));
        return ApiEnvelope.of(ProjectDetailDto.from(project, locale), "GITHUB", project.getSourceSyncedAt());
    }
}
