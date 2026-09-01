package com.cardosos.integrations.events;

import java.time.Instant;
import java.util.Set;

/**
 * Publicado no fim de uma sincronizacao do GitHub, com os identificadores de todos os
 * repositorios que a listagem devolveu. Serve para reconciliar: quem tiver projetos que
 * nao estejam neste conjunto sabe que deixaram de existir na origem.
 *
 * Sem isto a sincronizacao era so insercao e atualizacao, e um repositorio apagado ficava
 * no site para sempre.
 *
 * @param githubIds identificadores vistos nesta passagem — nunca vazio, ver o GithubSyncJob
 * @param syncedAt  instante da sincronizacao a que este conjunto pertence
 */
public record RepoSyncCompletedEvent(Set<Long> githubIds, Instant syncedAt) {
}
