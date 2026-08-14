export type ProjectCategory = "done" | "wip";

export type ProjectEditorial = {
  category: ProjectCategory;
  file: string;
  code: string;
};

// Conteúdo editorial estático, indexado pelo slug que vem da API do GitHub.
// Projetos sem entrada aqui aparecem sem painel de código — nunca inventar
// excertos: o painel mostra código real do repositório ou não mostra nada.
export const PROJECT_EDITORIAL: Record<string, ProjectEditorial> = {
  cardosos: {
    category: "wip",
    file: "web/SystemStatusController.java",
    code: `private SourceStatusDto statusFor(String source) {
    return syncLogRepository
            .findFirstBySourceAndStatusOrderByStartedAtDesc(source, "SUCCESS")
            .map(log -> {
                Duration age = Duration.between(log.getFinishedAt(), Instant.now());
                boolean stale = age.compareTo(EXPECTED_INTERVAL.multipliedBy(2)) > 0;
                return new SourceStatusDto(source, stale ? "stale" : "live", ...);
            })
            .orElseGet(() -> new SourceStatusDto(source, "fault", null, ...));
}`,
  },
};

export function editorialFor(slug: string): ProjectEditorial | null {
  return PROJECT_EDITORIAL[slug] ?? null;
}
