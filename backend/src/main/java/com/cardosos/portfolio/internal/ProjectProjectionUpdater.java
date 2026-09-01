package com.cardosos.portfolio.internal;

import com.cardosos.integrations.events.RepoSyncCompletedEvent;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class ProjectProjectionUpdater {

    private static final Logger log = LoggerFactory.getLogger(ProjectProjectionUpdater.class);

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

    /**
     * Reconciliacao: apaga os projetos cujo repositorio deixou de vir na listagem do
     * GitHub. Sem isto um repositorio apagado ficava no site para sempre.
     *
     * Apagar e a escolha do David a 2026-08-27: a base de dados fica sempre igual ao
     * GitHub. O custo esta assumido — os campos editoriais (destaque, ordem, descricoes
     * proprias) vao com a linha e nao voltam se o repositorio reaparecer.
     *
     * Compara-se pelo conjunto de identificadores e nao pela data da ultima sincronizacao:
     * os eventos por repositorio sao assincronos e podem chegar depois deste, e a
     * comparacao por conjunto da o mesmo resultado seja qual for a ordem.
     */
    @ApplicationModuleListener
    void on(RepoSyncCompletedEvent event) {
        if (event.githubIds().isEmpty()) {
            return;
        }

        List<Project> desaparecidos = projectRepository.findAll().stream()
                .filter(p -> p.getGithubId() != null)
                .filter(p -> !event.githubIds().contains(p.getGithubId()))
                .toList();

        if (desaparecidos.isEmpty()) {
            return;
        }

        desaparecidos.forEach(p -> log.info("Projeto {} deixou de existir no GitHub — apagado", p.getSlug()));
        projectRepository.deleteAll(desaparecidos);
    }
}
