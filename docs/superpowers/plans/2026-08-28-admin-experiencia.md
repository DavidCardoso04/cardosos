# Painel de experiência e certificações — plano de implementação

> **Para quem executa:** tarefas por ordem, uma de cada vez, com um commit por tarefa.

**Objetivo:** gerir o percurso no painel — criar, editar, ordenar e apagar — com espaço
próprio para certificações, e dividir a página pública em profissional, formação e
certificações.

**Arquitetura:** `kind` passa a enumerado; a validade das certificações ganha coluna própria
para não colidir com a data de fim; a descrição passa a respeitar o idioma. O CRUD segue o
padrão dos dois projetos anteriores, incluindo revalidação no proxy.

**Especificação:** `docs/superpowers/specs/2026-08-28-admin-experiencia-design.md`

## Progresso

- [x] Tarefa 1 — enumerado, colunas novas e o defeito do "atual" · `c98938c`
- [x] Tarefa 2 — API pública por idioma e CRUD de administração · `7ffeddc`
- [x] Tarefa 3 — página pública em três blocos · `4512def`
- [x] Tarefa 4 — separador Experiência no painel · (este commit)

**Corrigido durante a execução:** enviar JSON com acentos por `curl` a partir da consola do
Windows **corrompe o texto antes de sair da máquina** — chegou à base de dados como
`CertificaÃ§Ã£o`. Não é defeito da aplicação: com o corpo escrito num ficheiro em UTF-8 e
`--data-binary`, os acentos chegam intactos. Qualquer verificação de texto acentuado tem de
usar ficheiro, e ser lida no browser.

## Restrições globais

- **Uma certificação nunca é "atual"**, mesmo sem data de fim.
- **`null` não mexe, cadeia vazia limpa** — mesma semântica dos outros dois projetos.
- **Bloco sem entradas não se renderiza.**
- **Testes de autorização levam `@Import(SecurityConfig.class)`.**
- **O chatbot cita esta tabela:** o `PortfolioApiImplTest` corre sempre antes de fechar.
- `./mvnw test` precisa de `JWT_SECRET` no ambiente.

---

### Tarefa 1: Enumerado, colunas novas e o defeito do "atual"

**Ficheiros:**
- Criar: `db/migration/V18__experience_details.sql`, `portfolio/domain/ExperienceKind.java`
- Modificar: `portfolio/domain/Experience.java`
- Criar: `backend/src/test/java/com/cardosos/portfolio/domain/ExperienceKindTest.java`

- [ ] **Passo 1: Teste que falha**

```java
package com.cardosos.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * isCurrent() era endDate == null. Para um emprego esta certo; para uma certificacao sem
 * validade, dava selo "Agora" e duracao a contar desde a emissao.
 */
class ExperienceKindTest {

    @Test
    void jobWithoutEndDateIsCurrent() {
        Experience emprego = new Experience(ExperienceKind.WORK, "Haitong", "Suporte",
                LocalDate.of(2025, 10, 1));

        assertThat(emprego.isCurrent()).isTrue();
        assertThat(emprego.isProfessional()).isTrue();
    }

    @Test
    void certificationIsNeverCurrent() {
        Experience certificacao = new Experience(ExperienceKind.CERTIFICATION, "Oracle",
                "Java SE 17", LocalDate.of(2026, 3, 1));

        assertThat(certificacao.isCurrent()).isFalse();
        assertThat(certificacao.isProfessional()).isFalse();
    }
}
```

- [ ] **Passo 2: Correr e ver falhar.**

- [ ] **Passo 3: Migração `V18`**

```sql
alter table portfolio_experience
    add column organization_url text,
    add column technologies     varchar(300),
    add column credential_id    varchar(120),
    add column credential_url   text,
    add column expires_at       date;
```

- [ ] **Passo 4: Enumerado e entidade**

`ExperienceKind` com `WORK`, `INTERNSHIP`, `EDUCATION`, `CERTIFICATION`. Na entidade:
`@Enumerated(EnumType.STRING)`, construtor público para o CRUD, `applyEdit`, e:

