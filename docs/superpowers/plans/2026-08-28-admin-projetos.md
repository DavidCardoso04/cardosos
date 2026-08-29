# Painel de administração dos projetos — plano de implementação

> **Para quem executa:** tarefas por ordem, uma de cada vez, com um commit por tarefa. Os
> passos usam `- [ ]` para marcar progresso.

**Objetivo:** poder gerir no painel tudo o que o site mostra sobre um projeto — estado,
visibilidade, destaque, ordem, descrições em PT e EN e o excerto de código — e corrigir o
defeito que torna um projeto escondido ineditável.

**Arquitetura:** os campos editoriais deixam de estar espalhados entre uma coluna, um
ficheiro estático do front-end e nada; passam todos a colunas de `portfolio_project`,
escritas por um `PATCH` e nunca tocadas pela sincronização. O painel guarda e o proxy do
Next revalida as páginas afetadas no mesmo pedido.

**Stack:** Spring Boot com Flyway e Modulith, Next 16 (App Router), Tailwind v4.

**Especificação:** `docs/superpowers/specs/2026-08-28-admin-projetos-design.md`

## Progresso

- [x] Tarefa 1 — migração `V16` e campos editoriais no domínio · `9f38f8e`
- [x] Tarefa 2 — API de administração · `8c5119d`
- [x] Tarefa 3 — API pública com estado, código e idioma · `a371fe9`
- [x] Tarefa 4 — formulário no painel, com revalidação ao guardar · `b29a523`
- [x] Tarefa 5 — site público e remoção do ficheiro estático · `f45b025`

**Corrigido durante a execução:** a Tarefa 1 não podia parar no domínio. Mudar a assinatura
do `applyEditorial` parte a compilação do `main` e do `test` de imediato, portanto a mesma
tarefa teve de adaptar o `AdminPortfolioController` (ao mínimo, com `null` nos campos novos)
e a chamada no `SyncIdempotencyTest`. Correr só uma classe de teste não contorna isto: o
Maven compila tudo primeiro.

## Restrições globais

- **Estado nulo é estado válido:** significa "ainda não marcado" e o site não mostra selo.
  Nunca escolher um valor por omissão para projetos que ninguém marcou.
- **`null` num `PATCH` quer dizer "não mexer".** Para limpar um campo envia-se cadeia vazia,
  que o domínio converte em `null`.
- **Campos editoriais não são tocados pela sincronização** (§644 do Documento Técnico).
- **Todo o teste de "isto está protegido?" leva `@Import(SecurityConfig.class)`** — sem ele o
  `@WebMvcTest` deixa passar tudo e o teste fica verde sem testar nada.
- **`./mvnw test` precisa de `JWT_SECRET` no ambiente**, senão todos os `@SpringBootTest`
  falham com `Could not resolve placeholder`.
- O front-end não tem testes automáticos; a verificação é `npx tsc --noEmit`, `npm run build`
  e o browser, nas duas línguas.

## Ficheiros

| Ficheiro | Responsabilidade |
|---|---|
| `backend/src/main/resources/db/migration/V16__project_editorial_fields.sql` | colunas novas e transporte do conteúdo estático |
| `backend/.../portfolio/domain/ProjectStatus.java` | os quatro estados |
| `backend/.../portfolio/domain/ProjectEditorial.java` | os oito campos editoriais de um `PATCH` |
| `backend/.../portfolio/domain/Project.java` | novas colunas e `applyEditorial(ProjectEditorial)` |
| `backend/.../portfolio/web/dto/ProjectEditRequest.java` | corpo do `PATCH`, com validação |
| `backend/.../portfolio/web/dto/ProjectAdminDto.java` | resposta do painel, com os campos editoriais |
| `backend/.../portfolio/web/AdminPortfolioController.java` | procura incluindo escondidos |
| `backend/.../portfolio/web/dto/ProjectSummaryDto.java`, `ProjectDetailDto.java` | estado, código e descrição por idioma |
| `backend/.../portfolio/web/ProjectController.java` | parâmetro `locale` |
| `frontend/src/lib/revalidate.ts` | lista de caminhos, partilhada |
| `frontend/src/app/api/revalidate/route.ts`, `api/proxy/admin/[...path]/route.ts` | usam essa lista; o proxy aceita `POST` e revalida |
| `frontend/src/components/admin/ProjectForm.tsx` | formulário de um projeto |
| `frontend/src/components/admin/AdminPanel.tsx` | lista, formulário e botão de sincronizar |
| `frontend/src/components/portfolio/ProjectCard.tsx` | selo e painel de código a partir da API |
| `frontend/src/components/landing/ProjectsSection.tsx`, `portfolio/ProjectsIndex.tsx` | filtros pelos quatro estados |
| `frontend/src/lib/data/projectEditorial.ts` | **apagado** na Tarefa 5 |

---

### Tarefa 1: Migração `V16` e campos editoriais no domínio

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V16__project_editorial_fields.sql`
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/ProjectStatus.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/ProjectEditorial.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/domain/Project.java`
- Modificar: `backend/src/test/java/com/cardosos/portfolio/domain/ProjectEditorialTest.java`

