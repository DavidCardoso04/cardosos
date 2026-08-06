# CardosOS — Semana 2: GitHub — Plano de Implementação

> **Para workers agênticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:subagent-driven-development (recomendado) ou superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`) para acompanhamento.

**Objetivo:** Sincronizar projetos reais do GitHub para `portfolio_project` via um pipeline orientado a eventos (GithubClient → SyncOrchestrator → snapshot + `RepoSyncedEvent` → projeção no módulo `portfolio`), e expor `GET /api/v1/projects`, `GET /api/v1/projects/{slug}` e `GET /api/v1/stats/github`.

**Arquitetura:** `integrations` nunca depende de `portfolio` — comunica exclusivamente por `RepoSyncedEvent` (`@ApplicationModuleListener`), exatamente como o Documento Técnico §3.3 exige. `integrations` é dono da mecânica de sincronização (`GithubClient`, `SyncOrchestrator`, `integration_snapshot`, `integration_sync_log`); `portfolio` é dono da projeção consultável (`portfolio_project`) e nunca chama a API do GitHub diretamente.

**Tech Stack:** `RestClient` (síncrono, já em `spring-boot-starter-web`), Jackson para parsing REST e GraphQL, JPA/Hibernate com `ddl-auto: validate` + Flyway, WireMock para testes de cliente HTTP, Testcontainers para testes de integração com Postgres real.

## Nota de âmbito

O Documento Técnico agenda Resilience4j (circuit breaker, retry, ETags) para a **Semana 6 — Robustez**, não esta semana. Esta semana implementa o caminho feliz de sincronização de forma correta e testável; resiliência a falhas de rede entra depois, sem alterar a forma dos dados já desenhada aqui.

O critério de "pronto" desta semana (Documento Técnico §12): **"Um repo novo no GitHub aparece no site após a sincronização, sem intervenção."**

## Restrições globais

- `integrations` → `portfolio`: **proibido** import direto. Só `RepoSyncedEvent`. Verificado por `ModularityTests` (Semana 1).
- Sobreposição editorial (Documento Técnico §6.2): `is_featured`, `is_hidden`, `sort_order`, `description_pt`, `description_en` **nunca** são escritos pela sincronização — só pelo painel admin (Semana 4). O `SyncJob`/projeção só toca nos campos de origem externa.
- Idempotência: sincronizar duas vezes seguidas produz o mesmo estado (upsert por `github_id`).
- Migrações continuam a numeração da Semana 1: **V3** em diante (V1/V2 já usados por timezone e `event_publication`). V4 é usada nesta semana para alargar `event_publication.serialized_event` (Tarefa 6) — a Semana 3 continua a partir de V5.
- Envelope de resposta `{ data, meta: { source, syncedAt, isStale } }` em todas as leituras públicas (Documento Técnico §8.2). `isStale` fica fixo a `false` esta semana — o cálculo real (2× o intervalo esperado) é trabalho de robustez, agendado para a Semana 6; documentado aqui como decisão deliberada, não esquecimento.
- Erros no formato RFC 7807 (`application/problem+json`) — ativar via `spring.mvc.problemdetails.enabled: true`.
- Segredos (`GITHUB_TOKEN`, `GITHUB_USERNAME`) só em `.env` local — nunca em `application.yml` nem no repositório.
- **Jackson 3, não Jackson 2** (confirmado na Tarefa 5): Spring Boot 4 usa `tools.jackson.core`/`tools.jackson.databind` por omissão, não `com.fasterxml.jackson.core`/`com.fasterxml.jackson.databind`. Qualquer `ObjectMapper` usado no código deste plano importa de `tools.jackson.databind.ObjectMapper`. As anotações (`@JsonProperty`, `@JsonIgnoreProperties`) **mantêm-se** em `com.fasterxml.jackson.annotation` — só `core`/`databind` mudaram de groupId. `spring-boot-starter-jackson` tem de estar nas dependências principais (não só transitivo via `spring-modulith-events-jackson`) para isto ser garantido em qualquer contexto de teste, incluindo fatiados.
- Testes que injetam `PublishedEvents` (spring-modulith-test) precisam de `@ExtendWith(PublishedEventsExtension.class)` explícito quando a classe usa `@SpringBootTest` em vez de `@ApplicationModuleTest` — o `ParameterResolver` não vem automático com `@SpringBootTest` sozinho.
- `@MockBean` foi removido no Spring Boot 4 (estava deprecated desde o 3.4). Usa `@MockitoBean` de `org.springframework.test.context.bean.override.mockito.MockitoBean` em qualquer teste fatiado (`@WebMvcTest`, etc.) que precise de mockar um bean.

---

## Estrutura de ficheiros

```
backend/src/main/java/com/cardosos/
├── shared/
│   └── web/ApiEnvelope.java
├── integrations/
│   ├── events/RepoSyncedEvent.java
│   ├── domain/IntegrationSnapshot.java, IntegrationSnapshotRepository.java
│   │           IntegrationSyncLog.java, IntegrationSyncLogRepository.java
│   ├── github/
│   │   ├── GithubClient.java
│   │   ├── GithubRepoDto.java
│   │   ├── GithubGraphQlClient.java
│   │   └── ContributionCalendarDto.java, ContributionWeekDto.java, ContributionDayDto.java
│   ├── sync/
│   │   ├── SyncSource.java, TriggerType.java (enums)
│   │   ├── SyncJob.java (interface)
│   │   ├── GithubSyncJob.java
│   │   ├── SyncOrchestrator.java
│   │   └── SyncScheduler.java
│   └── web/StatsController.java
└── portfolio/
    ├── domain/Project.java, ProjectRepository.java
    ├── internal/ProjectProjectionUpdater.java
    └── web/ProjectController.java, dto/ProjectSummaryDto.java, ProjectDetailDto.java, LanguageShareDto.java

backend/src/main/resources/db/migration/
└── V3__portfolio_and_integrations_tables.sql

backend/src/test/java/com/cardosos/
├── integrations/github/GithubClientTest.java, GithubGraphQlClientTest.java
├── integrations/sync/GithubSyncJobIntegrationTest.java
├── portfolio/internal/ProjectProjectionUpdaterTest.java
├── portfolio/web/ProjectControllerTest.java
└── integrations/live/GithubLiveSyncSmokeTest.java
```

---

### Tarefa 1: Schema — `portfolio_project`, `portfolio_project_language`, `integration_snapshot`, `integration_sync_log`

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V3__portfolio_and_integrations_tables.sql`
- Modificar: `backend/src/test/java/com/cardosos/CardosOsApplicationTests.java` (adicionar asserção de tabela)

**Interfaces:**
- Produz: schema base para as Tarefas 2+. `integration_metric` e `integration_oauth_token` (Spotify/Strava/WakaTime) ficam fora — YAGNI, chegam quando esses módulos existirem.

- [ ] **Passo 1: Escrever a migração**

`backend/src/main/resources/db/migration/V3__portfolio_and_integrations_tables.sql`:

```sql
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
```

Nota: `readme_html` e `topics` de `portfolio_project` (Documento Técnico §6.1) ficam fora por agora — só são usados na página de detalhe com README renderizado, que é Semana 3. Adicionam-se numa migração própria nessa altura, sem quebrar nada do que esta semana constrói.

- [ ] **Passo 2: Correr e confirmar**

```bash
cd backend
./mvnw test -Dtest=CardosOsApplicationTests
```

Esperado: `BUILD SUCCESS` — o teste da Semana 1 já valida que o Flyway corre todas as migrações sem erro; não precisa de mudar para isto passar, serve de confirmação rápida.

- [ ] **Passo 3: Commit**

```bash
git add backend/src/main/resources/db/migration/V3__portfolio_and_integrations_tables.sql
git commit -m "feat: schema de portfolio_project e integration_snapshot/sync_log"
```

---

