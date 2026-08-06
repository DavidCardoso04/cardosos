CREATE TABLE portfolio_project (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    github_id         BIGINT UNIQUE,
    slug              VARCHAR(120) NOT NULL UNIQUE,
    name              VARCHAR(160) NOT NULL,
    description       TEXT,
    description_pt    TEXT,
    description_en    TEXT,
    homepage_url      TEXT,
    repo_url          TEXT,
    primary_language  VARCHAR(48),
    stars             INT NOT NULL DEFAULT 0,
    forks             INT NOT NULL DEFAULT 0,
    is_featured       BOOLEAN NOT NULL DEFAULT FALSE,
    is_hidden         BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order        INT,
    pushed_at         TIMESTAMPTZ,
    source_synced_at  TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_project_visible ON portfolio_project(is_hidden, is_featured, sort_order, pushed_at DESC);

CREATE TABLE portfolio_project_language (
    project_id   UUID NOT NULL REFERENCES portfolio_project(id) ON DELETE CASCADE,
    language     VARCHAR(48) NOT NULL,
    bytes        BIGINT NOT NULL,
    PRIMARY KEY (project_id, language)
);

CREATE TABLE integration_snapshot (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source       VARCHAR(32) NOT NULL,
    kind         VARCHAR(64) NOT NULL,
    raw_json     JSONB NOT NULL,
    captured_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    is_current   BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX idx_snapshot_current ON integration_snapshot(source, kind) WHERE is_current;
CREATE INDEX idx_snapshot_history ON integration_snapshot(source, kind, captured_at DESC);

CREATE TABLE integration_sync_log (
    id             BIGSERIAL PRIMARY KEY,
    source         VARCHAR(32) NOT NULL,
    status         VARCHAR(16) NOT NULL,
    trigger_type   VARCHAR(16) NOT NULL,
    items_synced   INT,
    duration_ms    INT,
    error_message  TEXT,
    started_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    finished_at    TIMESTAMPTZ
);
CREATE INDEX idx_sync_log_recent ON integration_sync_log(source, started_at DESC);
