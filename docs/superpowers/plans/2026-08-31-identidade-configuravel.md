# Identidade configurável — plano de implementação

> Tarefas por ordem, uma de cada vez, com um commit por tarefa.

**Objetivo:** tirar o nome, o nome do site e o domínio de dentro do código, e pô-los no
perfil, editáveis no painel. No fim, `grep` pelo nome antigo tem de dar zero.

**Especificação:** `docs/superpowers/specs/2026-08-31-identidade-configuravel-design.md`

## Progresso

- [x] Tarefa 1 — campos de identidade no perfil (`V19`) · `d62232f`
- [x] Tarefa 2 — o site lê a identidade · `225ad73`
- [x] Tarefa 3 — títulos e SEO por `generateMetadata` · `d5e3724`
- [x] Tarefa 4 — assistente e imagens · `3b0b8a0`
- [x] Tarefa 5 — `ADOTAR.md` e a prova do `grep`

**Encontrado durante a execução:**

- **Tornar o JSON-LD dinâmico abriu um buraco de segurança que não existia.** O
  `JSON.stringify` escapa aspas mas não escapa `/`: um valor do perfil com `</script>`
  fechava o bloco e o resto era lido como HTML. O `<` passa a sair escapado.
- **O `socials.ts` também tinha de morrer.** Não estava na lista original — os links do
  GitHub e do LinkedIn são identidade tanto como o nome, e estavam num ficheiro estático.
- **As quedas do dicionário tinham o nome escrito.** O `grep` final apanhou-as: eram o
  título por omissão para quando o perfil não responde. Passaram a genéricas.

## Restrições globais

- **O texto renderizado não pode mudar** enquanto os campos tiverem os valores atuais.
- **Campo vazio cai para o razoável:** sem `site_name` usa-se o `owner_name`; sem
  `meta_title` compõe-se `owner_name — role`.
- `null` não mexe, cadeia vazia limpa — a mesma semântica dos outros `PATCH`.
- `./mvnw test` precisa de `JWT_SECRET` no ambiente.

---

### Tarefa 1: Campos de identidade no perfil

**Ficheiros:** `V19__profile_identity.sql`, `Profile.java`, `ProfileEdit.java`,
`ProfileDto.java`, `ProfileAdminDto.java`, `ProfileEditRequest.java`, `ProfileRepositoryTest`

- [ ] **Passo 1: Teste primeiro** — a semente traz `owner_name = "David Cardoso"`,
  `site_name = "CardosOS"`, `site_url = "https://cardosos.dev"`, e os meta nas duas línguas.

- [ ] **Passo 2: Migração**

```sql
alter table portfolio_profile
    add column owner_name           varchar(120) not null default 'David Cardoso',
    add column site_name            varchar(80),
    add column site_url             text,
    add column meta_title_pt        varchar(200),
    add column meta_title_en        varchar(200),
    add column meta_description_pt  text,
    add column meta_description_en  text;

update portfolio_profile set
    site_name = 'CardosOS',
    site_url = 'https://cardosos.dev',
    meta_title_pt = 'David Cardoso — Suporte e Desenvolvimento Aplicacional',
    meta_title_en = 'David Cardoso — Application Support & Development',
    meta_description_pt = '...',   -- copiar do dictionary.ts, a letra
    meta_description_en = '...'
where id = 1;

alter table portfolio_profile alter column owner_name drop default;
```

O `default` existe só para a coluna poder nascer `not null` com a linha já criada; sai a
seguir para não haver um nome escondido no esquema.

- [ ] **Passo 3: Domínio e DTOs.** `ProfileDto` ganha `ownerName`, `siteName`, `siteUrl`,
  `metaTitle`, `metaDescription` — os dois últimos já resolvidos no idioma, como o resto.
  As quedas ficam no DTO, não nos componentes:

```java
    private static String nomeDoSite(Profile p) {
        return p.getSiteName() == null || p.getSiteName().isBlank() ? p.getOwnerName() : p.getSiteName();
    }
```

- [ ] **Passo 4: Suíte toda. Commit.**

---

### Tarefa 2: O site lê a identidade

**Ficheiros:** `types.ts`, `Hero.tsx`, `Nav.tsx`, `StructuredData.tsx`, `layout.tsx`,
`Hero.test.tsx` (novo)