### Tarefa 2: Entidades JPA e repositórios

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/Project.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/ProjectRepository.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/domain/IntegrationSnapshot.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/domain/IntegrationSnapshotRepository.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/domain/IntegrationSyncLog.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/domain/IntegrationSyncLogRepository.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/domain/ProjectRepositoryTest.java`

**Interfaces:**
- Consome: schema da Tarefa 1.
- Produz: `Project(long githubId, String slug)` construtor + `applySyncSnapshot(...)` (usado pela Tarefa 6); `ProjectRepository.findByGithubId/findBySlugAndHiddenFalse/findByHiddenFalse...` (usados pelas Tarefas 6 e 7); `IntegrationSnapshotRepository.findFirstBySourceAndKindAndCurrentTrue` + `markAllNotCurrent` (usados pelas Tarefas 5 e 9); `IntegrationSyncLogRepository` (usado pela Tarefa 5).

- [ ] **Passo 1: Escrever o teste do repositório (vai falhar — `Project` não existe)**

`backend/src/test/java/com/cardosos/portfolio/domain/ProjectRepositoryTest.java`:

```java
package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProjectRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ProjectRepository projectRepository;

    @Test
    void savesAndFindsByGithubId() {
        Project project = new Project(123L, "cardosos");
        project.applySyncSnapshot("CardosOS", "Portfólio auto-alimentado", null,
                "https://github.com/davidcardoso/cardosos", "Java", 12, 3,
                Instant.parse("2026-08-01T21:14:03Z"), Instant.now(),
                Map.of("Java", 6000L, "TypeScript", 3000L));
        projectRepository.save(project);

        Optional<Project> found = projectRepository.findByGithubId(123L);

        assertThat(found).isPresent();
        assertThat(found.get().getSlug()).isEqualTo("cardosos");
        assertThat(found.get().getLanguageBytes()).containsEntry("Java", 6000L);
    }

    @Test
    void neverOverwritesEditorialFieldsViaApplySyncSnapshot() {
        Project project = new Project(456L, "algo");
        project.markFeatured(true);

        project.applySyncSnapshot("Algo", "nova descrição da API", null, "https://github.com/x/algo",
                "Go", 1, 0, Instant.now(), Instant.now(), Map.of());

        assertThat(project.isFeatured()).isTrue();
    }
}
```

Nota (Spring Boot 4): `@DataJpaTest` também foi modularizado — mudou de `org.springframework.boot.test.autoconfigure.orm.jpa` para `org.springframework.boot.data.jpa.test.autoconfigure`, e `@AutoConfigureTestDatabase` foi parar a `org.springframework.boot.jdbc.test.autoconfigure` (pacote diferente do `@DataJpaTest`, não é o mesmo módulo). Precisa de mais uma dependência de teste no `pom.xml`, a seguir a `spring-boot-starter-webmvc-test`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa-test</artifactId>
    <scope>test</scope>
</dependency>
```

- [ ] **Passo 2: Confirmar Docker Desktop a correr, depois correr o teste (deve falhar)**

```bash
docker ps
cd backend
./mvnw test -Dtest=ProjectRepositoryTest
```

Esperado: `FAIL` (erro de compilação — `Project` e `ProjectRepository` ainda não existem).

- [ ] **Passo 3: Criar `Project`**

`backend/src/main/java/com/cardosos/portfolio/domain/Project.java`:

```java
package com.cardosos.portfolio.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "portfolio_project")
public class Project {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "github_id", unique = true)
    private Long githubId;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "description_pt", columnDefinition = "text")
    private String descriptionPt;

    @Column(name = "description_en", columnDefinition = "text")
    private String descriptionEn;

    @Column(name = "homepage_url", columnDefinition = "text")
    private String homepageUrl;

    @Column(name = "repo_url", columnDefinition = "text")
    private String repoUrl;

    @Column(name = "primary_language", length = 48)
    private String primaryLanguage;

    @Column(nullable = false)
    private int stars;

    @Column(nullable = false)
    private int forks;

    @Column(name = "is_featured", nullable = false)
    private boolean featured;

    @Column(name = "is_hidden", nullable = false)
    private boolean hidden;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "pushed_at")
    private Instant pushedAt;

    @Column(name = "source_synced_at")
    private Instant sourceSyncedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ElementCollection
    @CollectionTable(name = "portfolio_project_language", joinColumns = @JoinColumn(name = "project_id"))
    @MapKeyColumn(name = "language")
    @Column(name = "bytes", nullable = false)
    private Map<String, Long> languageBytes = new LinkedHashMap<>();

    protected Project() {
        // JPA
    }

    public Project(long githubId, String slug) {
        this.githubId = githubId;
        this.slug = slug;
        this.name = slug;
        this.featured = false;
        this.hidden = false;
    }

    /** Atualiza só os campos de origem externa — nunca os editoriais (is_featured, is_hidden, sort_order, description_pt/en). */
    public void applySyncSnapshot(String name, String description, String homepageUrl, String repoUrl,
                                   String primaryLanguage, int stars, int forks, Instant pushedAt,
                                   Instant sourceSyncedAt, Map<String, Long> languageBytes) {
        this.name = name;
        this.description = description;
        this.homepageUrl = homepageUrl;
        this.repoUrl = repoUrl;
        this.primaryLanguage = primaryLanguage;
        this.stars = stars;
        this.forks = forks;
        this.pushedAt = pushedAt;
        this.sourceSyncedAt = sourceSyncedAt;
        this.languageBytes.clear();
        this.languageBytes.putAll(languageBytes);
    }

    public void markFeatured(boolean featured) {
        this.featured = featured;
    }

    public UUID getId() { return id; }
    public Long getGithubId() { return githubId; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getDescriptionPt() { return descriptionPt; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getHomepageUrl() { return homepageUrl; }
    public String getRepoUrl() { return repoUrl; }
    public String getPrimaryLanguage() { return primaryLanguage; }
    public int getStars() { return stars; }
    public int getForks() { return forks; }
    public boolean isFeatured() { return featured; }
    public boolean isHidden() { return hidden; }
    public Integer getSortOrder() { return sortOrder; }
    public Instant getPushedAt() { return pushedAt; }
    public Instant getSourceSyncedAt() { return sourceSyncedAt; }
    public Map<String, Long> getLanguageBytes() { return languageBytes; }
}
```

- [ ] **Passo 4: Criar `ProjectRepository`**

`backend/src/main/java/com/cardosos/portfolio/domain/ProjectRepository.java`:

```java
package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Optional<Project> findByGithubId(long githubId);

    Optional<Project> findBySlugAndHiddenFalse(String slug);

    List<Project> findByHiddenFalseOrderBySortOrderAscPushedAtDesc();

    List<Project> findByHiddenFalseAndFeaturedTrueOrderBySortOrderAscPushedAtDesc();
}
```

- [ ] **Passo 5: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=ProjectRepositoryTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 6: Criar `IntegrationSnapshot` + repositório**

`backend/src/main/java/com/cardosos/integrations/domain/IntegrationSnapshot.java`:

```java
package com.cardosos.integrations.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "integration_snapshot")
public class IntegrationSnapshot {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(nullable = false, length = 64)
    private String kind;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_json", nullable = false, columnDefinition = "jsonb")
    private String rawJson;

    @CreationTimestamp
    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @Column(name = "is_current", nullable = false)
    private boolean current;

    protected IntegrationSnapshot() {
        // JPA
    }

    public IntegrationSnapshot(String source, String kind, String rawJson) {
        this.source = source;
        this.kind = kind;
        this.rawJson = rawJson;
        this.current = true;
    }

    public UUID getId() { return id; }
    public String getSource() { return source; }
    public String getKind() { return kind; }
    public String getRawJson() { return rawJson; }
    public Instant getCapturedAt() { return capturedAt; }
    public boolean isCurrent() { return current; }
}
```

`backend/src/main/java/com/cardosos/integrations/domain/IntegrationSnapshotRepository.java`:

```java
package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface IntegrationSnapshotRepository extends JpaRepository<IntegrationSnapshot, UUID> {

    Optional<IntegrationSnapshot> findFirstBySourceAndKindAndCurrentTrue(String source, String kind);

    @Modifying
    @Query("update IntegrationSnapshot s set s.current = false where s.source = :source and s.kind = :kind and s.current = true")
    void markAllNotCurrent(String source, String kind);
}
```

- [ ] **Passo 7: Criar `IntegrationSyncLog` + repositório**

`backend/src/main/java/com/cardosos/integrations/domain/IntegrationSyncLog.java`:

