-- Estado, e o painel de codigo que vivia num ficheiro estatico do front-end
-- (frontend/src/lib/data/projectEditorial.ts, apagado no mesmo trabalho).
alter table portfolio_project
    add column status       varchar(16),
    add column code_file    varchar(200),
    add column code_snippet text;

-- Nulo de proposito nos outros: "sem estado" e a verdade, e o site nao mostra selo.
-- So o cardosos tinha estado escrito no ficheiro estatico, como "wip".
update portfolio_project
set status       = 'IN_PROGRESS',
    code_file    = 'web/SystemStatusController.java',
    code_snippet = $codigo$private SourceStatusDto statusFor(String source) {
    return syncLogRepository
            .findFirstBySourceAndStatusOrderByStartedAtDesc(source, "SUCCESS")
            .map(log -> {
                Duration age = Duration.between(log.getFinishedAt(), Instant.now());
                boolean stale = age.compareTo(EXPECTED_INTERVAL.multipliedBy(2)) > 0;
                return new SourceStatusDto(source, stale ? "stale" : "live", ...);
            })
            .orElseGet(() -> new SourceStatusDto(source, "fault", null, ...));
}$codigo$
where slug = 'cardosos';
