-- Esquema completo do CardosOS.
--
-- Escrito a 2026-09-02 a partir do estado real da base de dados, juntando as vinte
-- migracoes numeradas que existiam ate aqui. Aquelas tinham dois problemas que so se
-- resolviam assim: o estilo mudou a meio do projeto (maiusculas ate a decima quinta,
-- minusculas dali para a frente) e havia uma tabela criada numa e apagada na seguinte.
-- O Flyway guarda a soma de verificacao de cada migracao aplicada, portanto nada disso
-- se podia corrigir sem recomecar.
--
-- REGRAS DAQUI PARA A FRENTE
--   - Nunca editar este ficheiro depois de aplicado. Mudancas vao numa migracao nova.
--   - Esquema aqui, conteudo no V2__conteudo.sql. Uma migracao nao faz as duas coisas.
--   - Minusculas nas palavras-chave, uma tabela por bloco, indices a seguir ao grupo.
--
-- O gen_random_uuid() e nativo desde o PostgreSQL 13; nao e preciso extensao nenhuma.


-- Tudo em UTC. O Hikari ja manda SET TIME ZONE 'UTC' em cada ligacao, mas isto apanha
-- tambem quem entre por psql ou por outra ferramenta. Escrito com current_database()
-- e nao com o nome fixo, que obrigava a base a chamar-se sempre "cardosos".
do $$
begin
    execute format('alter database %I set timezone to ''UTC''', current_database());
end
$$;


-- ---------------------------------------------------------------------------
-- auth - um so utilizador, o administrador
-- ---------------------------------------------------------------------------

create table auth_admin_user (
    id              uuid primary key,
    email           varchar(255) not null unique,
    password_hash   varchar(255) not null,
    role            varchar(32)  not null default 'ADMIN',
    created_at      timestamptz  not null default now(),
    last_login_at   timestamptz
);

-- Opacos e guardados em hash: o token que sai para o cliente nunca fica em claro.
create table auth_refresh_token (
    id          uuid primary key,
    user_id     uuid         not null references auth_admin_user(id) on delete cascade,
    token_hash  varchar(255) not null unique,
    expires_at  timestamptz  not null,
    revoked_at  timestamptz,
    created_at  timestamptz  not null default now()
);

-- Parcial: so os que ainda valem. Os revogados ficam para auditoria e nao se procuram.
create index idx_refresh_token_user on auth_refresh_token (user_id) where revoked_at is null;


-- ---------------------------------------------------------------------------
-- portfolio - o que o site mostra
-- ---------------------------------------------------------------------------

-- Uma linha so, garantida pelo check: o site tem um dono.
create table portfolio_profile (
    id                    smallint primary key default 1 check (id = 1),
    owner_name            varchar(120) not null,
    role_pt               varchar(160) not null,
    role_en               varchar(160) not null,
    hero_line_pt          text         not null,
    hero_line_en          text         not null,
    bio_pt                text         not null,
    bio_en                text         not null,
    about_lead_pt         text         not null,
    about_lead_en         text         not null,
    base_pt               varchar(120) not null,
    base_en               varchar(120) not null,
    availability_pt       varchar(160) not null,
    availability_en       varchar(160) not null,
    languages_pt          varchar(160) not null,
    languages_en          varchar(160) not null,
    photo_caption_pt      varchar(160) not null,
    photo_caption_en      varchar(160) not null,
    photo_alt_pt          varchar(200) not null,
    photo_alt_en          varchar(200) not null,
    github_url            text         not null,
    linkedin_url          text         not null,
    site_name             varchar(80),
    site_url              text,
    meta_title_pt         varchar(200),
    meta_title_en         varchar(200),
    meta_description_pt   text,
    meta_description_en   text,
    updated_at            timestamptz  not null default now()
);

-- Percurso: trabalho, estagios, formacao e certificacoes, distinguidos por kind.
create table portfolio_experience (
    id                uuid primary key,
    kind              varchar(24)  not null,
    organization      varchar(160) not null,
    organization_url  text,
    role              varchar(160) not null,
    location          varchar(120),
    start_date        date         not null,
    end_date          date,
    description_pt    text,
    description_en    text,
    technologies      varchar(300),
    credential_id     varchar(120),
    credential_url    text,
    expires_at        date,
    sort_order        integer      not null default 0
);

create index idx_experience_start on portfolio_experience (start_date desc);

-- As colunas de origem externa vem do GitHub; as editoriais escrevem-se no painel.
-- Uma coluna e de uma ou de outra, nunca das duas (Documento Tecnico, 644).
create table portfolio_project (
    id                 uuid primary key default gen_random_uuid(),
    github_id          bigint unique,
    slug               varchar(120) not null unique,
    name               varchar(160) not null,
    description        text,
    homepage_url       text,
    repo_url           text,
    primary_language   varchar(48),
    stars              integer      not null default 0,
    forks              integer      not null default 0,
    pushed_at          timestamptz,
    source_synced_at   timestamptz,
    readme_markdown    text,
    topics             text,
    -- editoriais
    description_pt     text,
    description_en     text,
    is_featured        boolean      not null default false,
    is_hidden          boolean      not null default false,
    sort_order         integer,
    status             varchar(16),
    code_file          varchar(200),
    code_snippet       text,
    created_at         timestamptz  not null default now(),
    updated_at         timestamptz  not null default now()
);

