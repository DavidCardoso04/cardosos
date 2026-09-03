package com.cardosos.portfolio.web;

import com.cardosos.portfolio.PortfolioChangedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.cardosos.portfolio.web.dto.ProjectAdminDto;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
class AdminPortfolioController {

    private final ProjectRepository projects;
    private final ApplicationEventPublisher events;

    AdminPortfolioController(ProjectRepository projects, ApplicationEventPublisher events) {
        this.projects = projects;
        this.events = events;
    }

    /** Inclui os escondidos, ao contrário do endpoint público. */
    @GetMapping("/projects")
    @Transactional(readOnly = true)
    List<ProjectAdminDto> list() {
        return projects.findAll().stream()
                .sorted(Comparator.comparing(Project::getPushedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(ProjectAdminDto::from)
                .toList();
    }

    @PatchMapping("/projects/{slug}")
    @Transactional
    ProjectAdminDto edit(@PathVariable String slug, @Valid @RequestBody ProjectEditorial edicao) {
        // findBySlug e nao findBySlugAndHiddenFalse: um projeto escondido tem de continuar
        // editavel, senao esconde-lo era uma viagem so de ida.
        Project project = projects.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado: " + slug));
        project.applyEditorial(edicao);
        events.publishEvent(new PortfolioChangedEvent());
        return ProjectAdminDto.from(project);
    }
}