```java
package com.cardosos.integrations.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "integration_sync_log")
public class IntegrationSyncLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(name = "trigger_type", nullable = false, length = 16)
    private String triggerType;

    @Column(name = "items_synced")
    private Integer itemsSynced;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    protected IntegrationSyncLog() {
        // JPA
    }

    public IntegrationSyncLog(String source, String triggerType) {
        this.source = source;
        this.triggerType = triggerType;
        this.status = "RUNNING";
        this.startedAt = Instant.now();
    }

    public void markSuccess(int itemsSynced, long durationMs) {
        this.status = "SUCCESS";
        this.itemsSynced = itemsSynced;
        this.durationMs = (int) durationMs;
        this.finishedAt = Instant.now();
    }

    public void markFailed(String errorMessage, long durationMs) {
        this.status = "FAILED";
        this.errorMessage = errorMessage;
        this.durationMs = (int) durationMs;
        this.finishedAt = Instant.now();
    }

    public String getStatus() { return status; }
    public String getSource() { return source; }
    public Instant getStartedAt() { return startedAt; }
}
```

`GenerationType.IDENTITY` explícito é necessário aqui — sem ele, o Hibernate usa `AUTO`, que para `Long` no dialeto Postgres tenta uma `SEQUENCE` chamada por convenção `integration_sync_log_seq`. Essa sequence não existe: a coluna é `BIGSERIAL`, e o Postgres cria a sua própria sequence com o nome `integration_sync_log_id_seq` (convenção do Postgres, não do Hibernate). `ddl-auto: validate` falha a arrancar com `missing sequence [integration_sync_log_seq]`. `IDENTITY` faz o Hibernate confiar no `DEFAULT` da coluna em vez de gerir a sua própria sequence.

`backend/src/main/java/com/cardosos/integrations/domain/IntegrationSyncLogRepository.java`:

```java
package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntegrationSyncLogRepository extends JpaRepository<IntegrationSyncLog, Long> {

    Optional<IntegrationSyncLog> findFirstBySourceAndStatusOrderByStartedAtDesc(String source, String status);
}
```

- [ ] **Passo 8: Commit**

```bash
git add backend/src/main/java/com/cardosos/portfolio/domain backend/src/main/java/com/cardosos/integrations/domain backend/src/test/java/com/cardosos/portfolio/domain
git commit -m "feat: entidades JPA Project, IntegrationSnapshot e IntegrationSyncLog"
```

---

### Tarefa 3: `RepoSyncedEvent` e `ApiEnvelope`

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/events/RepoSyncedEvent.java`
- Criar: `backend/src/main/java/com/cardosos/shared/web/ApiEnvelope.java`

**Interfaces:**
- Produz: `RepoSyncedEvent` (publicado pela Tarefa 5, consumido pela Tarefa 6); `ApiEnvelope.of(data, source, syncedAt)` (usado pelas Tarefas 7 e 9).

- [ ] **Passo 1: Criar `RepoSyncedEvent`**

`backend/src/main/java/com/cardosos/integrations/events/RepoSyncedEvent.java`:

```java
package com.cardosos.integrations.events;

import java.time.Instant;
import java.util.Map;

public record RepoSyncedEvent(
        long githubId,
        String slug,
        String name,
        String description,
        String homepageUrl,
        String repoUrl,
        String primaryLanguage,
        int stars,
        int forks,
        Instant pushedAt,
        Instant syncedAt,
        Map<String, Long> languageBytes) {
}
```

- [ ] **Passo 2: Criar `ApiEnvelope`**

`backend/src/main/java/com/cardosos/shared/web/ApiEnvelope.java`:

```java
package com.cardosos.shared.web;

import java.time.Instant;

public record ApiEnvelope<T>(T data, Meta meta) {

    public record Meta(String source, Instant syncedAt, boolean isStale) {
    }

    public static <T> ApiEnvelope<T> of(T data, String source, Instant syncedAt) {
        return new ApiEnvelope<>(data, new Meta(source, syncedAt, false));
    }
}
```

`isStale` fixo a `false`: o cálculo real (última sincronização com sucesso > 2× o intervalo esperado) precisa de conhecer o intervalo de cada fonte, o que só faz sentido introduzir quando houver mais do que uma fonte (Semana 7+) e testes de resiliência dedicados (Semana 6). Este envelope já tem a forma final — só o cálculo de `isStale` fica para depois.

- [ ] **Passo 3: Compilar e commit**

```bash
cd backend
./mvnw compile
cd ..
git add backend/src/main/java/com/cardosos/integrations/events backend/src/main/java/com/cardosos/shared/web
git commit -m "feat: RepoSyncedEvent e ApiEnvelope de resposta"
```

---

### Tarefa 4: `GithubClient` (REST)

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/github/GithubRepoDto.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/github/GithubClient.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/github/GithubClientTest.java`
- Modificar: `backend/pom.xml` (WireMock + `spring-boot-starter-restclient`)
- Modificar: `backend/src/main/resources/application.yml` (`github.token`, `github.username`)
- Modificar: `.env.example` (raiz)

**Interfaces:**
- Produz: `GithubClient.listOwnedRepositories(): List<GithubRepoDto>` e `GithubClient.listLanguages(String fullName): Map<String, Long>`, usados pela Tarefa 5.

- [ ] **Passo 1: Adicionar WireMock (e o RestClient em runtime) ao `pom.xml`**

```xml
<dependency>
    <groupId>org.wiremock</groupId>
    <artifactId>wiremock-standalone</artifactId>
    <version>3.13.2</version>
    <scope>test</scope>
</dependency>
```

Usa a última versão GA estável (a linha 4.x está em beta há dezenas de releases — não pinar beta num projeto que quer demonstrar decisões de qualidade). O pacote Java do `WireMockExtension` mantém-se `com.github.tomakehurst.wiremock.junit5` apesar do `groupId` Maven ser `org.wiremock` — confirmado, não mudou.

**Usa `wiremock-standalone`, não `wiremock`.** O artefacto `org.wiremock:wiremock` "core" já não traz servidor HTTP embutido — falha a arrancar com `Jetty 11 is not present and no suitable HttpServerFactory extension was found`. `wiremock-standalone` inclui tudo.

Adicionar também, **fora do bloco `test`** (é preciso em runtime, não só em testes):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-restclient</artifactId>
</dependency>
```

No Spring Boot 4, `RestClient.Builder` só é autoconfigurado com este starter explícito. Sem ele, a app arranca em testes (`spring-boot-starter-webmvc-test` traz o equivalente só para o classpath de teste, mascarando o problema) mas falha em runtime real com `No qualifying bean of type 'org.springframework.web.client.RestClient$Builder'` — só se nota ao correr `@SpringBootTest` completo ou a app a sério, não nos testes fatiados (`@WebMvcTest`, etc.).

- [ ] **Passo 2: Adicionar configuração ao `application.yml`**

```yaml
github:
  api-base-url: https://api.github.com
  token: ${GITHUB_TOKEN:}
  username: ${GITHUB_USERNAME:}