- [ ] **Passo 1: Teste do hero.** `"David Cardoso"` parte em `DAVID` + `CARDOSO`; um nome de
  uma palavra renderiza sem contorno e sem espaço a mais.

- [ ] **Passo 2: O hero parte o nome**

```tsx
// A primeira palavra leva contorno e o resto vai cheio. Estava escrito no JSX; passa a
// sair do nome, para o site poder ser de outra pessoa sem se editar codigo.
const [primeira, ...resto] = (profile?.ownerName ?? "").split(" ");
```

Sem perfil, o hero mostra o aviso de fonte indisponível que já lá está — o nome deixa de
ser a única coisa que sobrevive à API em baixo, porque agora também vem de lá.

- [ ] **Passo 3: Nav.** `siteName` no lugar de `CardosOS`. Se existir
  `frontend/public/logotipo.svg`, mostra-o em vez do texto — import estático com
  `next/image` e um `try` de existência resolvido em build, não em execução.

- [ ] **Passo 4: `StructuredData`** recebe o perfil e usa `ownerName`, `siteUrl` e os links.

- [ ] **Passo 5: `tsc`, testes, browser. Commit.**

---

### Tarefa 3: Títulos e SEO por `generateMetadata`

**Ficheiros:** as cinco páginas com `metadata` estático, `projetos/[slug]/page.tsx`,
`opengraph-image.tsx`, `lib/seo/metadata.ts`, `sitemap.ts`, `robots.ts`

- [ ] **Passo 1: Helper único**

```ts
/** "Sobre — David Cardoso". Um sitio so, para os cinco titulos nao divergirem. */
export function tituloDaPagina(secao: string, perfil: Profile | null): string {
  const nome = perfil?.siteName ?? perfil?.ownerName;
  return nome ? `${secao} — ${nome}` : secao;
}
```

- [ ] **Passo 2:** cada página troca `export const metadata` por
  `export async function generateMetadata({ params })`, que lê o perfil e usa o helper.

- [ ] **Passo 3: `opengraph-image.tsx`** passa a desenhar o `ownerName` e o `role` do perfil.

- [ ] **Passo 4: `sitemap.ts` e `robots.ts`** usam o `siteUrl` do perfil, com queda para a
  variável de ambiente e depois para `localhost` — o build tem de correr sem back-end, que
  é garantia de 2026-08-15.

- [ ] **Passo 5: `npm run build` sem back-end a correr.** É o passo que apanha qualquer
  leitura obrigatória do perfil em tempo de build. Commit.

---

### Tarefa 4: Assistente e imagens

**Ficheiros:** `PromptBuilder.java`, `PromptBuilderTest`, `Portrait.tsx`,
`public/david-cardoso.jpg` → `public/retrato.jpg`, `MessagesPanel.tsx`

- [ ] **Passo 1: Teste do prompt** — com o perfil a dizer outro nome, o prompt gerado tem
  esse nome e nenhuma ocorrência de "David".

- [ ] **Passo 2:** `PromptBuilder` recebe o `PortfolioApi` que já usa e vai lá buscar o nome;
  as três frases passam a interpoladas.

- [ ] **Passo 3:** renomear a fotografia para `retrato.jpg` e corrigir o import.

- [ ] **Passo 4:** o assunto da resposta no `MessagesPanel` passa a usar o nome do site.

- [ ] **Passo 5: Suíte toda + browser. Commit.**

---

### Tarefa 5: `ADOTAR.md` e a prova do `grep`

- [ ] **Passo 1: `docs/ADOTAR.md`** — o que mudar no painel, os três ficheiros de imagem, as
  variáveis de ambiente, e o que **não** é configurável.

- [ ] **Passo 2: A prova.** Mudar `owner_name` e `site_name` no painel para outro nome e
  confirmar no browser que a capa, o nav, os cinco títulos, o JSON-LD e o assistente mudam.

- [ ] **Passo 3: `grep -rn "David Cardoso\|CardosOS" frontend/src backend/src/main`** — só
  podem sobrar comentários e testes. Zero em código que renderiza.

- [ ] **Passo 4: Repor os valores. Commit.**

---

## Desvios ao Documento Técnico

- O Documento Técnico assume um site de uma pessoa. Esta alteração não muda o produto: muda
  de onde vem o nome. Nenhum requisito é afetado.
