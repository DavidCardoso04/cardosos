# Painel de perfil e stack — plano de implementação

> **Para quem executa:** tarefas por ordem, uma de cada vez, com um commit por tarefa.

**Objetivo:** tirar do código o texto que o site diz sobre o David — cargo, linha do hero,
biografia, base, disponibilidade, línguas, legenda da fotografia — e dar CRUD à stack.

**Arquitetura:** tabela `portfolio_profile` de linha única com pares PT/EN, servida por
`GET /api/v1/profile?locale=` já resolvida no idioma pedido. Os componentes recebem o perfil
por props; os rótulos continuam no dicionário. A stack ganha os quatro verbos no `/admin`.

**Stack:** Spring Boot com Flyway e Modulith, Next 16, Tailwind v4.

**Especificação:** `docs/superpowers/specs/2026-08-28-admin-perfil-e-stack-design.md`

## Progresso

- [x] Tarefa 1 — tabela, domínio e semente · `e975950`
- [x] Tarefa 2 — API pública e de administração do perfil · `2114358`
- [x] Tarefa 3 — CRUD da stack · `97cfcc8`
- [x] Tarefa 4 — o site lê o perfil da API · `35e2cbd`
- [x] Tarefa 5 — separador Perfil no painel · `2797e51`

**Corrigido durante a execução:**

- A fixture dos testes teve de ficar em `portfolio/domain` (`ProfileFixture`), e não no
  pacote dos controladores: o construtor do `Profile` é protegido, exigência do JPA que não
  vale a pena furar só para testar.
- Os dois painéis novos usam guarda de cancelamento no efeito de leitura, em vez do padrão
  `useCallback` + `useEffect` do resto do painel. O `void carregar()` **não** satisfaz a
  regra `react-hooks/set-state-in-effect`; a guarda satisfaz, e ainda impede que uma
  resposta atrasada escreva num componente desmontado.
- Comparar o texto renderizado por `curl` na consola do Windows **não prova nada**: as
  frases com acentos chegam corrompidas ao comparador e dão falso negativo. A comparação
  fez-se no browser, que é UTF-8.

## Restrições globais

- **A semente copia o `dictionary.ts` à letra.** Depois da migração, o site tem de mostrar
  texto indistinguível do de antes.
- **PT e EN em todos os campos de texto.** Campo inglês vazio cai para o português.
- **`null` não mexe, cadeia vazia limpa** — a mesma semântica do `PATCH` dos projetos.
- **Rótulos ficam no dicionário; valores vêm da API.**
- **Testes de autorização levam `@Import(SecurityConfig.class)`.**
- `./mvnw test` precisa de `JWT_SECRET` no ambiente.

## Ficheiros

| Ficheiro | Responsabilidade |
|---|---|
| `db/migration/V17__profile.sql` | tabela de linha única e semente |
| `portfolio/domain/Profile.java` | entidade, com `applyEdit` |
| `portfolio/domain/ProfileRepository.java` | leitura da linha única |
| `portfolio/web/ProfileController.java` | `GET /api/v1/profile` |
| `portfolio/web/AdminProfileController.java` | `GET` e `PATCH` de administração |
| `portfolio/web/AdminStackController.java` | CRUD da stack |
| `portfolio/web/dto/ProfileDto.java`, `ProfileAdminDto.java`, `ProfileEditRequest.java` | contratos |
| `portfolio/web/dto/StackItemAdminDto.java`, `StackEditRequest.java`, `StackCreateRequest.java` | contratos da stack |
| `frontend/src/lib/api/client.ts`, `types.ts` | `getProfile(locale)` e tipos |
| `frontend/src/components/landing/Hero.tsx`, `AboutSection.tsx` | recebem o perfil |
| `frontend/src/components/about/AboutDetail.tsx`, `QuickFacts.tsx` | idem |
| `frontend/src/components/admin/ProfilePanel.tsx`, `StackPanel.tsx` | ecrãs novos |
| `frontend/src/lib/i18n/dictionary.ts` | perde as chaves de conteúdo, mantém rótulos |

---

### Tarefa 1: Tabela, domínio e semente

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V17__profile.sql`
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/Profile.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/ProfileEdit.java`
- Criar: `backend/src/main/java/com/cardosos/portfolio/domain/ProfileRepository.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/domain/ProfileRepositoryTest.java`

**Interfaces:**
- Produz: `Profile` com getters por campo e `applyEdit(ProfileEdit)`.
- Produz: `ProfileRepository.carregar()` → `Optional<Profile>`.