```

- [ ] **Passo 3: Acrescentar ao `.env.example` da raiz**

```bash
# GitHub
GITHUB_TOKEN=
GITHUB_USERNAME=
```

- [ ] **Passo 4: Escrever o DTO**

`backend/src/main/java/com/cardosos/integrations/github/GithubRepoDto.java`:

```java
package com.cardosos.integrations.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GithubRepoDto(
        long id,
        String name,
        @JsonProperty("full_name") String fullName,
        String description,
        @JsonProperty("html_url") String htmlUrl,
        String homepage,
        String language,
        @JsonProperty("stargazers_count") int stars,
        @JsonProperty("forks_count") int forks,
        @JsonProperty("pushed_at") Instant pushedAt,
        boolean fork,
        boolean archived) {
}
```

- [ ] **Passo 5: Escrever o teste (vai falhar — `GithubClient` não existe)**

`backend/src/test/java/com/cardosos/integrations/github/GithubClientTest.java`:

```java
package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class GithubClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @Test
    void listsOwnedRepositoriesExcludingResponseFieldsItDoesNotNeed() {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        [
                          {
                            "id": 1,
                            "name": "cardosos",
                            "full_name": "davidcardoso/cardosos",
                            "description": "Portfolio auto-alimentado",
                            "html_url": "https://github.com/davidcardoso/cardosos",
                            "homepage": "https://cardosos.dev",
                            "language": "Java",
                            "stargazers_count": 12,
                            "forks_count": 3,
                            "pushed_at": "2026-08-01T21:14:03Z",
                            "fork": false,
                            "archived": false
                          }
                        ]
                        """)));

        GithubClient client = new GithubClient(RestClient.builder(), "test-token", wireMock.baseUrl());
        List<GithubRepoDto> repos = client.listOwnedRepositories();

        assertThat(repos).hasSize(1);
        assertThat(repos.get(0).name()).isEqualTo("cardosos");
        assertThat(repos.get(0).fullName()).isEqualTo("davidcardoso/cardosos");
    }

    @Test
    void listsLanguagesForARepository() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/davidcardoso/cardosos/languages"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"Java\": 6000, \"TypeScript\": 3000}")));

        GithubClient client = new GithubClient(RestClient.builder(), "test-token", wireMock.baseUrl());
        Map<String, Long> languages = client.listLanguages("davidcardoso/cardosos");

        assertThat(languages).containsEntry("Java", 6000L).containsEntry("TypeScript", 3000L);
    }
}
```

- [ ] **Passo 6: Correr o teste (deve falhar)**

```bash
cd backend
./mvnw test -Dtest=GithubClientTest
```

Esperado: `FAIL` (compilação — `GithubClient` não existe).

- [ ] **Passo 7: Criar `GithubClient`**

`backend/src/main/java/com/cardosos/integrations/github/GithubClient.java`:

```java
package com.cardosos.integrations.github;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class GithubClient {

    private final RestClient restClient;

    public GithubClient(RestClient.Builder builder,
                         @Value("${github.token}") String token,
                         @Value("${github.api-base-url}") String baseUrl) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .build();
    }

    public List<GithubRepoDto> listOwnedRepositories() {
        GithubRepoDto[] repos = restClient.get()
                .uri("/user/repos?sort=pushed&per_page=100&type=owner")
                .retrieve()
                .body(GithubRepoDto[].class);
        return repos == null ? List.of() : List.of(repos);
    }

    public Map<String, Long> listLanguages(String fullName) {
        // fullName vem do próprio GitHub ("owner/repo") — não é input de utilizador. Um único
        // placeholder {fullName} seria escapado pelo RestClient (a barra vira %2F), por isso o
        // path é construído diretamente em vez de usar template.
        Map<String, Long> languages = restClient.get()
                .uri("/repos/" + fullName + "/languages")
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Long>>() { });
        return languages == null ? Map.of() : languages;
    }
}
```

Nota (confirmada ao correr o teste): um `{fullName}` único como placeholder de template (`"/repos/{fullName}/languages", fullName`) faz o `RestClient` tratar `"davidcardoso/cardosos"` como um único segmento de path e escapar a barra (`%2F`) — o WireMock devolve 404 porque o stub não corresponde ao pedido escapado. Construir o path diretamente (sem template) para este caso específico resolve, porque `fullName` já vem de uma fonte de confiança (a própria resposta do GitHub).

- [ ] **Passo 8: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=GithubClientTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 9: Commit**

```bash
git add backend/pom.xml backend/src/main/resources/application.yml backend/src/main/java/com/cardosos/integrations/github backend/src/test/java/com/cardosos/integrations/github/GithubClientTest.java .env.example
git commit -m "feat: GithubClient REST (listagem de repos e linguagens por repo)"
```

---

### Tarefa 5: `GithubSyncJob` + `SyncOrchestrator`

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/SyncSource.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/TriggerType.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/SyncJob.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/GithubSyncJob.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/SyncOrchestrator.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/sync/GithubSyncJobIntegrationTest.java`
- Modificar: `backend/pom.xml` (`spring-boot-starter-jackson`)

**Interfaces:**
- Consome: `GithubClient` (Tarefa 4), `IntegrationSnapshotRepository`/`IntegrationSyncLogRepository` (Tarefa 2), `RepoSyncedEvent` (Tarefa 3).
- Produz: `SyncOrchestrator.run(SyncSource, TriggerType)`, usado pela Tarefa 10 (`SyncScheduler`) e pela Tarefa 11 (teste ao vivo).

Adicionar ao `pom.xml`, junto a `spring-boot-starter-restclient` (fora do bloco `test` — precisa de estar em runtime):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jackson</artifactId>
</dependency>
```

Ver Restrições globais no topo deste plano — Jackson 3, não 2.

- [ ] **Passo 1: Criar os enums e a interface**

`backend/src/main/java/com/cardosos/integrations/sync/SyncSource.java`:

```java
package com.cardosos.integrations.sync;

public enum SyncSource {
    GITHUB
}
```

`backend/src/main/java/com/cardosos/integrations/sync/TriggerType.java`:

```java
package com.cardosos.integrations.sync;

public enum TriggerType {
    SCHEDULED, WEBHOOK, MANUAL
}
```

`backend/src/main/java/com/cardosos/integrations/sync/SyncJob.java`:

```java
package com.cardosos.integrations.sync;

public interface SyncJob {

    SyncSource source();

    /** Corre a sincronização e devolve o número de itens sincronizados. Lança exceção em falha. */
    int run();
}
```

- [ ] **Passo 2: Escrever o teste de integração (vai falhar — `GithubSyncJob`/`SyncOrchestrator` não existem)**

`backend/src/test/java/com/cardosos/integrations/sync/GithubSyncJobIntegrationTest.java`:

```java
package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.modulith.test.PublishedEvents;
import org.springframework.modulith.test.PublishedEventsExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@ExtendWith(PublishedEventsExtension.class)
class GithubSyncJobIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @DynamicPropertySource
    static void githubProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api-base-url", wireMock::baseUrl);
        registry.add("github.token", () -> "test-token");
    }

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    IntegrationSnapshotRepository snapshotRepository;

    @Autowired
    IntegrationSyncLogRepository syncLogRepository;

    @Test
    void syncsRepositoriesAndPublishesEventPerRepo(PublishedEvents events) {
        wireMock.stubFor(get(urlPathEqualTo("/user/repos"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        [
                          { "id": 1, "name": "cardosos", "full_name": "davidcardoso/cardosos",
                            "description": "Portfolio", "html_url": "https://github.com/davidcardoso/cardosos",
                            "homepage": null, "language": "Java", "stargazers_count": 12, "forks_count": 3,
                            "pushed_at": "2026-08-01T21:14:03Z", "fork": false, "archived": false }
                        ]
                        """)));
        wireMock.stubFor(get(urlPathMatching("/repos/.*/languages"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"Java\": 6000}")));

        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        assertThat(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "REPOSITORIES"))
                .isPresent();
        assertThat(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "SUCCESS"))
                .isPresent();
        assertThat(events.ofType(RepoSyncedEvent.class)).hasSize(1)
                .first().extracting(RepoSyncedEvent::slug).isEqualTo("cardosos");
    }
}
```

- [ ] **Passo 3: Confirmar Docker Desktop a correr, depois correr o teste (deve falhar)**

```bash
docker ps
cd backend
./mvnw test -Dtest=GithubSyncJobIntegrationTest
```

Esperado: `FAIL` — `GithubSyncJob` e `SyncOrchestrator` ainda não existem.

- [ ] **Passo 4: Criar `GithubSyncJob`**

`backend/src/main/java/com/cardosos/integrations/sync/GithubSyncJob.java`:

```java
package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.integrations.github.GithubClient;
import com.cardosos.integrations.github.GithubRepoDto;
import tools.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
class GithubSyncJob implements SyncJob {

    private final GithubClient githubClient;
    private final IntegrationSnapshotRepository snapshotRepository;
    private final ApplicationEventPublisher events;
    private final ObjectMapper objectMapper;