**Interfaces:**
- Produz: `ProjectStatus.{DONE,IN_PROGRESS,STARTING,PENDING}`.
- Produz: `ProjectEditorial(Boolean featured, Boolean hidden, Integer sortOrder, ProjectStatus status, String descriptionPt, String descriptionEn, String codeFile, String codeSnippet)`.
- Produz: `Project.applyEditorial(ProjectEditorial)` e os getters `getStatus()`, `getCodeFile()`, `getCodeSnippet()`, `getDescriptionEn()`, `isHidden()`.
- **Remove:** `Project.applyEditorial(Boolean, Integer, String)` — a Tarefa 2 atualiza o único chamador.

- [ ] **Passo 1: Escrever os testes que ainda não passam**

Substituir o corpo de `ProjectEditorialTest` pelo seguinte. O primeiro teste protege o §644
com os campos novos; o segundo prova a semântica de `null`; o terceiro prova que se limpa
com cadeia vazia.

```java
package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * §644 do Documento Técnico: "uma coluna ou é da sincronização ou é editorial, nunca
 * ambas". Se este teste falhar, o que se editar no painel passa a ser desfeito sozinho na
 * sincronização seguinte — e ninguém daria por isso durante horas.
 */
class ProjectEditorialTest {

    private static final ProjectEditorial TUDO = new ProjectEditorial(
            true, false, 3, ProjectStatus.IN_PROGRESS, "Descrição escrita à mão",
            "Handwritten description", "web/Controller.java", "class Controller {}");

    @Test
    void syncDoesNotOverwriteEditorialFields() {
        Project project = new Project(1L, "cardosos");
        project.applyEditorial(TUDO);

        project.applySyncSnapshot("cardosos", "descrição vinda do GitHub", null,
                "https://github.com/DavidCardoso04/cardosos", "TypeScript", 12, 4,
                Instant.parse("2026-08-02T13:45:33Z"), Instant.now(),
                Map.of("TypeScript", 6000L), "# readme", "web,portfolio");

        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getSortOrder()).isEqualTo(3);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(project.getDescriptionPt()).isEqualTo("Descrição escrita à mão");
        assertThat(project.getDescriptionEn()).isEqualTo("Handwritten description");
        assertThat(project.getCodeFile()).isEqualTo("web/Controller.java");
        assertThat(project.getCodeSnippet()).isEqualTo("class Controller {}");

        // e os campos de origem externa foram mesmo atualizados
        assertThat(project.getStars()).isEqualTo(12);
        assertThat(project.getPrimaryLanguage()).isEqualTo("TypeScript");
    }

    @Test
    void editorialPatchLeavesNullFieldsUntouched() {
        Project project = new Project(2L, "outro");
        project.applyEditorial(TUDO);

        project.applyEditorial(new ProjectEditorial(null, null, null, null, null, null, null, null));

        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getSortOrder()).isEqualTo(3);
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(project.getDescriptionPt()).isEqualTo("Descrição escrita à mão");
    }

    @Test
    void blankTextClearsTheField() {
        Project project = new Project(3L, "terceiro");
        project.applyEditorial(TUDO);

        project.applyEditorial(new ProjectEditorial(null, null, null, null, "  ", "", "", "   "));

        assertThat(project.getDescriptionPt()).isNull();
        assertThat(project.getDescriptionEn()).isNull();
        assertThat(project.getCodeFile()).isNull();
        assertThat(project.getCodeSnippet()).isNull();
    }

    @Test
    void hiddenIsEditorialToo() {
        Project project = new Project(4L, "quarto");

        project.applyEditorial(new ProjectEditorial(null, true, null, null, null, null, null, null));

        assertThat(project.isHidden()).isTrue();
    }
}
```

- [ ] **Passo 2: Correr e ver falhar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=ProjectEditorialTest
```

Esperado: falha de compilação — `cannot find symbol: class ProjectEditorial`.

- [ ] **Passo 3: Escrever a migração**

`backend/src/main/resources/db/migration/V16__project_editorial_fields.sql`:

```sql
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
```

O `$codigo$` é aspas em cifrão do Postgres: o excerto tem aspas e apóstrofos, e escapá-los à
mão era um erro à espera de acontecer.

- [ ] **Passo 4: Escrever o enumerado e o registo**

`ProjectStatus.java`:

```java
package com.cardosos.portfolio.domain;

/** Estado editorial de um projeto. Ausente (null) significa "ainda por marcar". */
public enum ProjectStatus {
    DONE,
    IN_PROGRESS,
    STARTING,
    PENDING
}
```

`ProjectEditorial.java`:

```java
package com.cardosos.portfolio.domain;

/**
 * Os campos que o painel escreve e a sincronizacao nunca toca (§644).
 *
 * Campo a null fica por alterar — e um PATCH, nao um PUT. Para limpar um campo de texto
 * envia-se cadeia vazia, que o dominio converte em null.
 */
public record ProjectEditorial(
        Boolean featured,
        Boolean hidden,
        Integer sortOrder,
        ProjectStatus status,
        String descriptionPt,
        String descriptionEn,
        String codeFile,
        String codeSnippet) {
}
```

- [ ] **Passo 5: Campos e método no `Project`**

Acrescentar os campos, a seguir a `sortOrder`:

```java
    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private ProjectStatus status;

    @Column(name = "code_file", length = 200)
    private String codeFile;

    @Column(name = "code_snippet", columnDefinition = "text")
    private String codeSnippet;
