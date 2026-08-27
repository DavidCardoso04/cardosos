package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.events.RepoSyncCompletedEvent;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.integrations.github.GithubClient;
import com.cardosos.integrations.github.GithubGraphQlClient;
import com.cardosos.integrations.github.GithubRepoDto;
import tools.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Component
class GithubSyncJob implements SyncJob {

    private final GithubClient githubClient;
    private final GithubGraphQlClient graphQlClient;
    private final IntegrationSnapshotRepository snapshotRepository;
    private final ApplicationEventPublisher events;
    private final ObjectMapper objectMapper;

    GithubSyncJob(GithubClient githubClient, GithubGraphQlClient graphQlClient,
                  IntegrationSnapshotRepository snapshotRepository,
                  ApplicationEventPublisher events, ObjectMapper objectMapper) {
        this.githubClient = githubClient;
        this.graphQlClient = graphQlClient;
        this.snapshotRepository = snapshotRepository;
        this.events = events;
        this.objectMapper = objectMapper;
    }

    @Override
    public SyncSource source() {
        return SyncSource.GITHUB;
    }

    @Override
    @Transactional
    public int run() {
        List<GithubRepoDto> repos = githubClient.listOwnedRepositories().stream()
                .filter(repo -> !repo.fork() && !repo.archived())
                .toList();

        storeSnapshot("REPOSITORIES", repos);

        Instant syncedAt = Instant.now();
        for (GithubRepoDto repo : repos) {
            Map<String, Long> languages = githubClient.listLanguages(repo.fullName());
            String readme = githubClient.fetchReadmeMarkdown(repo.fullName());
            List<String> topics = repo.topics() == null ? List.of() : repo.topics();
            events.publishEvent(new RepoSyncedEvent(
                    repo.id(), slugify(repo.name()), repo.name(), repo.description(),
                    repo.homepage(), repo.htmlUrl(), repo.language(), repo.stars(), repo.forks(),
                    repo.pushedAt(), syncedAt, languages, readme, topics));
        }

        // Reconciliacao: quem nao vier nesta lista deixou de existir na origem. So se
        // publica com repositorios — uma resposta vazia da API e um dia mau, nao um
        // portfolio vazio, e nao pode apagar o site.
        if (!repos.isEmpty()) {
            events.publishEvent(new RepoSyncCompletedEvent(
                    repos.stream().map(GithubRepoDto::id).collect(Collectors.toSet()), syncedAt));
        }

        storeSnapshot("CONTRIBUTIONS", graphQlClient.fetchContributionCalendar());

        return repos.size();
    }

    private void storeSnapshot(String kind, Object payload) {
        try {
            snapshotRepository.markAllNotCurrent(source().name(), kind);
            snapshotRepository.save(new IntegrationSnapshot(source().name(), kind,
                    objectMapper.writeValueAsString(payload)));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao serializar snapshot " + kind, e);
        }
    }

    private static String slugify(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }
}