- [ ] **Passo 1: Teste da linha única e da semente**

```java
package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class ProfileRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    ProfileRepository perfis;

    /** A migracao semeia o texto que estava no dicionario — o site nao pode ficar mudo. */
    @Test
    void migrationSeedsTheProfile() {
        Profile perfil = perfis.carregar().orElseThrow();

        assertThat(perfil.getRolePt()).isEqualTo("Application Support & Development");
        assertThat(perfil.getBasePt()).isEqualTo("Lisboa, Portugal");
        assertThat(perfil.getAvailabilityPt()).isEqualTo("Aberto a conversas e propostas");
        assertThat(perfil.getLanguagesPt()).isEqualTo("Português nativo · Inglês C1");
        assertThat(perfil.getBioPt()).contains("Estudante do 3.º ano");
        assertThat(perfil.getBioEn()).contains("Third-year student");
    }

    @Test
    void editLeavesNullFieldsUntouched() {
        Profile perfil = perfis.carregar().orElseThrow();
        String baseAntes = perfil.getBasePt();

        perfil.applyEdit(new ProfileEdit(null, null, null, null, null, null, null, null,
                null, null, null, null, "Indisponível até janeiro", null, null, null, null, null, null, null));

        assertThat(perfil.getBasePt()).isEqualTo(baseAntes);
        assertThat(perfil.getAvailabilityPt()).isEqualTo("Indisponível até janeiro");
    }
}
```

- [ ] **Passo 2: Correr e ver falhar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=ProfileRepositoryTest
```

Esperado: `cannot find symbol: class ProfileRepository`.

- [ ] **Passo 3: Migração**

`V17__profile.sql`. O texto vem do `dictionary.ts`, copiado à letra:

```sql
-- Linha unica garantida pela base de dados, nao por convencao: o check impede que
-- alguem insira um segundo perfil e o site passe a ter duas verdades.
create table portfolio_profile (
    id                smallint primary key default 1 check (id = 1),
    role_pt           varchar(160) not null,
    role_en           varchar(160) not null,
    hero_line_pt      text         not null,
    hero_line_en      text         not null,
    bio_pt            text         not null,
    bio_en            text         not null,
    about_lead_pt     text         not null,
    about_lead_en     text         not null,
    base_pt           varchar(120) not null,
    base_en           varchar(120) not null,
    availability_pt   varchar(160) not null,
    availability_en   varchar(160) not null,
    languages_pt      varchar(160) not null,
    languages_en      varchar(160) not null,
    photo_caption_pt  varchar(160) not null,
    photo_caption_en  varchar(160) not null,
    photo_alt_pt      varchar(200) not null,
    photo_alt_en      varchar(200) not null,
    github_url        text         not null,
    linkedin_url      text         not null,
    updated_at        timestamptz  not null default now()
);

insert into portfolio_profile (
    id, role_pt, role_en, hero_line_pt, hero_line_en, bio_pt, bio_en,
    about_lead_pt, about_lead_en, base_pt, base_en, availability_pt, availability_en,
    languages_pt, languages_en, photo_caption_pt, photo_caption_en,
    photo_alt_pt, photo_alt_en, github_url, linkedin_url
) values (
    1,
    'Application Support & Development',
    'Application Support & Development',
    'Mantenho aplicações de pé num banco e construo as ferramentas internas que faltam. Back-end com Java é onde me sinto melhor.',
    'I keep applications running at a bank and build the internal tools that are missing. Back-end with Java is where I am most at home.',
    $bio$Estudante do 3.º ano de Gestão de Sistemas e Computação, em horário pós-laboral. A experiência prática veio do percurso académico, de dois estágios e de uma academia de desenvolvimento.

Hoje faço suporte e desenvolvimento aplicacional em contexto bancário — diagnosticar o que falhou, corrigir, e perceber porque aconteceu. O meu forte é back-end com Java, e procuro projetos que me obriguem a consolidar o que sei.

Este site é um desses projetos. Não é uma página estática: lê-se a si próprio — os projetos, as linguagens e o percurso vêm de APIs e da base de dados, não de texto que escrevi há seis meses.$bio$,
    $bioen$Third-year student of Systems Management and Computing, studying in the evenings. The hands-on experience came from coursework, two internships and a development academy.

Today I do application support and development in banking — diagnose what broke, fix it, and understand why it happened. Back-end with Java is my strength, and I look for projects that force me to consolidate what I know.

This site is one of those projects. It is not a static page: it reads itself — the projects, the languages and the track record come from APIs and the database, not from copy I wrote six months ago.$bioen$,
    'Estudante de Gestão de Sistemas e Computação. Back-end com Java, e suporte aplicacional em contexto bancário.',
    'Systems Management and Computing student. Back-end with Java, and application support in banking.',
    'Lisboa, Portugal', 'Lisbon, Portugal',
    'Aberto a conversas e propostas', 'Open to conversations and offers',
    'Português nativo · Inglês C1', 'Portuguese native · English C1',
    'david cardoso · lisboa', 'david cardoso · lisbon',
    'Retrato de David Cardoso', 'Portrait of David Cardoso',
    'https://github.com/DavidCardoso04',
    'https://www.linkedin.com/in/david-cardoso04'
);
```

- [ ] **Passo 4: Entidade, registo de edição e repositório**

`ProfileEdit.java` — vinte campos, todos opcionais:

```java
package com.cardosos.portfolio.domain;