```

(imports `jakarta.persistence.Enumerated` e `jakarta.persistence.EnumType`.)

Substituir o `applyEditorial` antigo por:

```java
    public void applyEditorial(ProjectEditorial edicao) {
        if (edicao.featured() != null) {
            this.featured = edicao.featured();
        }
        if (edicao.hidden() != null) {
            this.hidden = edicao.hidden();
        }
        if (edicao.sortOrder() != null) {
            this.sortOrder = edicao.sortOrder();
        }
        if (edicao.status() != null) {
            this.status = edicao.status();
        }
        if (edicao.descriptionPt() != null) {
            this.descriptionPt = vazioParaNulo(edicao.descriptionPt());
        }
        if (edicao.descriptionEn() != null) {
            this.descriptionEn = vazioParaNulo(edicao.descriptionEn());
        }
        if (edicao.codeFile() != null) {
            this.codeFile = vazioParaNulo(edicao.codeFile());
        }
        if (edicao.codeSnippet() != null) {
            this.codeSnippet = vazioParaNulo(edicao.codeSnippet());
        }
    }

    private static String vazioParaNulo(String valor) {
        return valor.isBlank() ? null : valor;
    }
```

E os getters em falta, junto dos que já existem:

```java
    public ProjectStatus getStatus() { return status; }
    public String getCodeFile() { return codeFile; }
    public String getCodeSnippet() { return codeSnippet; }
```

(`getDescriptionEn()` e `isHidden()` já existem — confirmar antes de os escrever outra vez.)

- [ ] **Passo 6: Correr e ver passar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=ProjectEditorialTest
```

Esperado: 4 testes, 0 falhas. O `AdminPortfolioController` ainda não compila — é a Tarefa 2,
e por isso este passo corre só esta classe de teste.

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/resources/db/migration backend/src/main/java/com/cardosos/portfolio/domain backend/src/test/java/com/cardosos/portfolio/domain
git commit -m "feat: estado, codigo e descricao inglesa como campos editoriais do projeto"
```

---

### Tarefa 2: API de administração

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectAdminDto.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectEditRequest.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/web/AdminPortfolioController.java`
- Modificar: `backend/src/test/java/com/cardosos/portfolio/web/AdminPortfolioControllerTest.java`

**Interfaces:**
- Consome: `ProjectEditorial` e `ProjectStatus` (Tarefa 1).
- Produz: `GET /api/v1/admin/projects` devolve `List<ProjectAdminDto>`; `PATCH /api/v1/admin/projects/{slug}` aceita os oito campos e devolve `ProjectAdminDto`.

- [ ] **Passo 1: Escrever os testes**

Acrescentar a `AdminPortfolioControllerTest`, e os imports `post`/`patch`,
`MediaType`, `Optional`, `Mockito.when`, `Project`:

```java
    @Test
    void editsAHiddenProject() throws Exception {
        Project escondido = new Project(10L, "escondido");
        escondido.applyEditorial(new ProjectEditorial(null, true, null, null, null, null, null, null));
        when(projects.findBySlug("escondido")).thenReturn(Optional.of(escondido));

        mockMvc.perform(patch("/api/v1/admin/projects/escondido")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hidden\":false}"))
                .andExpect(status().isOk());

        assertThat(escondido.isHidden()).isFalse();
    }

    @Test
    void rejectsUnknownStatus() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/projects/cardosos")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"QUASE_PRONTO\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchAlsoRequiresAdmin() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/projects/cardosos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"featured\":true}"))
                .andExpect(status().isUnauthorized());
    }
```

O primeiro teste é a regressão que motivou este trabalho: hoje o controlador procura com
`findBySlugAndHiddenFalse` e devolveria `404`.

- [ ] **Passo 2: Correr e ver falhar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=AdminPortfolioControllerTest
```

Esperado: `editsAHiddenProject` falha (compilação, por `findBySlug` ainda não existir no
repositório).

- [ ] **Passo 3: Método novo no repositório**

Em `ProjectRepository`, a seguir a `findBySlugAndHiddenFalse`:

```java
    /** Inclui os escondidos — o painel tem de os poder editar para os voltar a mostrar. */
    Optional<Project> findBySlug(String slug);
```

- [ ] **Passo 4: DTO de resposta do painel**

`ProjectAdminDto.java`:

```java
package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Project;
import com.cardosos.portfolio.domain.ProjectStatus;

import java.time.Instant;

