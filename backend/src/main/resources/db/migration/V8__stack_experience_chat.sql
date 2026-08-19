CREATE TABLE portfolio_tech_stack (
    id          UUID PRIMARY KEY,
    name        VARCHAR(64) NOT NULL UNIQUE,
    category    VARCHAR(48) NOT NULL,          -- LANGUAGE | FRAMEWORK | DATABASE | TOOL | CLOUD
    sort_order  INT NOT NULL DEFAULT 0,
    is_visible  BOOLEAN NOT NULL DEFAULT TRUE
);

-- kind inclui INTERNSHIP alem do previsto no Documento Tecnico (WORK | EDUCATION |
-- CERTIFICATION): dois dos registos reais sao estagios, e classifica-los como WORK
-- apagaria contexto que importa a quem le.
CREATE TABLE portfolio_experience (
    id             UUID PRIMARY KEY,
    kind           VARCHAR(24)  NOT NULL,      -- WORK | INTERNSHIP | EDUCATION | CERTIFICATION
    organization   VARCHAR(160) NOT NULL,
    role           VARCHAR(160) NOT NULL,
    location       VARCHAR(120),
    start_date     DATE NOT NULL,
    end_date       DATE,                       -- NULL = atual
    description_pt TEXT,
    description_en TEXT,
    sort_order     INT NOT NULL DEFAULT 0
);
CREATE INDEX idx_experience_start ON portfolio_experience(start_date DESC);

CREATE TABLE chat_conversation (
    id           UUID PRIMARY KEY,
    session_key  VARCHAR(64) NOT NULL UNIQUE,
    locale       VARCHAR(8),
    ip_hash      VARCHAR(64),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE chat_message (
    id                BIGSERIAL PRIMARY KEY,
    conversation_id   UUID NOT NULL REFERENCES chat_conversation(id) ON DELETE CASCADE,
    role              VARCHAR(16) NOT NULL,    -- USER | ASSISTANT
    content           TEXT NOT NULL,
    model             VARCHAR(64),
    prompt_tokens     INT,
    completion_tokens INT,
    latency_ms        INT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_chat_message_conv ON chat_message(conversation_id, created_at);
CREATE INDEX idx_chat_message_created ON chat_message(created_at DESC);