/** Campo a null fica por alterar; cadeia vazia nao e aceite nos campos obrigatorios. */
public record ProfileEdit(
        String rolePt, String roleEn,
        String heroLinePt, String heroLineEn,
        String bioPt, String bioEn,
        String aboutLeadPt, String aboutLeadEn,
        String basePt, String baseEn,
        String availabilityPt, String availabilityEn,
        String languagesPt, String languagesEn,
        String photoCaptionPt, String photoCaptionEn,
        String photoAltPt, String photoAltEn,
        String githubUrl, String linkedinUrl) {
}
```

`Profile.java` — entidade com os campos da tabela, getters, e:

```java
    /**
     * Todos os campos sao obrigatorios na base de dados, portanto aqui cadeia em branco
     * nao limpa nada: ignora-se. Um perfil sem cargo deixava o hero mudo.
     */
    public void applyEdit(ProfileEdit e) {
        this.rolePt = ouAnterior(e.rolePt(), this.rolePt);
        this.roleEn = ouAnterior(e.roleEn(), this.roleEn);
        this.heroLinePt = ouAnterior(e.heroLinePt(), this.heroLinePt);
        this.heroLineEn = ouAnterior(e.heroLineEn(), this.heroLineEn);
        this.bioPt = ouAnterior(e.bioPt(), this.bioPt);
        this.bioEn = ouAnterior(e.bioEn(), this.bioEn);
        this.aboutLeadPt = ouAnterior(e.aboutLeadPt(), this.aboutLeadPt);
        this.aboutLeadEn = ouAnterior(e.aboutLeadEn(), this.aboutLeadEn);
        this.basePt = ouAnterior(e.basePt(), this.basePt);
        this.baseEn = ouAnterior(e.baseEn(), this.baseEn);
        this.availabilityPt = ouAnterior(e.availabilityPt(), this.availabilityPt);
        this.availabilityEn = ouAnterior(e.availabilityEn(), this.availabilityEn);
        this.languagesPt = ouAnterior(e.languagesPt(), this.languagesPt);
        this.languagesEn = ouAnterior(e.languagesEn(), this.languagesEn);
        this.photoCaptionPt = ouAnterior(e.photoCaptionPt(), this.photoCaptionPt);
        this.photoCaptionEn = ouAnterior(e.photoCaptionEn(), this.photoCaptionEn);
        this.photoAltPt = ouAnterior(e.photoAltPt(), this.photoAltPt);
        this.photoAltEn = ouAnterior(e.photoAltEn(), this.photoAltEn);
        this.githubUrl = ouAnterior(e.githubUrl(), this.githubUrl);
        this.linkedinUrl = ouAnterior(e.linkedinUrl(), this.linkedinUrl);
    }

    private static String ouAnterior(String novo, String anterior) {
        return novo == null || novo.isBlank() ? anterior : novo;
    }
```

`ProfileRepository.java`:

```java
package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Short> {

    /** Ha uma linha so, e o id dela e 1 — garantido pelo check da migracao V17. */
    default Optional<Profile> carregar() {
        return findById((short) 1);
    }
}
```

- [ ] **Passo 5: Correr e ver passar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest=ProfileRepositoryTest
```

- [ ] **Passo 6: Commit**

```bash
git add backend/src
git commit -m "feat: tabela de perfil com o texto que estava no dicionario"
```

---