/** O painel vê tudo o que pode editar, mais o que precisa para se orientar. */
public record ProjectAdminDto(
        String slug, String name, String primaryLanguage, int stars, Instant pushedAt,
        boolean featured, boolean hidden, Integer sortOrder, ProjectStatus status,
        String descriptionPt, String descriptionEn, String codeFile, String codeSnippet) {

    public static ProjectAdminDto from(Project p) {
        return new ProjectAdminDto(p.getSlug(), p.getName(), p.getPrimaryLanguage(), p.getStars(),
                p.getPushedAt(), p.isFeatured(), p.isHidden(), p.getSortOrder(), p.getStatus(),
                p.getDescriptionPt(), p.getDescriptionEn(), p.getCodeFile(), p.getCodeSnippet());
    }
}
```

- [ ] **Passo 5: Corpo do `PATCH`**

`ProjectEditRequest.java` passa a:

```java
package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectStatus;
import jakarta.validation.constraints.Size;

/**
 * Campos a null ficam por alterar — é um PATCH, não um PUT. Para limpar um campo de texto
 * envia-se cadeia vazia.
 *
 * O `status` é o enumerado e não texto: um valor desconhecido falha na desserialização e
 * responde 400, em vez de entrar na base de dados e o site mostrar um selo vazio.
 */