    GithubSyncJob(GithubClient githubClient, IntegrationSnapshotRepository snapshotRepository,
                  ApplicationEventPublisher events, ObjectMapper objectMapper) {
        this.githubClient = githubClient;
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
            events.publishEvent(new RepoSyncedEvent(
                    repo.id(), slugify(repo.name()), repo.name(), repo.description(),
                    repo.homepage(), repo.htmlUrl(), repo.language(), repo.stars(), repo.forks(),
                    repo.pushedAt(), syncedAt, languages));
        }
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
```

- [ ] **Passo 5: Criar `SyncOrchestrator`**

`backend/src/main/java/com/cardosos/integrations/sync/SyncOrchestrator.java`:

```java
package com.cardosos.integrations.sync;

import com.cardosos.integrations.domain.IntegrationSyncLog;
import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class SyncOrchestrator {

    private final List<SyncJob> jobs;
    private final IntegrationSyncLogRepository syncLogRepository;

    public SyncOrchestrator(List<SyncJob> jobs, IntegrationSyncLogRepository syncLogRepository) {
        this.jobs = jobs;
        this.syncLogRepository = syncLogRepository;
    }

    public void run(SyncSource source, TriggerType triggerType) {
        SyncJob job = jobs.stream()
                .filter(j -> j.source() == source)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sem SyncJob registado para " + source));

        IntegrationSyncLog log = new IntegrationSyncLog(source.name(), triggerType.name());
        syncLogRepository.save(log);
        Instant start = Instant.now();
        try {
            int items = job.run();
            log.markSuccess(items, Duration.between(start, Instant.now()).toMillis());
        } catch (Exception e) {
            log.markFailed(e.getMessage(), Duration.between(start, Instant.now()).toMillis());
        } finally {
            syncLogRepository.save(log);
        }
    }
}
```

`GithubSyncJob` tem visibilidade de pacote (`class`, não `public class`) — só o `SyncOrchestrator` (mesmo pacote `sync`) o injeta via `List<SyncJob>`; nada fora do módulo precisa de o conhecer diretamente.

- [ ] **Passo 6: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=GithubSyncJobIntegrationTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/java/com/cardosos/integrations/sync backend/src/test/java/com/cardosos/integrations/sync
git commit -m "feat: GithubSyncJob e SyncOrchestrator — sincroniza repos e publica RepoSyncedEvent"
```

---

### Tarefa 6: `ProjectProjectionUpdater` (portfolio consome `RepoSyncedEvent`)

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/events/package-info.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/internal/ProjectProjectionUpdater.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/internal/ProjectProjectionUpdaterTest.java`
- Criar: `backend/src/main/resources/db/migration/V4__widen_event_publication_serialized_event.sql`

**Interfaces:**
- Consome: `RepoSyncedEvent` (Tarefa 3), `ProjectRepository` (Tarefa 2).
- Produz: projeção `portfolio_project` atualizada — é o que a Tarefa 7 lê.

- [ ] **Passo 0: Marcar `integrations.events` como interface pública do módulo**

`backend/src/main/java/com/cardosos/integrations/events/package-info.java`:

```java
@NamedInterface
package com.cardosos.integrations.events;

import org.springframework.modulith.NamedInterface;
```

Necessário porque o Spring Modulith trata qualquer subpacote de um módulo como implementação interna por omissão — **não basta** não se chamar `internal/`; um subpacote só é API pública do módulo se estiver marcado com `@NamedInterface`. Sem isto, `ModularityTests` falha com `Module 'portfolio' depends on non-exposed type ... RepoSyncedEvent within module 'integrations'`. `web/` de `integrations` (Semana 1) nunca precisou disto porque nada de outro módulo lhe acede diretamente — é a primeira vez que um subpacote de `integrations` é consumido por outro módulo.

- [ ] **Passo 1: Alargar `serialized_event` do Event Publication Registry**

`backend/src/main/resources/db/migration/V4__widen_event_publication_serialized_event.sql`:

```sql
-- serialized_event VARCHAR(255) (V2, Semana 1) já não chega para eventos reais como
-- RepoSyncedEvent, que inclui descrição, URLs e o mapa de linguagens em JSON.
-- Sinalizado como risco na Semana 1; confirmado necessário aqui na Semana 2.
ALTER TABLE event_publication ALTER COLUMN serialized_event TYPE TEXT;
```

Sem isto, publicar `RepoSyncedEvent` falha com `value too long for type character varying(255)` — o Event Publication Registry do Modulith serializa o evento inteiro para essa coluna antes de o entregar ao listener.

- [ ] **Passo 2: Escrever o teste (vai falhar — `ProjectProjectionUpdater` não existe)**

`backend/src/test/java/com/cardosos/portfolio/internal/ProjectProjectionUpdaterTest.java`:

```java
package com.cardosos.portfolio.internal;

import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@ApplicationModuleTest
class ProjectProjectionUpdaterTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ProjectRepository projectRepository;

    @Test
    void createsProjectFromEvent(Scenario scenario) {
        scenario.publish(new RepoSyncedEvent(
                        999L, "novo-projeto", "Novo Projeto", "descrição do GitHub", null,
                        "https://github.com/x/novo-projeto", "Rust", 5, 1,
                        Instant.parse("2026-08-05T10:00:00Z"), Instant.now(), Map.of("Rust", 4000L)))
                .andWaitForStateChange(() -> projectRepository.findByGithubId(999L))
                .andVerify(project -> assertThat(project).isPresent());
    }

    @Test
    void preservesEditorialFieldsOnUpdate(Scenario scenario) {
        Project project = new Project(998L, "outro-projeto");
        project.markFeatured(true);
        projectRepository.save(project);

        scenario.publish(new RepoSyncedEvent(
                        998L, "outro-projeto", "Outro Projeto", "descrição atualizada", null,
                        "https://github.com/x/outro-projeto", "Rust", 8, 2,
                        Instant.parse("2026-08-06T10:00:00Z"), Instant.now(), Map.of("Rust", 5000L)))
                .andWaitForStateChange(() -> projectRepository.findByGithubId(998L).filter(p -> p.getStars() == 8))
                .andVerify(updated -> {
                    assertThat(updated).isPresent();
                    assertThat(updated.get().isFeatured()).isTrue();
                });
    }
}
```

Nota importante (descoberta ao correr este teste, não intuitiva): `@ApplicationModuleListener` só dispara **depois do commit da transação em que o evento foi publicado** (é `@TransactionalEventListener` por baixo, fase `AFTER_COMMIT`). Publicar o evento diretamente via `ApplicationEventPublisher` a partir do corpo de um `@Test` — sem transação nenhuma à volta — faz o listener **nunca ser chamado**, e um `awaitility.await().untilAsserted(...)` fica simplesmente a esperar para sempre até estourar o timeout, sem exceção nenhuma a apontar a causa. A API `Scenario` do Spring Modulith (parâmetro de teste, disponível com `@ApplicationModuleTest`) existe precisamente para gerir esta semântica transacional corretamente — usa-a sempre que um teste publica um evento e espera por um efeito, em vez de `ApplicationEventPublisher` + `awaitility` à mão.

- [ ] **Passo 3: Confirmar Docker Desktop a correr, depois correr o teste (deve falhar)**

```bash
docker ps
cd backend
./mvnw test -Dtest=ProjectProjectionUpdaterTest
```

Esperado: `FAIL` — `ProjectProjectionUpdater` não existe.

- [ ] **Passo 4: Criar `ProjectProjectionUpdater`**

`backend/src/main/java/com/cardosos/portfolio/internal/ProjectProjectionUpdater.java`:

```java
package com.cardosos.portfolio.internal;