### Tarefa 2: API pública e de administração do perfil

**Ficheiros:**
- Criar: `portfolio/web/ProfileController.java`, `portfolio/web/AdminProfileController.java`
- Criar: `portfolio/web/dto/ProfileDto.java`, `ProfileAdminDto.java`, `ProfileEditRequest.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/web/ProfileControllerTest.java`, `AdminProfileControllerTest.java`

**Interfaces:**
- Produz: `GET /api/v1/profile?locale=`, `GET /api/v1/admin/profile`, `PATCH /api/v1/admin/profile`.
- `ProfileDto(role, heroLine, bio, aboutLead, base, availability, languages, photoCaption, photoAlt, githubUrl, linkedinUrl)` — já resolvido no idioma.

- [ ] **Passo 1: Testes**

`ProfileControllerTest` (`@WebMvcTest(ProfileController.class)`, `@MockitoBean ProfileRepository`):

```java
    @Test
    void returnsPortugueseByDefault() throws Exception {
        when(perfis.carregar()).thenReturn(Optional.of(perfilDeTeste()));

        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.base").value("Lisboa, Portugal"));
    }

    @Test
    void returnsEnglishWhenAsked() throws Exception {
        when(perfis.carregar()).thenReturn(Optional.of(perfilDeTeste()));

        mockMvc.perform(get("/api/v1/profile?locale=en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.base").value("Lisbon, Portugal"));
    }

    /** Sem linha na tabela, o site tem de saber que nao conseguiu ler — nao inventar. */
    @Test
    void answers404WhenThereIsNoProfile() throws Exception {
        when(perfis.carregar()).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isNotFound());
    }
```

`AdminProfileControllerTest` (`@Import(SecurityConfig.class)`):

```java
    @Test
    void rejectsPatchWithoutToken() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePt\":\"Porto\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void savesWithAdminRole() throws Exception {
        Profile perfil = perfilDeTeste();
        when(perfis.carregar()).thenReturn(Optional.of(perfil));

        mockMvc.perform(patch("/api/v1/admin/profile")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"availabilityPt\":\"Indisponível até janeiro\"}"))
                .andExpect(status().isOk());

        assertThat(perfil.getAvailabilityPt()).isEqualTo("Indisponível até janeiro");
        assertThat(perfil.getBasePt()).isEqualTo("Lisboa, Portugal");
    }
```

- [ ] **Passo 2: Correr e ver falhar**

```bash
cd backend && export JWT_SECRET=$(grep '^JWT_SECRET=' ../.env | cut -d= -f2-) && ./mvnw -B test -Dtest='ProfileControllerTest,AdminProfileControllerTest'
```

- [ ] **Passo 3: DTO público**

```java
package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Profile;

/** Ja resolvido no idioma pedido: o site nao tem de saber que existem dois. */
public record ProfileDto(
        String role, String heroLine, String bio, String aboutLead, String base,
        String availability, String languages, String photoCaption, String photoAlt,
        String githubUrl, String linkedinUrl) {

    public static ProfileDto from(Profile p, String locale) {
        boolean en = "en".equalsIgnoreCase(locale);
        return new ProfileDto(
                escolher(en, p.getRoleEn(), p.getRolePt()),
                escolher(en, p.getHeroLineEn(), p.getHeroLinePt()),
                escolher(en, p.getBioEn(), p.getBioPt()),
                escolher(en, p.getAboutLeadEn(), p.getAboutLeadPt()),
                escolher(en, p.getBaseEn(), p.getBasePt()),
                escolher(en, p.getAvailabilityEn(), p.getAvailabilityPt()),
                escolher(en, p.getLanguagesEn(), p.getLanguagesPt()),
                escolher(en, p.getPhotoCaptionEn(), p.getPhotoCaptionPt()),
                escolher(en, p.getPhotoAltEn(), p.getPhotoAltPt()),
                p.getGithubUrl(), p.getLinkedinUrl());
    }

    /** Ingles vazio cai para portugues: melhor a lingua errada do que um espaco em branco. */
    private static String escolher(boolean en, String ingles, String portugues) {
        return en && ingles != null && !ingles.isBlank() ? ingles : portugues;
    }
}
```

`ProfileAdminDto` devolve os vinte campos como estão. `ProfileEditRequest` tem os mesmos
vinte, todos opcionais, com `@Size` a condizer com a tabela, e um `toEdit()` que devolve o
`ProfileEdit`.

