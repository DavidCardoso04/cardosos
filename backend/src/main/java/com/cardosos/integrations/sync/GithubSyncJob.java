package com.cardosos.integrations.sync;

import com.cardosos.integrations.github.ContributionCalendarDto;
import com.cardosos.integrations.github.GithubClient;
import com.cardosos.integrations.github.GithubGraphQlClient;
import com.cardosos.integrations.github.GithubRepoDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Vai buscar tudo ao GitHub e so depois entrega ao GithubSyncStore, que escreve.
 *
 * Sem @Transactional de proposito. Ate 2026-09-01 este metodo era transacional e fazia
 * 2N+2 chamadas HTTP la dentro — a listagem, duas por repositorio, e o calendario. Ver a
 * nota no GithubSyncStore.
 */
@Component
class GithubSyncJob implements SyncJob {

    private final GithubClient githubClient;
    private final GithubGraphQlClient graphQlClient;
    private final GithubSyncStore store;

    GithubSyncJob(GithubClient githubClient, GithubGraphQlClient graphQlClient, GithubSyncStore store) {
        this.githubClient = githubClient;
        this.graphQlClient = graphQlClient;
        this.store = store;
    }

    @Override
    public SyncSource source() {
        return SyncSource.GITHUB;
    }

    @Override
    public int run() {
        List<GithubRepoDto> repos = githubClient.listOwnedRepositories().stream()
                .filter(repo -> !repo.fork() && !repo.archived())
                .toList();

        List<GithubSyncStore.DadosDoRepo> dados = new ArrayList<>(repos.size());
        for (GithubRepoDto repo : repos) {
            dados.add(new GithubSyncStore.DadosDoRepo(
                    repo,
                    githubClient.listLanguages(repo.fullName()),
                    githubClient.fetchReadmeMarkdown(repo.fullName())));
        }

        ContributionCalendarDto contribuicoes = graphQlClient.fetchContributionCalendar();

        return store.guardar(dados, contribuicoes);
    }
}
