package com.cardosos.integrations.sync;

import com.cardosos.integrations.github.ContributionCalendarDto;
import com.cardosos.integrations.github.GithubClient;
import com.cardosos.integrations.github.GithubGraphQlClient;
import com.cardosos.integrations.github.GithubRepoDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
        List<GithubRepoDto> proprios = githubClient.listOwnedRepositories().stream()
                .filter(repo -> !repo.fork())
                .toList();

        // Os arquivados nao se atualizam (ficaram congelados no GitHub, e o site ja tem o
        // que tinham), mas continuam a existir: a reconciliacao so pode apagar o que deixou
        // mesmo de vir na listagem. Ate 2026-09-03 eram filtrados antes desse conjunto e
        // arquivar um repositorio apagava o projeto — com destaque, ordem e descricoes.
        List<GithubRepoDto> ativos = proprios.stream().filter(repo -> !repo.archived()).toList();
        Set<Long> conhecidos = proprios.stream().map(GithubRepoDto::id).collect(Collectors.toSet());

        List<GithubSyncStore.DadosDoRepo> dados = new ArrayList<>(ativos.size());
        for (GithubRepoDto repo : ativos) {
            dados.add(new GithubSyncStore.DadosDoRepo(
                    repo,
                    githubClient.listLanguages(repo.fullName()),
                    githubClient.fetchReadmeMarkdown(repo.fullName())));
        }

        ContributionCalendarDto contribuicoes = graphQlClient.fetchContributionCalendar();

        return store.guardar(dados, conhecidos, contribuicoes);
    }
}