public record ProjectEditRequest(
        Boolean featured,
        Boolean hidden,
        Integer sortOrder,
        ProjectStatus status,
        @Size(max = 2000) String descriptionPt,
        @Size(max = 2000) String descriptionEn,
        @Size(max = 200) String codeFile,
        @Size(max = 4000) String codeSnippet) {

    public ProjectEditorial toEditorial() {
        return new ProjectEditorial(featured, hidden, sortOrder, status,
                descriptionPt, descriptionEn, codeFile, codeSnippet);
    }
}
```

- [ ] **Passo 6: Controlador**

No `AdminPortfolioController`, trocar o corpo dos dois métodos:

```java
    /** Inclui os escondidos, ao contrário do endpoint público. */
    @GetMapping("/projects")
    @Transactional(readOnly = true)
    List<ProjectAdminDto> list() {
        return projects.findAll().stream()
                .sorted(java.util.Comparator.comparing(Project::getPushedAt,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .map(ProjectAdminDto::from)
                .toList();
    }

    @PatchMapping("/projects/{slug}")
    @Transactional
    ProjectAdminDto edit(@PathVariable String slug, @Valid @RequestBody ProjectEditRequest request) {
        // findBySlug e nao findBySlugAndHiddenFalse: um projeto escondido tem de continuar
        // editavel, senao esconde-lo era uma viagem so de ida.
        Project project = projects.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projeto não encontrado: " + slug));
        project.applyEditorial(request.toEditorial());
        return ProjectAdminDto.from(project);
    }
```

- [ ] **Passo 7: Correr e ver passar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=AdminPortfolioControllerTest
```

Esperado: 6 testes, 0 falhas.

- [ ] **Passo 8: Commit**

```bash
git add backend/src/main/java/com/cardosos/portfolio backend/src/test/java/com/cardosos/portfolio/web
git commit -m "fix: projeto escondido volta a ser editavel, e o PATCH aceita os campos novos"
```

---

### Tarefa 3: API pública com estado, código e idioma

**Ficheiros:**
- Modificar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectSummaryDto.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectDetailDto.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/web/ProjectController.java`
- Modificar: `backend/src/test/java/com/cardosos/portfolio/web/ProjectControllerTest.java`

**Interfaces:**
- Produz: `GET /api/v1/projects?locale=en` e `GET /api/v1/projects/{slug}?locale=en`.
- Produz: `status`, `codeFile` e `codeSnippet` nos dois DTOs públicos.

- [ ] **Passo 1: Escrever os testes**

Acrescentar a `ProjectControllerTest` (que já tem os `@MockitoBean` do repositório):

```java
    @Test
    void englishLocaleReturnsEnglishDescription() throws Exception {
        Project projeto = new Project(20L, "bilingue");
        projeto.applyEditorial(new ProjectEditorial(null, null, null, null,
                "descrição em português", "description in english", null, null));
        when(projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc())
                .thenReturn(List.of(projeto));

        mockMvc.perform(get("/api/v1/projects?locale=en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].description").value("description in english"));
    }

    @Test
    void fallsBackToPortugueseWhenEnglishIsMissing() throws Exception {
        Project projeto = new Project(21L, "so-pt");
        projeto.applyEditorial(new ProjectEditorial(null, null, null, null,
                "só em português", null, null, null));
        when(projectRepository.findByHiddenFalseOrderBySortOrderAscPushedAtDesc())
                .thenReturn(List.of(projeto));

        mockMvc.perform(get("/api/v1/projects?locale=en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].description").value("só em português"));
    }
```

- [ ] **Passo 2: Correr e ver falhar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=ProjectControllerTest
```

Esperado: falha de compilação no `ProjectEditorial`, ou `description` a devolver o texto
português no primeiro teste.

- [ ] **Passo 3: Escolha da descrição, num sítio só**

No `ProjectSummaryDto`, acrescentar os campos ao registo e o método de escolha:

```java
public record ProjectSummaryDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, boolean featured,
        ProjectStatus status, String codeFile, String codeSnippet) {

    public static ProjectSummaryDto from(Project project, String locale) {
        return new ProjectSummaryDto(project.getSlug(), project.getName(),
                descriptionFor(project, locale), project.getPrimaryLanguage(),
                languageShares(project.getLanguageBytes()), project.getStars(), project.getForks(),
                project.getRepoUrl(), project.getHomepageUrl(), project.getPushedAt(),
                project.isFeatured(), project.getStatus(), project.getCodeFile(),
                project.getCodeSnippet());
    }

    /**
     * Idioma pedido, depois português, depois o que veio do GitHub. Nunca cadeia vazia:
     * um cartão sem descrição é melhor do que um cartão com uma linha em branco.
     */
    static String descriptionFor(Project project, String locale) {
        if ("en".equalsIgnoreCase(locale) && project.getDescriptionEn() != null) {
            return project.getDescriptionEn();
        }
        return project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
    }
}
```

No `ProjectDetailDto`, a mesma ideia: acrescentar `status`, `codeFile` e `codeSnippet` ao
registo, mudar `from(Project project)` para `from(Project project, String locale)` e usar
`ProjectSummaryDto.descriptionFor(project, locale)`.

- [ ] **Passo 4: Parâmetro no controlador**

No `ProjectController`, acrescentar `@RequestParam(required = false) String locale` aos dois
métodos e passá-lo ao `from(...)`. Comentário a explicar a diferença, porque é a armadilha
óbvia:

```java
    // locale (idioma do texto) nao e o mesmo que lang (linguagem de programacao, filtro
    // que ja existia). Nomes parecidos, coisas diferentes.
```

- [ ] **Passo 5: Correr e ver passar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test
```

Esperado: a suíte toda verde. Se `PortfolioApiImplTest` ou os testes de sincronização
falharem, é por chamarem `from(project)` com um argumento — acrescentar o `locale`.

- [ ] **Passo 6: Commit**

```bash
git add backend/src
git commit -m "feat: API publica devolve estado, excerto de codigo e descricao no idioma pedido"
```

---

### Tarefa 4: Formulário no painel, com revalidação ao guardar

**Ficheiros:**
- Criar: `frontend/src/lib/revalidate.ts`
- Modificar: `frontend/src/app/api/revalidate/route.ts`
- Modificar: `frontend/src/app/api/proxy/admin/[...path]/route.ts`
- Criar: `frontend/src/components/admin/ProjectForm.tsx`
- Modificar: `frontend/src/components/admin/AdminPanel.tsx`
- Modificar: `frontend/src/lib/api/types.ts`

**Interfaces:**
- Consome: `PATCH /api/v1/admin/projects/{slug}` e `POST /api/v1/admin/sync/github` (Tarefa 2).
- Produz: `revalidarPaginasDeConteudo()` em `lib/revalidate.ts`, usada pelas duas rotas.
- Produz: `ProjectAdmin` em `lib/api/types.ts` e `<ProjectForm project token onSaved />`.

- [ ] **Passo 1: Extrair a lista de caminhos**

`frontend/src/lib/revalidate.ts`:

```ts
import { revalidatePath } from "next/cache";
import { LOCALES } from "@/lib/i18n/routing";

// As páginas que dependem de dados sincronizados ou editados, em cada língua.
const ROTAS = ["", "/projetos", "/experiencia", "/sobre"] as const;

/**
 * Usada pela rota que o back-end chama depois de sincronizar e pelo proxy do painel
 * depois de uma edição. Sem isto, guardar no painel só se via no site até cinco minutos
 * depois — e quem está a testar conclui que a gravação falhou.
 *
 * @return os caminhos revalidados, para o corpo da resposta
 */
export function revalidarPaginasDeConteudo(): string[] {
  const revalidadas: string[] = [];
  for (const locale of LOCALES) {
    for (const rota of ROTAS) {
      const caminho = `/${locale}${rota}`;
      revalidatePath(caminho);
      revalidadas.push(caminho);
    }
    // "page" porque é rota dinâmica — sem isso o Next revalidaria só o layout.
    revalidatePath(`/${locale}/projetos/[slug]`, "page");
  }
  return revalidadas;
}
```

E `app/api/revalidate/route.ts` passa a usá-la, mantendo a verificação do segredo:

```ts
  const revalidadas = revalidarPaginasDeConteudo();
  return Response.json({ revalidated: true, paths: revalidadas, at: new Date().toISOString() });
```

- [ ] **Passo 2: Proxy aceita `POST` e revalida**

Em `app/api/proxy/admin/[...path]/route.ts`, no `forward`, depois de ter a resposta:

```ts
    const text = await res.text();

    // Guardar sem revalidar deixa o site a mostrar o conteudo antigo durante minutos.
    // Quem revalida e esta rota, no servidor: o REVALIDATE_SECRET nunca vai ao browser.
    if (res.ok && method !== "GET") {
      revalidarPaginasDeConteudo();
    }

    return new Response(text || null, {
```

E acrescentar o verbo que faltava, para o botão de sincronizar:

```ts
export async function POST(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "POST");
}
```

- [ ] **Passo 3: Tipo do projeto no painel**

Em `frontend/src/lib/api/types.ts`:

```ts
export type ProjectStatus = "DONE" | "IN_PROGRESS" | "STARTING" | "PENDING";

/** O que o painel vê: tudo o que pode editar, mais o que precisa para se orientar. */
export type ProjectAdmin = {
  slug: string;
  name: string;
  primaryLanguage: string | null;
  stars: number;
  pushedAt: string | null;
  featured: boolean;
  hidden: boolean;
  sortOrder: number | null;
  status: ProjectStatus | null;
  descriptionPt: string | null;
  descriptionEn: string | null;
  codeFile: string | null;
  codeSnippet: string | null;
};
```

E `ProjectSummary` ganha `status: ProjectStatus | null`, `codeFile: string | null` e
`codeSnippet: string | null` — a Tarefa 5 usa-os.

- [ ] **Passo 4: O formulário**

`frontend/src/components/admin/ProjectForm.tsx`:

```tsx
"use client";

import { useState } from "react";
import type { ProjectAdmin, ProjectStatus } from "@/lib/api/types";

const ESTADOS: { valor: ProjectStatus | ""; texto: string }[] = [
  { valor: "", texto: "Sem estado" },
  { valor: "DONE", texto: "Terminado" },
  { valor: "IN_PROGRESS", texto: "Em progresso" },
  { valor: "STARTING", texto: "Em início" },
  { valor: "PENDING", texto: "Pendente" },
];

const campo =
  "w-full rounded-chip border border-hairline-strong bg-surface px-3 py-2 font-body text-[14px] text-ink";
const rotulo = "mb-1 block font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint";

export function ProjectForm({
  project,
  token,
  onSaved,
}: {
  project: ProjectAdmin;
  token: string;
  onSaved: () => void;
}) {
  const [estado, setEstado] = useState<ProjectStatus | "">(project.status ?? "");
  const [privado, setPrivado] = useState(project.hidden);
  const [destaque, setDestaque] = useState(project.featured);
  const [descricaoPt, setDescricaoPt] = useState(project.descriptionPt ?? "");
  const [descricaoEn, setDescricaoEn] = useState(project.descriptionEn ?? "");
  const [ficheiro, setFicheiro] = useState(project.codeFile ?? "");
  const [excerto, setExcerto] = useState(project.codeSnippet ?? "");
  const [aGuardar, setAGuardar] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function guardar() {
    setAGuardar(true);
    setErro(null);
    const res = await fetch(`/api/proxy/admin/projects/${project.slug}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      // Cadeia vazia limpa o campo; e por isso que se envia "" e nao null.
      body: JSON.stringify({
        status: estado === "" ? null : estado,
        hidden: privado,
        featured: destaque,
        descriptionPt: descricaoPt,
        descriptionEn: descricaoEn,
        codeFile: ficheiro,
        codeSnippet: excerto,
      }),
    });
    setAGuardar(false);
    if (!res.ok) {
      setErro("Não foi possível guardar.");
      return;
    }
    onSaved();
  }

  return (
    <div className="mt-4 flex flex-col gap-4 border-l-2 border-hairline-strong pl-4">
      <div className="flex flex-wrap gap-4">
        <label className="min-w-[180px]">
          <span className={rotulo}>Estado</span>
          <select className={campo} value={estado} onChange={(e) => setEstado(e.target.value as ProjectStatus | "")}>
            {ESTADOS.map((opcao) => (
              <option key={opcao.valor} value={opcao.valor}>
                {opcao.texto}
              </option>
            ))}
          </select>
        </label>

        <label className="flex items-center gap-2 self-end pb-2 font-body text-[14px]">
          <input type="checkbox" checked={privado} onChange={(e) => setPrivado(e.target.checked)} />
          Privado (sai do site)
        </label>

        <label className="flex items-center gap-2 self-end pb-2 font-body text-[14px]">
          <input type="checkbox" checked={destaque} onChange={(e) => setDestaque(e.target.checked)} />
          Destacado
        </label>
      </div>

      <label>
        <span className={rotulo}>Descrição (PT)</span>
        <textarea className={campo} rows={2} maxLength={2000} value={descricaoPt}
                  onChange={(e) => setDescricaoPt(e.target.value)} />
      </label>

      <label>
        <span className={rotulo}>Descrição (EN)</span>
        <textarea className={campo} rows={2} maxLength={2000} value={descricaoEn}
                  onChange={(e) => setDescricaoEn(e.target.value)} />
      </label>

      <label>
        <span className={rotulo}>Ficheiro do excerto</span>
        <input className={campo} maxLength={200} value={ficheiro} placeholder="web/SystemStatusController.java"
               onChange={(e) => setFicheiro(e.target.value)} />
      </label>

      <label>
        <span className={rotulo}>Excerto de código</span>
        <textarea className={`${campo} font-mono text-[13px]`} rows={6} maxLength={4000} value={excerto}
                  onChange={(e) => setExcerto(e.target.value)} />
      </label>

      {erro && <p role="alert" className="font-body text-[14px] text-fault">{erro}</p>}

      <div>
        <button type="button" onClick={guardar} disabled={aGuardar}
                className="rounded-pill border border-ink bg-ink px-4 py-2 font-body text-[13px] font-medium text-paper disabled:opacity-60">
          {aGuardar ? "A guardar…" : "Guardar"}
        </button>
      </div>
    </div>
  );
}
```

- [ ] **Passo 5: Lista, ordem e sincronizar no `AdminPanel`**

No `AdminPanel`, trocar `ProjectSummary` por `ProjectAdmin`, guardar qual a linha aberta, e
substituir o botão único por um resumo com o estado. As setas de ordem enviam
`sortOrder` (é o RF-02):

```tsx
  const [aberto, setAberto] = useState<string | null>(null);

  async function mover(project: ProjectAdmin, delta: number) {
    if (!token) return;
    const atual = project.sortOrder ?? 0;
    const res = await fetch(`/api/proxy/admin/projects/${project.slug}`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ sortOrder: atual + delta }),
    });
    if (!res.ok) {
      setError("Não foi possível guardar a ordem.");
      return;
    }
    load(token);
  }

  async function sincronizar() {
    if (!token) return;
    const res = await fetch("/api/proxy/admin/sync/github", {
      method: "POST",
      headers: { Authorization: `Bearer ${token}` },
    });
    setError(res.ok ? null : "Não foi possível pedir a sincronização.");
    if (res.ok) load(token);
  }
```

E cada linha da lista passa a:

```tsx
          <li key={project.slug} className="border-t border-hairline py-4">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <div>
                <p className="font-display text-[17px] font-semibold">{project.name}</p>
                <p className="font-mono text-mono-data text-ink-faint">
                  ★ {project.stars} · {project.primaryLanguage ?? "—"}
                  {project.status ? ` · ${project.status}` : " · sem estado"}
                  {project.hidden && " · privado"}
                  {project.featured && " · destacado"}
                </p>
              </div>
              <div className="flex gap-2">
                <button type="button" onClick={() => mover(project, -1)} aria-label={`Subir ${project.name}`}
                        className="rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]">↑</button>
                <button type="button" onClick={() => mover(project, 1)} aria-label={`Descer ${project.name}`}
                        className="rounded-pill border border-hairline-strong px-3 py-2 font-body text-[13px]">↓</button>
                <button type="button" onClick={() => setAberto(aberto === project.slug ? null : project.slug)}
                        aria-expanded={aberto === project.slug}
                        className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium">
                  {aberto === project.slug ? "Fechar" : "Editar"}
                </button>
              </div>
            </div>

            {aberto === project.slug && token && (
              <ProjectForm project={project} token={token} onSaved={() => load(token)} />
            )}
          </li>
```

O botão de sincronizar vai ao lado do "Sair":

```tsx
        <button type="button" onClick={sincronizar}
                className="rounded-pill border border-hairline-strong px-4 py-2 font-body text-[13px] font-medium text-ink hover:border-ink">
          Sincronizar agora
        </button>
```

- [ ] **Passo 6: Tipos e build**

```bash
cd frontend && npx tsc --noEmit && npm run build
```

- [ ] **Passo 7: Verificar no browser**

Com o back-end reconstruído (`docker compose up -d --build backend`) e o
`npm run dev --prefix frontend` a correr, entrar em `/admin` e:

1. Abrir um projeto, marcar **Privado**, guardar.
2. Ir a `/pt/projetos` e confirmar que **desapareceu logo**, sem esperar cinco minutos.
3. Voltar ao painel — o projeto continua na lista — e desmarcar **Privado**.
4. Confirmar que voltou ao site. Este é o passo que hoje seria impossível.

- [ ] **Passo 8: Commit**

```bash
git add frontend/src
git commit -m "feat: painel edita estado, visibilidade, ordem, descricoes e excerto de codigo"
```

---

### Tarefa 5: Site público e remoção do ficheiro estático

**Ficheiros:**
- Modificar: `frontend/src/components/portfolio/ProjectCard.tsx`, `ProjectGrid.tsx`
- Modificar: `frontend/src/components/landing/ProjectsSection.tsx`
- Modificar: `frontend/src/components/portfolio/ProjectsIndex.tsx`
- Modificar: `frontend/src/lib/i18n/dictionary.ts`
- Modificar: `frontend/src/lib/api/client.ts` e as páginas que chamam `getProjects`
- Apagar: `frontend/src/lib/data/projectEditorial.ts`
- Modificar: `docs/ESTADO.md`, `docs/PENDENTES.md`

**Interfaces:**
- Consome: `status`, `codeFile`, `codeSnippet` do `ProjectSummary` (Tarefas 3 e 4).

- [ ] **Passo 1: Chaves dos estados no dicionário**

Em `pt.projects`, substituir `filters` e `badges` por:

```ts
      filters: { all: "Todos", DONE: "Terminados", IN_PROGRESS: "Em progresso", STARTING: "Em início", PENDING: "Pendentes" },
      badges: { DONE: "Terminado", IN_PROGRESS: "Em progresso", STARTING: "Em início", PENDING: "Pendente" },
```

E em `en.projects`:

```ts
      filters: { all: "All", DONE: "Shipped", IN_PROGRESS: "In progress", STARTING: "Starting", PENDING: "Pending" },
      badges: { DONE: "Shipped", IN_PROGRESS: "In progress", STARTING: "Starting", PENDING: "Pending" },
```

- [ ] **Passo 2: O idioma chega à API**

Em `lib/api/client.ts`:

```ts
export function getProjects(params: { featured?: boolean; limit?: number; locale?: string } = {}) {
  const query = new URLSearchParams();
  if (params.featured) query.set("featured", "true");
  if (params.limit) query.set("limit", String(params.limit));
  if (params.locale) query.set("locale", params.locale);
  const qs = query.toString();
  return apiFetch<ProjectSummary[]>(`/projects${qs ? `?${qs}` : ""}`, 300);
}

export function getProjectBySlug(slug: string, locale?: string) {
  const qs = locale ? `?locale=${locale}` : "";
  return apiFetch<ProjectDetail>(`/projects/${slug}${qs}`, 300);
}
```

E as páginas passam o `locale` que já têm em `params`. Em
`app/(site)/[locale]/projetos/page.tsx`:

```tsx
export default async function ProjectsIndexPage({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const result = await getProjects({ locale });
  return <ProjectsIndex projects={result.ok ? result.data : []} unavailable={isUnreachable(result)} />;
}
```

O mesmo em `[locale]/page.tsx` (`getProjects({ limit: 6, locale })`) e em
`[locale]/projetos/[slug]/page.tsx` (`getProjectBySlug(slug, locale)`).

- [ ] **Passo 3: O cartão lê da API**

Em `ProjectCard.tsx`: apagar o import de `editorialFor` e a linha `const editorial = …`, e
trocar as condições:

```tsx
  const temPainel = Boolean(project.codeFile && project.codeSnippet);
  const selo = project.status ? badges[project.status] : null;
```

O bloco escuro passa a depender de `temPainel`, e usa `project.codeFile` e
`project.codeSnippet`. O selo dentro do painel só aparece com `selo`.

E, quando não há painel, o selo passa a viver no corpo do cartão, logo antes do título:

```tsx
        {!temPainel && selo && (
          <span className="mb-2 inline-block rounded-chip border border-hairline-strong px-2 py-[5px] font-mono text-[9px] font-medium uppercase tracking-[0.1em] text-ink-faint">
            {selo}
          </span>
        )}
```

O tipo de `badges` deixa de ser `{ done, wip }` e passa a
`Record<ProjectStatus, string>` — no `ProjectCard` e no `ProjectGrid`.

- [ ] **Passo 4: Filtros pelos quatro estados**

Em `ProjectsSection.tsx`:

```tsx
type Filter = "all" | ProjectStatus;

const FILTROS: Filter[] = ["all", "DONE", "IN_PROGRESS", "STARTING", "PENDING"];

  const visible = filter === "all" ? projects : projects.filter((p) => p.status === filter);
```

O `editorialFor` sai dos imports. Em `ProjectsIndex.tsx`, a mesma barra de filtros: a página
`/projetos` não tinha nenhuma, e com estados passa a fazer sentido ter.

- [ ] **Passo 5: Apagar o ficheiro estático**

```bash
rm frontend/src/lib/data/projectEditorial.ts
grep -rn "projectEditorial\|editorialFor" frontend/src
```

Esperado do `grep`: sem resultados. A migração `V16` já transportou o conteúdo do `cardosos`
para a base de dados na Tarefa 1 — confirmar em `/pt/projetos` que o painel de código
continua lá antes de dar isto por fechado.

- [ ] **Passo 6: Tipos, lint e build**

```bash
cd frontend && npx tsc --noEmit && npm run lint; npm run build
```

Esperado: `tsc` limpo, build limpo, e no lint apenas os três erros de
`react-hooks/set-state-in-effect` que já existiam em `AdminPanel.tsx` e `MessagesPanel.tsx`.

- [ ] **Passo 7: Verificação no browser, nas duas línguas**

1. Marcar os quatro estados em projetos diferentes pelo painel.
2. `/pt` e `/pt/projetos`: selos certos, filtros a filtrar, e o cartão sem excerto a mostrar
   o selo no corpo.
3. `/en` e `/en/projetos`: os mesmos selos em inglês.
4. Escrever descrição em PT e EN num projeto e confirmar que cada língua mostra a sua.
5. Consola sem erros.

- [ ] **Passo 8: Documentação**

Em `docs/PENDENTES.md`: o RF-02 passa a cumprido (a ordenação existe no painel), e a entrada
1.3 perde a referência ao `projectEditorial.ts`. Em `docs/ESTADO.md`, a linha do painel passa
a dizer o que ele faz agora.

- [ ] **Passo 9: Commit**

```bash
git add frontend/src docs
git commit -m "feat: selos e filtros por estado, com o painel de codigo vindo da base de dados"
```

---

## Desvios ao Documento Técnico e ao Documento de Design

- **§6.6 previa `shadcn` no painel.** A biblioteca foi removida a 2026-08-16 por estar órfã
  (`PENDENTES.md` 1.1). O formulário usa Tailwind direto, como o resto do painel.
- **O Documento de Design tinha dois estados** ("Feito" e "A explorar"). Passam a quatro, por
  decisão do David a 2026-08-27. A página `/projetos`, que não tinha filtros, passa a ter os
  mesmos da capa.
- **Sem realce de sintaxe** no excerto de código, como hoje. O §6.3 pede `shiki` no detalhe do
  projeto; isso é outro trabalho e não muda com esta alteração.