-- Cobre a consulta da listagem publica: esconde, destaca, ordena.
create index idx_project_visible on portfolio_project (is_hidden, is_featured, sort_order, pushed_at desc);

create table portfolio_project_language (
    project_id  uuid        not null references portfolio_project(id) on delete cascade,
    language    varchar(48) not null,
    bytes       bigint      not null,
    primary key (project_id, language)
);

-- Editorial e nao derivada do GitHub: o que se domina nao e o que tem mais linhas.
create table portfolio_tech_stack (
    id           uuid primary key,
    name         varchar(64) not null unique,
    category     varchar(48) not null,
    sort_order   integer     not null default 0,
    is_visible   boolean     not null default true,
    is_featured  boolean     not null default false
);


-- ---------------------------------------------------------------------------
-- integrations - GitHub e WakaTime
-- ---------------------------------------------------------------------------

-- A resposta crua, tal como veio. O is_current marca a que o site le.
create table integration_snapshot (
    id           uuid primary key default gen_random_uuid(),
    source       varchar(32) not null,
    kind         varchar(64) not null,
    raw_json     jsonb       not null,
    captured_at  timestamptz not null default now(),
    is_current   boolean     not null default true
);

-- Unico e parcial: garante que ha no maximo um snapshot atual por fonte e tipo.
create unique index idx_snapshot_current on integration_snapshot (source, kind) where is_current;
create index idx_snapshot_history on integration_snapshot (source, kind, captured_at desc);

-- Historico proprio: o plano gratuito da WakaTime so devolve 14 dias (709).
create table integration_metric (
    id            uuid primary key default gen_random_uuid(),
    source        varchar(32)   not null,
    metric_key    varchar(64)   not null,
    metric_value  numeric(14,2) not null,
    unit          varchar(16)   not null,
    captured_for  date          not null,
    captured_at   timestamptz   not null default now(),
    unique (source, metric_key, captured_for)
);

create index idx_metric_source_date on integration_metric (source, captured_for desc);

-- O relogio do SyncScheduler e o que o painel mostra em "sincronizado ha N min".
create table integration_sync_log (
    id             bigserial primary key,
    source         varchar(32) not null,
    status         varchar(16) not null,
    trigger_type   varchar(16) not null,
    items_synced   integer,
    duration_ms    integer,
    error_message  text,
    started_at     timestamptz not null default now(),
    finished_at    timestamptz
);

create index idx_sync_log_recent on integration_sync_log (source, started_at desc);


-- ---------------------------------------------------------------------------
-- chat - o assistente
-- ---------------------------------------------------------------------------

create table chat_conversation (
    id            uuid primary key,
    session_key   varchar(64) not null unique,
    locale        varchar(8),
    ip_hash       varchar(64),
    created_at    timestamptz not null default now(),
    last_seen_at  timestamptz not null default now()
);

create table chat_message (
    id                 bigserial primary key,
    conversation_id    uuid        not null references chat_conversation(id) on delete cascade,
    role               varchar(16) not null,
    content            text        not null,
    model              varchar(64),
    prompt_tokens      integer,
    completion_tokens  integer,
    latency_ms         integer,
    created_at         timestamptz not null default now()
);

create index idx_chat_message_conv on chat_message (conversation_id, created_at);
-- Serve a contagem do teto diario, que filtra por created_at.
create index idx_chat_message_created on chat_message (created_at desc);


-- ---------------------------------------------------------------------------
-- contact - o formulario
-- ---------------------------------------------------------------------------

-- O ip_hash e SHA-256(app.ip-salt + ip); o IP nunca fica em claro.
create table contact_message (
    id            uuid primary key,
    name          varchar(120) not null,
    email         varchar(255) not null,
    subject       varchar(200),
    message       text         not null,
    ip_hash       varchar(64),
    user_agent    varchar(400),
    submitted_at  timestamptz  not null default now(),
    notified_at   timestamptz,
    read_at       timestamptz
);

create index idx_contact_message_recent on contact_message (submitted_at desc);
create index idx_contact_message_unread on contact_message (submitted_at desc) where read_at is null;


-- ---------------------------------------------------------------------------
-- shared - contagem de rate limit
-- ---------------------------------------------------------------------------

-- Na base de dados e nao em memoria: com duas instancias, um contador em memoria dava
-- o dobro do limite a quem abusasse. A chave primaria composta e o que torna o
-- insert-on-conflict atomico.
create table rate_limit_hit (
    bucket_key    varchar(160) not null,
    window_start  timestamptz  not null,
    hits          integer      not null default 0,
    primary key (bucket_key, window_start)
);

-- Serve a limpeza horaria das janelas passadas.
create index idx_rate_limit_window on rate_limit_hit (window_start);


-- ---------------------------------------------------------------------------
-- Spring Modulith - eventos por entregar
-- ---------------------------------------------------------------------------

-- Gerida pelo Modulith, nao por nos. Guarda os eventos publicados ate o ouvinte os
-- completar, para uma falha de envio de email nao os perder.
create table event_publication (
    id                      uuid primary key,
    listener_id             varchar(255)   not null,
    event_type              varchar(255)   not null,
    serialized_event        text           not null,
    publication_date        timestamptz(6) not null,
    completion_date         timestamptz(6),
    last_resubmission_date  timestamptz(6),
    completion_attempts     integer        not null,
    status                  varchar(255),
    constraint event_publication_status_check
        check (status in ('PUBLISHED', 'PROCESSING', 'COMPLETED', 'FAILED', 'RESUBMITTED'))
);
