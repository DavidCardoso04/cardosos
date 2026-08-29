package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.cardosos.portfolio.web.dto.ProjectEditRequest;
import com.cardosos.portfolio.web.dto.ProjectSummaryDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
class AdminPortfolioController {

    private final ProjectRepository projects;

    AdminPortfolioController(ProjectRepository projects) {
        this.projects = projects;
    }

    /** Inclui os escondidos, ao contrário do endpoint público. */
    @GetMapping("/projects")
    @Transactional(readOnly = true)
    List<ProjectSummaryDto> list() {
        return projects.findAll().stream().map(ProjectSummaryDto::from).toList();
    }

    @PatchMapping("/projects/{slug}")
    @Transactional
    ProjectSummaryDto edit(@PathVariable String slug, @Valid @RequestBody ProjectEditRequest request) {
        Project project = projects.findBySlugAndHiddenFalse(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado: " + slug));
        project.applyEditorial(new ProjectEditorial(request.featured(), null, request.sortOrder(),
                null, request.descriptionPt(), null, null, null));
        return ProjectSummaryDto.from(project);
    }
}
