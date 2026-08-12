package com.cardosos.portfolio.internal;

import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class ProjectProjectionUpdater {

    private final ProjectRepository projectRepository;

    ProjectProjectionUpdater(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @ApplicationModuleListener
    void on(RepoSyncedEvent event) {
        Project project = projectRepository.findByGithubId(event.githubId())
                .orElseGet(() -> new Project(event.githubId(), event.slug()));

        project.applySyncSnapshot(event.name(), event.description(), event.homepageUrl(), event.repoUrl(),
                event.primaryLanguage(), event.stars(), event.forks(), event.pushedAt(), event.syncedAt(),
                event.languageBytes(), event.readmeMarkdown(), String.join(",", event.topics()));

        projectRepository.save(project);
    }
}
