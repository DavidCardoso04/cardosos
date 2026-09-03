package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.events.RepoSyncCompletedEvent;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.integrations.github.ContributionCalendarDto;
import com.cardosos.integrations.github.GithubRepoDto;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * As escritas da sincronizacao do GitHub, sem nenhuma chamada externa la dentro.
 *
 * Existe pela mesma razao que o ChatStore. O GithubSyncJob era @Transactional e fazia
 * 2N+2 chamadas HTTP dentro da transacao: a listagem, duas por repositorio (linguagens e
 * README) e o calendario de contribuicoes. Com retry a tres tentativas e backoff
 * exponencial, uma transacao de escrita podia ficar aberta minutos — a segurar uma
 * ligacao do pool, a segurar os bloqueios do markAllNotCurrent, e a impedir o vacuum.
 *
 * Agora o job vai buscar tudo primeiro e so depois chama isto.
 */
@Component
class GithubSyncStore {

    /** O que se foi buscar sobre um repositorio, antes de haver transacao. */
    record DadosDoRepo(GithubRepoDto repo, Map<String, Long> linguagens, String readme) {
    }

    private final IntegrationSnapshotRepository snapshots;
    private final ApplicationEventPublisher events;
    private final ObjectMapper objectMapper;

    GithubSyncStore(IntegrationSnapshotRepository snapshots, ApplicationEventPublisher events,
                    ObjectMapper objectMapper) {
        this.snapshots = snapshots;
        this.events = events;
        this.objectMapper = objectMapper;
    }

    /**
     * @param repositorios os que se atualizam (ativos, com linguagens e README ja lidos)
     * @param conhecidos   todos os identificadores que a listagem devolveu, arquivados
     *                     incluidos — e contra este conjunto que se reconcilia
     */
    @Transactional
    int guardar(List<DadosDoRepo> repositorios, Set<Long> conhecidos, ContributionCalendarDto contribuicoes) {
        List<GithubRepoDto> repos = repositorios.stream().map(DadosDoRepo::repo).toList();
        guardarSnapshot("REPOSITORIES", repos);

        Instant sincronizadoEm = Instant.now();
        for (DadosDoRepo dados : repositorios) {
            GithubRepoDto repo = dados.repo();
            events.publishEvent(new RepoSyncedEvent(
                    repo.id(), slug(repo.name()), repo.name(), repo.description(),
                    repo.homepage(), repo.htmlUrl(), repo.language(), repo.stars(), repo.forks(),
                    repo.pushedAt(), sincronizadoEm, dados.linguagens(), dados.readme(),
                    repo.topics() == null ? List.of() : repo.topics()));
        }

        // Reconciliacao: quem nao vier nesta lista deixou de existir na origem. So se
        // publica com repositorios — uma resposta vazia da API e um dia mau, nao um
        // portfolio vazio, e nao pode apagar o site.
        //
        // Chegar aqui ja garante que a listagem veio completa: o GithubClient rebenta em
        // vez de devolver paginas truncadas, precisamente porque isto apaga.
        if (!conhecidos.isEmpty()) {
            events.publishEvent(new RepoSyncCompletedEvent(Set.copyOf(conhecidos), sincronizadoEm));
        }

        guardarSnapshot("CONTRIBUTIONS", contribuicoes);
        return repos.size();
    }

    /**
     * Guarda o snapshot novo como atual e apaga os anteriores. So o atual e lido (os
     * controladores pedem findFirst...CurrentTrue); os antigos so ocupavam espaco — a
     * listagem de repositorios com READMEs, de 2 em 2 horas, para sempre.
     */
    private void guardarSnapshot(String tipo, Object conteudo) {
        try {
            snapshots.deleteBySourceAndKind(SyncSource.GITHUB.name(), tipo);
            snapshots.save(new IntegrationSnapshot(SyncSource.GITHUB.name(), tipo,
                    objectMapper.writeValueAsString(conteudo)));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao serializar snapshot " + tipo, e);
        }
    }

    private static String slug(String nome) {
        return nome.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }
}