- [ ] **Passo 4: Controladores**

```java
@RestController
public class ProfileController {

    private final ProfileRepository perfis;

    ProfileController(ProfileRepository perfis) {
        this.perfis = perfis;
    }

    @GetMapping("/api/v1/profile")
    @Transactional(readOnly = true)
    public ApiEnvelope<ProfileDto> get(@RequestParam(required = false) String locale) {
        Profile perfil = perfis.carregar()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil por preencher"));
        return ApiEnvelope.of(ProfileDto.from(perfil, locale), "EDITORIAL", perfil.getUpdatedAt());
    }
}
```

E `AdminProfileController` com `GET` e `PATCH` sob `/api/v1/admin/profile`, a devolver
`ProfileAdminDto`.

- [ ] **Passo 5: Correr e ver passar**, depois a suíte toda.

- [ ] **Passo 6: Commit**

```bash
git add backend/src
git commit -m "feat: API do perfil, publica por idioma e editavel no painel"
```

---

### Tarefa 3: CRUD da stack

**Ficheiros:**
- Criar: `portfolio/web/AdminStackController.java`
- Criar: `portfolio/web/dto/StackItemAdminDto.java`, `StackCreateRequest.java`, `StackEditRequest.java`
- Modificar: `portfolio/domain/TechStackItem.java` (métodos de edição), `TechStackRepository.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/web/AdminStackControllerTest.java`

**Interfaces:**
- Produz: `GET/POST /api/v1/admin/stack`, `PATCH/DELETE /api/v1/admin/stack/{id}`.

- [ ] **Passo 1: Testes**

```java
    @Test
    void createsAnItem() throws Exception {
        mockMvc.perform(post("/api/v1/admin/stack")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kafka\",\"category\":\"TOOL\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsUnknownCategory() throws Exception {
        mockMvc.perform(post("/api/v1/admin/stack")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kafka\",\"category\":\"MENSAGERIA\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateName() throws Exception {
        when(stack.existsByNameIgnoreCase("Java")).thenReturn(true);

        mockMvc.perform(post("/api/v1/admin/stack")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\",\"category\":\"LANGUAGE\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void requiresAdminToDelete() throws Exception {
        mockMvc.perform(delete("/api/v1/admin/stack/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }
```

- [ ] **Passo 2: Correr e ver falhar.**

- [ ] **Passo 3: Categoria validada, nome único**

A categoria entra como enumerado `StackCategory` (`LANGUAGE`, `FRAMEWORK`, `DATABASE`,
`TOOL`, `CLOUD`) — valor desconhecido dá `400` na desserialização, como nos projetos.

No repositório: `boolean existsByNameIgnoreCase(String name);`

No controlador, `409` quando já existe:

```java
        if (stack.existsByNameIgnoreCase(request.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe: " + request.name());
        }
```

- [ ] **Passo 4: Correr, e depois a suíte toda.**

- [ ] **Passo 5: Commit**

```bash
git add backend/src
git commit -m "feat: CRUD da stack no painel, com categoria validada e nome unico"
```

---

### Tarefa 4: O site lê o perfil da API

**Ficheiros:**
- Modificar: `frontend/src/lib/api/types.ts`, `client.ts`
- Modificar: `Hero.tsx`, `AboutSection.tsx`, `SocialChips.tsx`
- Modificar: `about/AboutDetail.tsx`, `about/QuickFacts.tsx`, `about/Portrait.tsx`
- Modificar: as páginas `[locale]/page.tsx`, `[locale]/sobre/page.tsx`, `[locale]/layout.tsx`
- Modificar: `frontend/src/lib/i18n/dictionary.ts`

**Interfaces:**
- Consome: `GET /api/v1/profile?locale=` (Tarefa 2).
- Produz: `getProfile(locale)` e o tipo `Profile` no cliente.

- [ ] **Passo 1: Tipo e chamada**

```ts
export type Profile = {
  role: string;
  heroLine: string;
  bio: string;
  aboutLead: string;
  base: string;
  availability: string;
  languages: string;
  photoCaption: string;
  photoAlt: string;
  githubUrl: string;
  linkedinUrl: string;
};
```

```ts
export function getProfile(locale?: string) {
  const qs = locale ? `?locale=${locale}` : "";
  return apiFetch<Profile>(`/profile${qs}`, 300);
}
```

- [ ] **Passo 2: Componentes recebem o perfil**