```java
    /** Uma certificacao nao "esta a decorrer": sem validade, apenas nao caduca. */
    public boolean isCurrent() {
        return endDate == null && kind != ExperienceKind.CERTIFICATION;
    }
```

- [ ] **Passo 5: Correr e ver passar. Commit.**

---

### Tarefa 2: API pública por idioma e CRUD de administração

**Ficheiros:**
- Modificar: `portfolio/web/ExperienceController.java`, `dto/ExperienceDto.java`
- Criar: `portfolio/web/AdminExperienceController.java`, `dto/ExperienceAdminDto.java`,
  `dto/ExperienceWriteRequest.java`
- Criar/Modificar: os testes correspondentes

- [ ] **Passo 1: Testes** — locale inglês; criar, editar, apagar; `401`/`403`; datas
  invertidas dão `400`; campos de certificação numa entrada `WORK` dão `400`.

- [ ] **Passo 2: Correr e ver falhar.**

- [ ] **Passo 3: DTO público com idioma**, na mesma regra dos projetos:

```java
    static String descriptionFor(Experience e, String locale) {
        if ("en".equalsIgnoreCase(locale) && e.getDescriptionEn() != null) {
            return e.getDescriptionEn();
        }
        return e.getDescriptionPt();
    }
```

Mais `technologies` (lista), `organizationUrl`, `credentialId`, `credentialUrl`, `expiresAt`.

- [ ] **Passo 4: Controlador de administração** com os quatro verbos e as validações.

- [ ] **Passo 5: Suíte toda, incluindo `PortfolioApiImplTest`. Commit.**

---

### Tarefa 3: Página pública em três blocos

**Ficheiros:**
- Modificar: `frontend/src/components/experience/ExperienceDetail.tsx`
- Modificar: `frontend/src/lib/api/types.ts`, `client.ts`, a página `/experiencia`
- Modificar: `frontend/src/lib/i18n/dictionary.ts` (títulos dos blocos e rótulos das certificações)

- [ ] **Passo 1: Tipos e `getExperience(locale)`.**

- [ ] **Passo 2: Três blocos** — profissional (`WORK`+`INTERNSHIP`), formação (`EDUCATION`),
  certificações (`CERTIFICATION`). Bloco vazio não se renderiza.

- [ ] **Passo 3: Certificações mostram** emissor, emissão, validade quando houver, e link de
  verificação quando houver. Nunca selo "Agora".

- [ ] **Passo 4: Chips de tecnologias** e link na organização quando houver `organizationUrl`.

- [ ] **Passo 5: `tsc`, build, browser nas duas línguas. Commit.**

---

### Tarefa 4: Separador Experiência no painel

**Ficheiros:**
- Criar: `frontend/src/components/admin/ExperiencePanel.tsx`, `ExperienceForm.tsx`
- Modificar: `frontend/src/components/admin/AdminPanel.tsx`
- Modificar: `docs/ESTADO.md`, `docs/PENDENTES.md`

- [ ] **Passo 1: Formulário** com tipo, organização e link, cargo, local, datas, descrições
  PT/EN e tecnologias. Com `CERTIFICATION`, aparecem ID, URL de verificação e validade, e
  desaparece a data de fim.

- [ ] **Passo 2: Lista agrupada**, com criar, setas de ordem e apagar com confirmação. Efeito
  de leitura com guarda de cancelamento — o `void carregar()` não satisfaz a regra de lint.

- [ ] **Passo 3: Verificação no browser:** criar certificação, ver no site sem selo "Agora",
  confirmar que o total não mudou, apagar e ver o bloco desaparecer.

- [ ] **Passo 4: Documentação (RF-08 cumprido) e commit.**

---

## Desvios ao Documento Técnico

- **§782 fica cumprido** com este trabalho: a tabela passa a ser gerida no painel.
- **Sem logótipos das organizações**, como o resto do site — o desenho não os usa e não há
  armazenamento de ficheiros.
