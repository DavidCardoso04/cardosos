package com.cardosos.portfolio.internal;

import com.cardosos.integrations.events.RepoSyncCompletedEvent;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.portfolio.PortfolioChangedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Projecao dos repositorios do GitHub em projetos do portfolio.
 *
 * Os listeners sao @EventListener sincronos, e nao @ApplicationModuleListener, de
 * proposito (2026-09-03). Com o listener assincrono a sincronizacao dava-se por
 * terminada e revalidava o front-end ANTES de a projecao estar escrita: o Next ia buscar
 * os projetos, recebia os antigos e voltava a guarda-los em cache mais 5 minutos —
 * exatamente o que a revalidacao existe para evitar.
 *
 * Sincrono, a projecao corre dentro da transacao do GithubSyncStore: snapshot e projetos
 * ficam guardados juntos ou nenhum fica. Perde-se a fila persistente do Modulith, mas
 * para isto ela nao acrescentava nada — a proxima sincronizacao refaz tudo na mesma.
 * Tambem deixa de guardar o README de cada repositorio na tabela event_publication a
 * cada passagem.
 */
@Component
class ProjectProjectionUpdater {

    private static final Logger log = LoggerFactory.getLogger(ProjectProjectionUpdater.class);

    private final ProjectRepository projectRepository;
    private final ApplicationEventPublisher events;

    ProjectProjectionUpdater(ProjectRepository projectRepository, ApplicationEventPublisher events) {
        this.projectRepository = projectRepository;
        this.events = events;
    }

    @EventListener
    void on(RepoSyncedEvent event) {
        Project project = projectRepository.findByGithubId(event.githubId())
                .orElseGet(() -> new Project(event.githubId(), slugLivre(event.slug())));

        project.applySyncSnapshot(event.name(), event.description(), event.homepageUrl(), event.repoUrl(),
                event.primaryLanguage(), event.stars(), event.forks(), event.pushedAt(), event.syncedAt(),
                event.languageBytes(), event.readmeMarkdown(), String.join(",", event.topics()));

        projectRepository.save(project);
        events.publishEvent(new PortfolioChangedEvent());
    }

    /**
     * O slug e unico na tabela, e vem do nome do repositorio com tudo o que nao e letra ou
     * algarismo trocado por hifen: "my-repo" e "my_repo" davam o mesmo. O segundo a chegar
     * rebentava na constraint e levava a sincronizacao inteira com ele. Um sufixo numerico
     * resolve; so se aplica a projetos novos — um slug existente nunca muda, porque e URL.
     */
    private String slugLivre(String base) {
        String candidato = base;
        for (int n = 2; projectRepository.existsBySlug(candidato); n++) {
            candidato = base + "-" + n;
        }
        return candidato;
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
     * a comparacao por conjunto da o mesmo resultado seja qual for a ordem dos eventos.
     */
    @EventListener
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
        events.publishEvent(new PortfolioChangedEvent());
    }
}