`Hero` passa a `{ profile }: { profile: Profile | null }`. O nome fica sempre; o cargo e a
linha só aparecem com perfil, e sem ele entra o `SourceUnavailable`:

```tsx
        <div className="max-w-[420px] flex-[1_1_320px]">
          {profile ? (
            <>
              <h2 className="mb-2.5 font-display text-[21px] font-semibold leading-[1.2] tracking-[-0.01em]">
                {profile.role}
              </h2>
              <p className="mb-[22px] font-body text-body text-ink-soft text-pretty">{profile.heroLine}</p>
            </>
          ) : (
            <div className="mb-[22px]">
              <SourceUnavailable source="api" />
            </div>
          )}
```

`AboutSection` e `AboutDetail` renderizam a biografia partida por linha em branco:

```tsx
  const paragrafos = profile ? profile.bio.split(/\n\s*\n/).filter(Boolean) : [];
```

`QuickFacts` passa a receber `profile` e usa `profile.base`, `profile.availability` e
`profile.languages` no lugar das constantes do dicionário. `Portrait` recebe a legenda e o
texto alternativo.

- [ ] **Passo 3: Páginas pedem o perfil**

`[locale]/page.tsx` e `[locale]/sobre/page.tsx` acrescentam `getProfile(locale)` ao
`Promise.all` que já existe, e passam `profile` aos componentes.

- [ ] **Passo 4: Dicionário perde o conteúdo**

Apagar de `pt` e `en`: `hero.role`, `hero.line`, `about.p1`, `about.p2`, `about.p3`,
`pages.aboutLead`, e dentro de `about.facts` os campos `baseValue`, `availabilityValue`,
`languagesValue`, `caption` e `alt`. **Ficam** `hero.cta`, `about.label`, `about.more`, e os
rótulos `base`, `availability`, `languages`, `now`, `education`, `rail`.

- [ ] **Passo 5: Tipos, build e browser**

```bash
cd frontend && npx tsc --noEmit && npm run build
```

Depois, com o back-end a correr, comparar `/pt` e `/en` com o que estava antes: **o texto tem
de ser o mesmo**. Qualquer diferença é erro de semente, não melhoria.

E com o back-end parado: o nome no hero fica, o resto avisa que não conseguiu ler.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src
git commit -m "feat: hero, biografia e ficha vindos da base de dados"
```

---

### Tarefa 5: Separador Perfil no painel

**Ficheiros:**
- Criar: `frontend/src/components/admin/ProfilePanel.tsx`, `StackPanel.tsx`
- Modificar: `frontend/src/components/admin/AdminPanel.tsx`
- Modificar: `frontend/src/app/api/proxy/admin/[...path]/route.ts` (verbo `DELETE`)
- Modificar: `docs/ESTADO.md`, `docs/PENDENTES.md`

- [ ] **Passo 1: Proxy aceita `DELETE`**

```ts
export async function DELETE(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  return forward(request, (await params).path, "DELETE");
}
```

- [ ] **Passo 2: `ProfilePanel`**

Formulário com os campos em pares PT/EN, um botão "Guardar" no fim, e nota por cima da
biografia: *"linha em branco separa parágrafos"*. Erros mostrados com `role="alert"`, como
no `ProjectForm`.

- [ ] **Passo 3: `StackPanel`**

Lista com nome, categoria (lista das cinco), visibilidade e setas de ordem; linha de
acrescentar no topo; botão de remover por linha, com confirmação antes de apagar.

- [ ] **Passo 4: Separador novo**

`AdminPanel` passa a ter quatro abas: Projetos, Perfil, Stack, Mensagens.

- [ ] **Passo 5: Verificação no browser**

1. Mudar a disponibilidade e ver o site mudar sem esperar.
2. Escrever três parágrafos na biografia e confirmar que aparecem três.
3. Acrescentar uma tecnologia, escondê-la, reordená-la, apagá-la.
4. `tsc`, `lint` (só os três erros antigos) e `build`.

- [ ] **Passo 6: Documentação e commit**

```bash
git add frontend/src docs
git commit -m "feat: separador de perfil e stack no painel"
```

---

## Desvios ao Documento Técnico

- **§782 diz que a experiência é gerida no painel.** Continua por fazer aqui — é o terceiro
  projeto. Este trata do perfil e da stack.
- **A fotografia continua a ser ficheiro do repositório.** Só a legenda e o texto alternativo
  passam a ser editáveis; carregar imagens exige armazenamento que o site não tem.