import com.cardosos.integrations.events.RepoSyncedEvent;
import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class ProjectProjectionUpdater {

    private final ProjectRepository projectRepository;

    ProjectProjectionUpdater(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @ApplicationModuleListener
    void on(RepoSyncedEvent event) {
        Project project = projectRepository.findByGithubId(event.githubId())
                .orElseGet(() -> new Project(event.githubId(), event.slug()));

        project.applySyncSnapshot(event.name(), event.description(), event.homepageUrl(), event.repoUrl(),
                event.primaryLanguage(), event.stars(), event.forks(), event.pushedAt(), event.syncedAt(),
                event.languageBytes());

        projectRepository.save(project);
    }
}
```

- [ ] **Passo 5: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=ProjectProjectionUpdaterTest
```

Esperado: `BUILD SUCCESS`, dois testes a passar.

- [ ] **Passo 6: Correr `ModularityTests` — confirmar que a fronteira `integrations`/`portfolio` continua válida**

```bash
cd backend
./mvnw test -Dtest=ModularityTests
```

Esperado: `BUILD SUCCESS`. Se falhar aqui, há um import direto entre módulos algures nesta tarefa, ou falta o `@NamedInterface` do Passo 0 — corrigir antes de continuar.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/resources/db/migration/V4__widen_event_publication_serialized_event.sql backend/src/main/java/com/cardosos/integrations/events/package-info.java backend/src/main/java/com/cardosos/portfolio/internal backend/src/test/java/com/cardosos/portfolio/internal
git commit -m "feat: ProjectProjectionUpdater — projeta RepoSyncedEvent em portfolio_project"
```

---

### Tarefa 7: `GET /api/v1/projects` e `GET /api/v1/projects/{slug}`

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/dto/LanguageShareDto.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectSummaryDto.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectDetailDto.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/ProjectController.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/web/ProjectControllerTest.java`
- Modificar: `backend/src/main/resources/application.yml` (`spring.mvc.problemdetails.enabled`)

**Interfaces:**
- Consome: `ProjectRepository` (Tarefa 2), `ApiEnvelope` (Tarefa 3).
- Produz: os dois endpoints públicos que a Semana 3 (front-end) consome.

- [ ] **Passo 1: Ativar RFC 7807 no `application.yml`**

```yaml
spring:
  mvc:
    problemdetails:
      enabled: true
```

- [ ] **Passo 2: Criar os DTOs**

`backend/src/main/java/com/cardosos/portfolio/web/dto/LanguageShareDto.java`:

```java
package com.cardosos.portfolio.web.dto;

public record LanguageShareDto(String name, double percentage) {
}
```

`backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectSummaryDto.java`:

```java
package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ProjectSummaryDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, boolean featured) {

    public static ProjectSummaryDto from(Project project) {
        String description = project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
        return new ProjectSummaryDto(project.getSlug(), project.getName(), description,
                project.getPrimaryLanguage(), languageShares(project.getLanguageBytes()),
                project.getStars(), project.getForks(), project.getRepoUrl(), project.getHomepageUrl(),
                project.getPushedAt(), project.isFeatured());
    }

    static List<LanguageShareDto> languageShares(Map<String, Long> bytes) {
        long total = bytes.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) {
            return List.of();
        }
        return bytes.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new LanguageShareDto(e.getKey(), Math.round(e.getValue() * 1000.0 / total) / 10.0))
                .toList();
    }
}
```

`backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectDetailDto.java`:

```java
package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;

import java.time.Instant;
import java.util.List;

public record ProjectDetailDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt) {

    public static ProjectDetailDto from(Project project) {
        String description = project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
        return new ProjectDetailDto(project.getSlug(), project.getName(), description,
                project.getPrimaryLanguage(), ProjectSummaryDto.languageShares(project.getLanguageBytes()),
                project.getStars(), project.getForks(), project.getRepoUrl(), project.getHomepageUrl(),
                project.getPushedAt());
    }
}
```

- [ ] **Passo 3: Escrever o teste do controlador (vai falhar — `ProjectController` não existe)**

`backend/src/test/java/com/cardosos/portfolio/web/ProjectControllerTest.java`:

```java
package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProjectRepository projectRepository;

    @Test
    void listsVisibleProjectsWrappedInEnvelope() throws Exception {
        Project project = new Project(1L, "cardosos");
        project.applySyncSnapshot("CardosOS", "desc", null, "https://github.com/x/cardosos", "Java",
                12, 3, Instant.parse("2026-08-01T21:14:03Z"), Instant.now(), Map.of("Java", 6000L));

        when(projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc()).thenReturn(List.of(project));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].slug").value("cardosos"))
                .andExpect(jsonPath("$.data[0].languages[0].name").value("Java"))
                .andExpect(jsonPath("$.meta.source").value("GITHUB"));
    }

    @Test
    void returns404ForUnknownSlug() throws Exception {
        when(projectRepository.findBySlugAndHiddenFalse(eq("nao-existe"))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/projects/nao-existe"))
                .andExpect(status().isNotFound());
    }
}
```

- [ ] **Passo 4: Correr o teste (deve falhar)**

```bash
cd backend
./mvnw test -Dtest=ProjectControllerTest
```

Esperado: `FAIL` — `ProjectController` não existe.

- [ ] **Passo 5: Criar `ProjectController`**

`backend/src/main/java/com/cardosos/portfolio/web/ProjectController.java`:

```java
package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectRepository;
import com.cardosos.portfolio.web.dto.ProjectDetailDto;
import com.cardosos.portfolio.web.dto.ProjectSummaryDto;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

@RestController
public class ProjectController {

    private final ProjectRepository projectRepository;

    ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @GetMapping("/api/v1/projects")
    public ApiEnvelope<List<ProjectSummaryDto>> list(
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String lang) {

        List<Project> projects = Boolean.TRUE.equals(featured)
                ? projectRepository.findByHiddenFalseAndFeaturedTrueOrderBySortOrderAscPushedAtDesc()
                : projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc();

        Stream<Project> stream = projects.stream();
        if (lang != null && !lang.isBlank()) {
            stream = stream.filter(p -> p.getLanguageBytes().containsKey(lang));
        }
        if (limit != null) {
            stream = stream.limit(limit);
        }

        List<ProjectSummaryDto> dtos = stream.map(ProjectSummaryDto::from).toList();
        Instant syncedAt = projects.stream().map(Project::getSourceSyncedAt).filter(java.util.Objects::nonNull)
                .max(Instant::compareTo).orElse(null);
        return ApiEnvelope.of(dtos, "GITHUB", syncedAt);
    }

    @GetMapping("/api/v1/projects/{slug}")
    public ApiEnvelope<ProjectDetailDto> detail(@PathVariable String slug) {
        Project project = projectRepository.findBySlugAndHiddenFalse(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado: " + slug));
        return ApiEnvelope.of(ProjectDetailDto.from(project), "GITHUB", project.getSourceSyncedAt());
    }
}
```

- [ ] **Passo 6: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=ProjectControllerTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/resources/application.yml backend/src/main/java/com/cardosos/portfolio/web backend/src/test/java/com/cardosos/portfolio/web
git commit -m "feat: GET /api/v1/projects e /api/v1/projects/{slug}"
```

---

### Tarefa 8: `GithubGraphQlClient` (contribution calendar)

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/github/ContributionDayDto.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/github/ContributionWeekDto.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/github/ContributionCalendarDto.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/github/GithubGraphQlResponse.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/github/GithubGraphQlClient.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/github/GithubGraphQlClientTest.java`
- Modificar: `backend/src/main/resources/application.yml` (`github.graphql-url`)

**Interfaces:**
- Produz: `GithubGraphQlClient.fetchContributionCalendar(): ContributionCalendarDto`, usado pela Tarefa 9.

- [ ] **Passo 1: Criar os DTOs de resposta**

`backend/src/main/java/com/cardosos/integrations/github/ContributionDayDto.java`:

```java
package com.cardosos.integrations.github;

import java.time.LocalDate;

public record ContributionDayDto(LocalDate date, int contributionCount, String color, String weekday) {
}
```

`backend/src/main/java/com/cardosos/integrations/github/ContributionWeekDto.java`:

```java
package com.cardosos.integrations.github;

import java.util.List;

public record ContributionWeekDto(List<ContributionDayDto> contributionDays) {
}
```

`backend/src/main/java/com/cardosos/integrations/github/ContributionCalendarDto.java`:

```java
package com.cardosos.integrations.github;

import java.util.List;

public record ContributionCalendarDto(int totalContributions, List<ContributionWeekDto> weeks) {
}
```

`backend/src/main/java/com/cardosos/integrations/github/GithubGraphQlResponse.java`:

```java
package com.cardosos.integrations.github;

record GithubGraphQlResponse(Data data) {

    record Data(User user) {
    }

    record User(ContributionsCollection contributionsCollection) {
    }

    record ContributionsCollection(ContributionCalendarDto contributionCalendar) {
    }
}
```

- [ ] **Passo 2: Acrescentar `github.graphql-url` ao `application.yml`**

```yaml
github:
  graphql-url: https://api.github.com/graphql
```

- [ ] **Passo 3: Escrever o teste (vai falhar — `GithubGraphQlClient` não existe)**

`backend/src/test/java/com/cardosos/integrations/github/GithubGraphQlClientTest.java`:

```java
package com.cardosos.integrations.github;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class GithubGraphQlClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @Test
    void fetchesContributionCalendar() {
        wireMock.stubFor(post(urlEqualTo("/"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        {
                          "data": {
                            "user": {
                              "contributionsCollection": {
                                "contributionCalendar": {
                                  "totalContributions": 42,
                                  "weeks": [
                                    { "contributionDays": [
                                        { "date": "2026-08-01", "contributionCount": 3, "color": "#216e39", "weekday": 6 }
                                    ] }
                                  ]
                                }
                              }
                            }
                          }
                        }
                        """)));

        GithubGraphQlClient client = new GithubGraphQlClient(RestClient.builder(), "test-token", "davidcardoso",
                wireMock.baseUrl() + "/");
        ContributionCalendarDto calendar = client.fetchContributionCalendar();

        assertThat(calendar.totalContributions()).isEqualTo(42);
        assertThat(calendar.weeks()).hasSize(1);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).contributionCount()).isEqualTo(3);
    }
}
```

Nota (verificado): o campo `weekday` no GraphQL real do GitHub vem como número, mas o DTO declara `String weekday` (copiado do Documento Técnico §7.2). Não é preciso corrigir — o Jackson 3 coage número para `String` automaticamente na desserialização, confirmado a correr o teste. Só revisitar se algum dia `strict deserialization` for ativado explicitamente.

- [ ] **Passo 4: Correr o teste (deve falhar)**

```bash
cd backend
./mvnw test -Dtest=GithubGraphQlClientTest
```

Esperado: `FAIL` — `GithubGraphQlClient` não existe.

- [ ] **Passo 5: Criar `GithubGraphQlClient`**

`backend/src/main/java/com/cardosos/integrations/github/GithubGraphQlClient.java`:

```java
package com.cardosos.integrations.github;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Component
public class GithubGraphQlClient {

    private static final String QUERY = """
            query($login: String!, $from: DateTime!, $to: DateTime!) {
              user(login: $login) {
                contributionsCollection(from: $from, to: $to) {
                  contributionCalendar {
                    totalContributions
                    weeks { contributionDays { date contributionCount color weekday } }
                  }
                }
              }
            }
            """;

    private final RestClient restClient;
    private final String username;

    public GithubGraphQlClient(RestClient.Builder builder,
                                @Value("${github.token}") String token,
                                @Value("${github.username}") String username,
                                @Value("${github.graphql-url}") String graphQlUrl) {
        // Força HTTP/1.1: o HttpClient do JDK negoceia HTTP/2 por omissão, e o suporte do
        // WireMock a POST/PUT em HTTP/2 é instável (EOFException em pedidos com corpo maior).
        this.restClient = builder
                .baseUrl(graphQlUrl)
                .requestFactory(new JdkClientHttpRequestFactory(
                        HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()))
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        this.username = username;
    }

    public ContributionCalendarDto fetchContributionCalendar() {
        Instant to = Instant.now();
        Instant from = to.minus(365, ChronoUnit.DAYS);

        Map<String, Object> body = Map.of(
                "query", QUERY,
                "variables", Map.of("login", username, "from", from.toString(), "to", to.toString()));

        GithubGraphQlResponse response = restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(GithubGraphQlResponse.class);

        return response.data().user().contributionsCollection().contributionCalendar();
    }
}
```

- [ ] **Passo 6: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=GithubGraphQlClientTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/resources/application.yml backend/src/main/java/com/cardosos/integrations/github backend/src/test/java/com/cardosos/integrations/github/GithubGraphQlClientTest.java
git commit -m "feat: GithubGraphQlClient — contribution calendar via GraphQL"
```

---

### Tarefa 9: Sincronizar contribuições + `GET /api/v1/stats/github`

**Ficheiros:**
- Modificar: `backend/src/main/java/com/cardosos/integrations/sync/GithubSyncJob.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/web/StatsController.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/web/StatsControllerTest.java`

**Interfaces:**
- Consome: `GithubGraphQlClient` (Tarefa 8), `IntegrationSnapshotRepository` (Tarefa 2), `ApiEnvelope` (Tarefa 3).
- Produz: `GET /api/v1/stats/github`, consumido pelo `ContributionHeatmap` na Semana 3.

- [ ] **Passo 1: Estender `GithubSyncJob` para também sincronizar contribuições**

Em `backend/src/main/java/com/cardosos/integrations/sync/GithubSyncJob.java`, injetar `GithubGraphQlClient` e chamar depois da sincronização de repositórios:

```java
    private final GithubGraphQlClient graphQlClient;

    GithubSyncJob(GithubClient githubClient, GithubGraphQlClient graphQlClient,
                  IntegrationSnapshotRepository snapshotRepository,
                  ApplicationEventPublisher events, ObjectMapper objectMapper) {
        this.githubClient = githubClient;
        this.graphQlClient = graphQlClient;
        this.snapshotRepository = snapshotRepository;
        this.events = events;
        this.objectMapper = objectMapper;
    }
```

E no fim de `run()`, antes do `return repos.size();`:

```java
        storeSnapshot("CONTRIBUTIONS", graphQlClient.fetchContributionCalendar());
```

(Import `com.cardosos.integrations.github.GithubGraphQlClient` no topo do ficheiro.)

- [ ] **Passo 2: Atualizar `GithubSyncJobIntegrationTest` (Tarefa 5) com o stub GraphQL**

Adicionar ao teste existente, antes de `orchestrator.run(...)`:

```java
        wireMock.stubFor(com.github.tomakehurst.wiremock.client.WireMock.post(
                com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo("/"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json").withBody("""
                        { "data": { "user": { "contributionsCollection": { "contributionCalendar":
                          { "totalContributions": 1, "weeks": [] } } } } }
                        """)));
```

E adicionar `registry.add("github.graphql-url", () -> wireMock.baseUrl() + "/");` e `registry.add("github.username", () -> "davidcardoso");` ao `@DynamicPropertySource`.

- [ ] **Passo 3: Correr o teste de integração de novo (deve continuar a passar)**

```bash
cd backend
./mvnw test -Dtest=GithubSyncJobIntegrationTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 4: Escrever o teste do `StatsController` (vai falhar — não existe)**

`backend/src/test/java/com/cardosos/integrations/web/StatsControllerTest.java`:

```java
package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatsController.class)
class StatsControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    IntegrationSnapshotRepository snapshotRepository;

    @Test
    void returnsContributionCalendarFromCurrentSnapshot() throws Exception {
        String rawJson = """
                {"totalContributions": 42, "weeks": []}
                """;
        when(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "CONTRIBUTIONS"))
                .thenReturn(Optional.of(new IntegrationSnapshot("GITHUB", "CONTRIBUTIONS", rawJson)));

        mockMvc.perform(get("/api/v1/stats/github"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalContributions").value(42))
                .andExpect(jsonPath("$.meta.source").value("GITHUB"));
    }

    @Test
    void returns404WhenNeverSynced() throws Exception {
        when(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "CONTRIBUTIONS"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/stats/github"))
                .andExpect(status().isNotFound());
    }
}
```

- [ ] **Passo 5: Correr o teste (deve falhar)**

```bash
cd backend
./mvnw test -Dtest=StatsControllerTest
```

Esperado: `FAIL` — `StatsController` não existe.

- [ ] **Passo 6: Criar `StatsController`**

`backend/src/main/java/com/cardosos/integrations/web/StatsController.java`:

```java
package com.cardosos.integrations.web;

import com.cardosos.integrations.domain.IntegrationSnapshot;
import com.cardosos.integrations.domain.IntegrationSnapshotRepository;
import com.cardosos.integrations.github.ContributionCalendarDto;
import com.cardosos.shared.web.ApiEnvelope;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StatsController {

    private final IntegrationSnapshotRepository snapshotRepository;
    private final ObjectMapper objectMapper;

    StatsController(IntegrationSnapshotRepository snapshotRepository, ObjectMapper objectMapper) {
        this.snapshotRepository = snapshotRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/api/v1/stats/github")
    public ApiEnvelope<ContributionCalendarDto> github() {
        IntegrationSnapshot snapshot = snapshotRepository
                .findFirstBySourceAndKindAndCurrentTrue("GITHUB", "CONTRIBUTIONS")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ainda sem dados de contribuições"));

        ContributionCalendarDto calendar;
        try {
            calendar = objectMapper.readValue(snapshot.getRawJson(), ContributionCalendarDto.class);
        } catch (Exception e) {
            throw new IllegalStateException("Snapshot de contribuições corrompido", e);
        }
        return ApiEnvelope.of(calendar, "GITHUB", snapshot.getCapturedAt());
    }
}
```

- [ ] **Passo 7: Correr o teste de novo (deve passar)**

```bash
cd backend
./mvnw test -Dtest=StatsControllerTest
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 8: Commit**

```bash
git add backend/src/main/java/com/cardosos/integrations/sync/GithubSyncJob.java backend/src/main/java/com/cardosos/integrations/web backend/src/test/java/com/cardosos/integrations
git commit -m "feat: sincroniza contribution calendar e expõe GET /api/v1/stats/github"
```

---

### Tarefa 10: `SyncScheduler`

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/SyncScheduler.java`
- Modificar: `backend/src/main/java/com/cardosos/CardosOsApplication.java` (`@EnableScheduling`)

**Interfaces:**
- Consome: `SyncOrchestrator` (Tarefa 5).
- Produz: sincronização automática a cada 6h — o que fecha o critério de "sem intervenção" do Documento Técnico.

- [ ] **Passo 1: Ativar agendamento em `CardosOsApplication`**

```java
package com.cardosos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CardosOsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardosOsApplication.class, args);
    }
}
```

- [ ] **Passo 2: Criar `SyncScheduler`**

`backend/src/main/java/com/cardosos/integrations/sync/SyncScheduler.java`:

```java
package com.cardosos.integrations.sync;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class SyncScheduler {

    private final SyncOrchestrator orchestrator;

    SyncScheduler(SyncOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @Scheduled(cron = "0 0 */6 * * *")
    void syncGithub() {
        orchestrator.run(SyncSource.GITHUB, TriggerType.SCHEDULED);
    }
}
```

Cron exato do Documento Técnico §5.4 (4x/dia). Sem jitter aleatório nem Resilience4j esta semana — ambos chegam na Semana 6; com uma só fonte a correr, não há problema de todas dispararem ao mesmo segundo ainda.

- [ ] **Passo 3: Compilar e correr `ModularityTests`**

```bash
cd backend
./mvnw test -Dtest=ModularityTests
```

Esperado: `BUILD SUCCESS`.

- [ ] **Passo 4: Commit**

```bash
git add backend/src/main/java/com/cardosos/CardosOsApplication.java backend/src/main/java/com/cardosos/integrations/sync/SyncScheduler.java
git commit -m "feat: agenda sincronização automática do GitHub a cada 6h"
```

---

### Tarefa 11: Teste de fumo ao vivo contra a API real do GitHub

**Ficheiros:**
- Criar: `backend/src/test/java/com/cardosos/integrations/live/GithubLiveSyncSmokeTest.java`

**Interfaces:**
- Consome: toda a cadeia das Tarefas 4-7, contra o GitHub real em vez de WireMock.

Este teste **corre só quando `GITHUB_TOKEN` está definido no ambiente** — fica no repositório permanentemente como forma de verificar manualmente contra a API real, sem nunca correr em CI sem segredos configurados nem falhar builds de quem não tiver um token à mão.

- [ ] **Passo 1: Criar o teste**

`backend/src/test/java/com/cardosos/integrations/live/GithubLiveSyncSmokeTest.java`:

```java
package com.cardosos.integrations.live;

import com.cardosos.integrations.domain.IntegrationSyncLogRepository;
import com.cardosos.integrations.sync.SyncOrchestrator;
import com.cardosos.integrations.sync.SyncSource;
import com.cardosos.integrations.sync.TriggerType;
import com.cardosos.portfolio.domain.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GITHUB_TOKEN", matches = ".+")
class GithubLiveSyncSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    SyncOrchestrator orchestrator;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    IntegrationSyncLogRepository syncLogRepository;

    @Test
    void syncsAtLeastOneRealRepository() {
        orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);

        assertThat(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "SUCCESS"))
                .isPresent();
        assertThat(projectRepository.findAll()).isNotEmpty();
    }
}
```

Este teste usa as variáveis de ambiente reais (`GITHUB_TOKEN`, `GITHUB_USERNAME`) tal como definidas no `application.yml` (`${GITHUB_TOKEN:}`) — não precisa de `@DynamicPropertySource`.

- [ ] **Passo 2: Correr sem token (deve ser ignorado, não falhar)**

```bash
cd backend
./mvnw test -Dtest=GithubLiveSyncSmokeTest
```

Esperado: `Tests run: 0` ou `SKIPPED` — a anotação `@EnabledIfEnvironmentVariable` impede a execução sem `GITHUB_TOKEN`.

- [ ] **Passo 3 (manual, precisa do teu token do GitHub): correr com token real**

Cria um **fine-grained PAT** em https://github.com/settings/personal-access-tokens com scopes `Contents: read` e `Metadata: read` (Documento Técnico §7.2), e o scope clássico `read:user` se quiseres contribuições privadas incluídas. Depois:

```bash
cd backend
GITHUB_TOKEN="ghp_xxx" GITHUB_USERNAME="o-teu-username" ./mvnw test -Dtest=GithubLiveSyncSmokeTest
```

(No PowerShell: `$env:GITHUB_TOKEN="ghp_xxx"; $env:GITHUB_USERNAME="o-teu-username"; ./mvnw test -Dtest=GithubLiveSyncSmokeTest`.)

Esperado: `BUILD SUCCESS`, pelo menos um projeto real sincronizado. **É este passo que prova o critério de "pronto" da semana** — os passos 1-2 só provam que o mecanismo funciona com dados simulados.

- [ ] **Passo 4: Commit**

```bash
git add backend/src/test/java/com/cardosos/integrations/live
git commit -m "test: smoke test ao vivo contra a API real do GitHub (condicional a GITHUB_TOKEN)"
```

---

### Tarefa 12: Verificação final da Semana 2

**Ficheiros:**
- Modificar: `README.md`

- [ ] **Passo 1: Suite completa**

```bash
cd backend
./mvnw verify
```

Esperado: `BUILD SUCCESS`, todos os testes (WireMock + Testcontainers) verdes.

- [ ] **Passo 2: `ModularityTests` — confirmação final da fronteira**

```bash
cd backend
./mvnw test -Dtest=ModularityTests
```

Esperado: `BUILD SUCCESS` — nenhum import direto `integrations` → `portfolio` em nenhuma das 12 tarefas.

- [ ] **Passo 3: Subir a stack completa e confirmar `/api/v1/system/status` continua a responder**

```bash
docker compose up --build -d
curl http://localhost:8080/api/v1/projects
docker compose down
```

(Sem `GITHUB_TOKEN` real configurado no `.env`, a resposta será `{"data":[],"meta":{"source":"GITHUB","syncedAt":null,"isStale":false}}` — vazio mas sem erro. É o comportamento correto: RNF-05 diz que a leitura pública nunca falha por a fonte externa estar indisponível ou nunca ter sincronizado.)

- [ ] **Passo 4: Atualizar `README.md`**

```markdown
- [x] Semana 2 — GitHub (local — ver Tarefa 11 para verificação com token real)
```

- [ ] **Passo 5: Commit**

```bash
git add README.md
git commit -m "chore: fecha Semana 2 — sincronização do GitHub verificada"
```

---

## Auto-revisão

**Cobertura da spec (Documento Técnico, âmbito Semana 2):**
- `GithubClient` REST + GraphQL → Tarefas 4, 8. ✓
- `SyncOrchestrator` → Tarefa 5. ✓
- Snapshots (`integration_snapshot`) → Tarefas 1, 2, 5, 9. ✓
- `GET /projects`, `/projects/{slug}` → Tarefa 7. ✓
- `GET /stats/github` → Tarefa 9. ✓
- Idempotência (upsert por `github_id`) → `ProjectProjectionUpdater` (Tarefa 6). ✓
- Sobreposição editorial nunca sobrescrita → `applySyncSnapshot` (Tarefa 2) + teste dedicado (Tarefa 2, Tarefa 6). ✓
- `integrations` nunca depende de `portfolio` → verificado por `ModularityTests` nas Tarefas 6, 10, 12. ✓
- Resilience4j, ETags, jitter → **fora de âmbito**, agendados para a Semana 6 por decisão do próprio Documento Técnico §12 — não é uma omissão.

**Placeholders:** nenhum "TBD"/"implementar depois" — todo o código está completo, incluindo os DTOs de GraphQL.

**Consistência de tipos:** `RepoSyncedEvent` (Tarefa 3) é usado com a mesma assinatura em `GithubSyncJob` (Tarefa 5) e `ProjectProjectionUpdater` (Tarefa 6). `ApiEnvelope<T>` (Tarefa 3) é usado com o mesmo `of(data, source, syncedAt)` em `ProjectController` (Tarefa 7) e `StatsController` (Tarefa 9).

---

## Entrega e próximos passos

Plano completo e guardado em `docs/superpowers/plans/2026-08-06-semana-2-github.md`.

Dado que a Semana 1 mostrou que a maior parte do atrito real vem de detalhes de ambiente/versões que só aparecem ao correr (não de erros de lógica), a recomendação aqui é **execução inline, tarefa a tarefa**, como fizemos na Semana 1 — não subagentes em paralelo, porque este plano tem dependências fortes de sequência (schema → entidades → cliente → job → projeção → endpoint) e o valor de correr 5 tentativas em paralelo já ficou provado baixo quando o trabalho é determinístico.

Confirmas seguir tarefa a tarefa, ou preferes outra abordagem?
