# CardosOS — Semana 8: Acabamento — Plano de Implementação

> **Para workers agénticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`).

## Progresso (atualizado 2026-08-23)

- [x] Tarefa 1 — Rotas por locale (`/pt`, `/en`) com o dicionário atual (`b853ffb`)
- [x] Tarefa 2 — Metadata por locale, `hreflang` e canónico (`40d4cae`)
- [x] Tarefa 3 — `sitemap.ts` e `robots.ts` (`40d4cae`)
- [x] Tarefa 4 — Imagem Open Graph e dados estruturados (JSON-LD) (`40d4cae`)
- [x] Tarefa 5 — RF-10 de volta: primeiro como tira no rodapé (`c27e6b0`), depois movido para o cartão "AGORA" a pedido do David (`676ca7d`)
- [x] Tarefa 6 — ADRs publicados em `docs/adr/` (`10c49b7`)
- [x] Tarefa 7 — README com diagramas de módulos e decisões (`10c49b7`)
- [x] Tarefa 8 — Revisão de acessibilidade e Lighthouse ≥ 90 nas quatro categorias (`fcbd4c8`)
- [x] Tarefa 9 — Verificação ponta a ponta e fecho (`v0.8.0`)

Execução: inline, tarefa a tarefa, no branch `Developing`. Padrão de cada tarefa: escrever → `npx tsc --noEmit` / `./mvnw test` → verificar a sério → parar processos → **um commit por tarefa**. No fim: merge para `main` + tag `v0.8.0`.

**Goal:** Fechar a Fase 1: o site indexável em português e inglês com URLs próprios, com o "elemento assinatura" (o site a dizer quando se atualizou sozinho) de volta à interface, e com a documentação que explica as decisões a quem chega de fora.

**Architecture:** As páginas passam a viver em `app/[locale]/`, com `pt` e `en` gerados estaticamente e um middleware a mandar `/` para `/pt`. O dicionário tipado que já existe mantém-se — o que muda é de onde vem o locale: deixa de ser estado do cliente e passa a ser o segmento do URL, o que torna as duas versões indexáveis. Em cima disso entram `sitemap`, `robots`, imagem OG e JSON-LD, que são todos ficheiros de convenção do App Router.

**Tech Stack:** Next.js 16 (App Router, `generateStaticParams`, `ImageResponse`, `middleware`), o dicionário próprio em `lib/i18n`, Lighthouse (Edge headless) e o back-end já existente (`/api/v1/system/status`).

## Global Constraints

- Um commit por tarefa, mensagens em português.
- **Nada de dados inventados na interface.** Onde a fonte falta, diz-se (P2 do Documento de Design).
- O build de produção do front-end tem de continuar a passar **sem back-end**.
- `npx tsc --noEmit` limpo antes de cada commit; `./mvnw test` sempre que o back-end mudar.
- CI verde: `.github/workflows/ci.yml` corre `./mvnw -B verify` e o build do front-end em cada push.
- **Lighthouse mede-se no build de produção** (`npm run build` + `npm start`), não no servidor de desenvolvimento — em `dev` a Performance mede o compilador, não o site.
- Acessibilidade não regride: **100** nas seis páginas, agora nas duas línguas.

## Desvios ao Documento Técnico

1. **i18n sem `next-intl`.** O §918 indica `next-intl`. O projeto tem desde a Semana 3 um dicionário próprio, tipado, com as duas línguas completas e sem dependência nenhuma. O que falta ao requisito não é a biblioteca — é o URL por língua, que é o que torna a versão inglesa indexável. Esta semana acrescenta as rotas e mantém o dicionário: trocar a biblioteca obrigaria a mexer em dezassete componentes sem mudar nada do que se vê.

2. **RF-03 (heatmap) e RF-12 (dark mode) não entram — decisão do David, 2026-08-23.** Ambos foram removidos no redesenho de agosto e estavam em aberto no `PENDENTES.md` 2.1. A Semana 8 fecha só o RF-10 (StatusStrip). Os outros dois passam a **mudança de âmbito escrita**, não esquecimento: o RF-03 fica por cumprir com a razão registada, e o RF-12 sai do documento — o site tem um tema só, por decisão de desenho.

3. **Sem Playwright.** O §920 prevê Playwright para *smoke tests*. A verificação de cada semana é feita no browser a sério, com cliques, e o que protege regressões de dados são os testes do back-end. Acrescentar um segundo runner de testes na última semana traria manutenção sem cobrir nada que não esteja coberto.

4. **Lighthouse ≥ 90 nas quatro categorias é medido em local**, no build de produção. Sem servidor não há como medir em produção — e o que o número mede (bundle, imagens, cabeçalhos) não muda por estar noutra máquina, tirando a latência de rede.

## File Structure

| Ficheiro | Responsabilidade |
|---|---|
| `frontend/src/middleware.ts` | Manda `/` e URLs sem locale para `/pt` |
| `frontend/src/app/[locale]/layout.tsx` | Layout com `lang` correto e o locale vindo do URL |
| `frontend/src/app/[locale]/*/page.tsx` | As páginas atuais, movidas para dentro do segmento |
| `frontend/src/lib/i18n/routing.ts` | `LOCALES`, `isLocale()`, `localizedPath()` — um só sítio a decidir prefixos |
| `frontend/src/components/layout/LocaleLink.tsx` | `Link` que preserva o locale atual |
| `frontend/src/app/sitemap.ts` | Todas as rotas, nas duas línguas, com `alternates` |
| `frontend/src/app/robots.ts` | Permite tudo menos `/admin` e `/api` |
| `frontend/src/app/[locale]/opengraph-image.tsx` | Imagem OG gerada, sem ficheiro binário no repositório |
| `frontend/src/components/seo/StructuredData.tsx` | JSON-LD `Person` + `WebSite` |
| `frontend/src/components/layout/StatusStrip.tsx` | RF-10: o site diz quando se atualizou sozinho |
| `docs/adr/` | ADR-001 a ADR-008, um ficheiro por decisão, mais o índice |
| `README.md` | Diagramas de módulos e do fluxo de dados, em Mermaid |

---

### Tarefa 1: Rotas por locale (`/pt`, `/en`)

**Ficheiros:**
- Criar: `frontend/src/lib/i18n/routing.ts`, `frontend/src/middleware.ts`, `frontend/src/components/layout/LocaleLink.tsx`
- Mover: `app/page.tsx`, `app/projetos/`, `app/experiencia/`, `app/sobre/`, `app/contacto/` → `app/[locale]/...`
- Modificar: `app/layout.tsx`, `lib/i18n/LocaleProvider.tsx`, `components/layout/Nav.tsx`, `components/layout/BackLink.tsx`, `components/landing/*` (links internos)

**Interfaces:**
- Produz: `localizedPath(locale, "/projetos")` → `"/pt/projetos"`; `<LocaleLink href="/projetos">` para todos os links internos; `useLocale()` continua a devolver `{ locale, t }` — deixa de ter `setLocale`.

- [ ] **Passo 1: O módulo de rotas**

```ts
export const LOCALES = ["pt", "en"] as const;
export type Locale = (typeof LOCALES)[number];
export const DEFAULT_LOCALE: Locale = "pt";

export function isLocale(value: string): value is Locale {
  return (LOCALES as readonly string[]).includes(value);
}

/** "/projetos" + "en" → "/en/projetos". Um único sítio a decidir prefixos. */
export function localizedPath(locale: Locale, path: string): string {
  const limpo = path === "/" ? "" : path;
  return `/${locale}${limpo}`;
}
```

O tipo `Locale` sai do `dictionary.ts` e passa a viver aqui; o dicionário importa-o.

- [ ] **Passo 2: Middleware**

```ts
import { NextResponse, type NextRequest } from "next/server";
import { DEFAULT_LOCALE, LOCALES } from "@/lib/i18n/routing";

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  // Já tem locale? Segue.
  if (LOCALES.some((l) => pathname === `/${l}` || pathname.startsWith(`/${l}/`))) {
    return NextResponse.next();
  }

  // Redirect e não rewrite: dois URLs para a mesma página é o que faz o Google
  // escolher um deles sozinho, e depois discordar do canónico.
  const url = request.nextUrl.clone();
  url.pathname = `/${DEFAULT_LOCALE}${pathname === "/" ? "" : pathname}`;
  return NextResponse.redirect(url, 308);
}

export const config = {
  // /admin, /api, ficheiros do Next e os ficheiros de SEO ficam de fora.
  matcher: ["/((?!admin|api|_next|favicon.ico|sitemap.xml|robots.txt|opengraph-image).*)"],
};
```

- [ ] **Passo 3: O layout do segmento**

`app/layout.tsx` deixa de ter `<html lang="pt">`; passa a ser o layout raiz mínimo, e `app/[locale]/layout.tsx` fica com o `<html>`, o `LocaleProvider` e o `Nav`/`Footer`:

```tsx
export function generateStaticParams() {
  return LOCALES.map((locale) => ({ locale }));
}

export default async function LocaleLayout({
  children,
  params,
}: {
  children: React.ReactNode;
  params: Promise<{ locale: string }>;
}) {
  const { locale } = await params;
  if (!isLocale(locale)) {
    notFound();
  }
  // ... o conteúdo atual do RootLayout, com <html lang={locale}> e
  // <LocaleProvider locale={locale}>
}
```

- [ ] **Passo 4: O provider passa a receber o locale**

```tsx
export function LocaleProvider({ locale, children }: { locale: Locale; children: ReactNode }) {
  return (
    <LocaleContext.Provider value={{ locale, t: DICTIONARY[locale] as Dictionary }}>
      {children}
    </LocaleContext.Provider>
  );
}
```

`setLocale` desaparece: a língua passa a ser o URL. Quem trocava estado passa a navegar.

- [ ] **Passo 5: `LocaleLink` e o seletor de língua**

```tsx
"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { localizedPath } from "@/lib/i18n/routing";

/** Link interno que nunca perde a língua em que se está. */
export function LocaleLink({ href, ...props }: React.ComponentProps<typeof Link>) {
  const { locale } = useLocale();
  return <Link href={localizedPath(locale, String(href))} {...props} />;
}
```

No `Nav`, os botões `PT`/`EN` passam a `Link` para a **mesma página na outra língua**:

```tsx
const semLocale = pathname.replace(/^\/(pt|en)/, "") || "";
// ...
<Link href={`/pt${semLocale}`} aria-current={locale === "pt" ? "true" : undefined}>PT</Link>
<Link href={`/en${semLocale}`} aria-current={locale === "en" ? "true" : undefined}>EN</Link>
```

Trocar de língua a meio de `/en/projetos` tem de ir dar a `/pt/projetos`, não à capa.

- [ ] **Passo 6: Converter os links internos**

Substituir `<Link href="/...">` por `<LocaleLink href="/...">` em: `Nav`, `BackLink`, `Hero`, `AboutSection`, `ProjectsSection`, `CtaSection`, `Footer`, `ProjectCard`, `ProjectsIndex`. O `tsc` não apanha isto — apanha-se a clicar, no Passo 8.

- [ ] **Passo 7: `generateStaticParams` da página de detalhe**

```tsx
export async function generateStaticParams() {
  const result = await getProjects();
  const slugs = result.ok ? result.data.map((p) => p.slug) : [];
  return LOCALES.flatMap((locale) => slugs.map((slug) => ({ locale, slug })));
}
```

- [ ] **Passo 8: Verificar a sério**

```bash
npx tsc --noEmit
npm run build
```

Com o back-end a correr e `npm run dev`: abrir `/` (tem de redirecionar para `/pt`), `/pt/projetos`, `/en/projetos`, trocar de língua em cada sub-página e confirmar que fica na mesma página, clicar em todos os links do nav, do rodapé e dos cartões, e confirmar que nenhum perde o prefixo. Abrir também `/en/projetos/<slug>` e ver o detalhe.

- [ ] **Passo 9: Commit**

---

### Tarefa 2: Metadata por locale, `hreflang` e canónico

**Ficheiros:**
- Modificar: `app/[locale]/layout.tsx`, e as páginas com `metadata` estático
- Criar: `frontend/src/lib/seo/metadata.ts`

- [ ] **Passo 1: Base do site**

```ts
export const SITE_URL = process.env.NEXT_PUBLIC_SITE_URL ?? "https://cardosos.dev";
```

O domínio ainda não está registado (é o bloqueio mais antigo do projeto), mas o valor tem de estar num sítio só para o dia em que estiver.

- [ ] **Passo 2: `generateMetadata` no layout do locale**

```tsx
export async function generateMetadata({ params }: { params: Promise<{ locale: string }> }): Promise<Metadata> {
  const { locale } = await params;
  const t = DICTIONARY[isLocale(locale) ? locale : DEFAULT_LOCALE];

  return {
    metadataBase: new URL(SITE_URL),
    title: t.meta.title,
    description: t.meta.description,
    alternates: {
      canonical: `/${locale}`,
      languages: { pt: "/pt", en: "/en", "x-default": "/pt" },
    },
    openGraph: { type: "website", locale: locale === "pt" ? "pt_PT" : "en_US", url: `/${locale}` },
  };
}
```

Strings novas no dicionário, `meta.title` e `meta.description`, nas duas línguas — a descrição inglesa não pode ser a portuguesa traduzida à letra pelo tradutor automático do browser.

- [ ] **Passo 3: Commit**

---

### Tarefa 3: `sitemap.ts` e `robots.ts`

**Ficheiros:**
- Criar: `frontend/src/app/sitemap.ts`, `frontend/src/app/robots.ts`

- [ ] **Passo 1: Sitemap**

```ts
import type { MetadataRoute } from "next";
import { getProjects } from "@/lib/api/client";
import { LOCALES } from "@/lib/i18n/routing";
import { SITE_URL } from "@/lib/seo/metadata";

const ROTAS = ["", "/projetos", "/experiencia", "/sobre", "/contacto"];

export default async function sitemap(): Promise<MetadataRoute.Sitemap> {
  const result = await getProjects();
  const projetos = result.ok ? result.data : [];

  const paginas = LOCALES.flatMap((locale) =>
    ROTAS.map((rota) => ({
      url: `${SITE_URL}/${locale}${rota}`,
      changeFrequency: "weekly" as const,
      priority: rota === "" ? 1 : 0.7,
    })),
  );

  const detalhes = LOCALES.flatMap((locale) =>
    projetos.map((p) => ({
      url: `${SITE_URL}/${locale}/projetos/${p.slug}`,
      lastModified: p.pushedAt ? new Date(p.pushedAt) : undefined,
      changeFrequency: "weekly" as const,
      priority: 0.6,
    })),
  );

  return [...paginas, ...detalhes];
}
```

`getProjects()` nunca lança (Semana 6): com o back-end em baixo o sitemap sai com as páginas fixas e sem os projetos, em vez de falhar o build.

- [ ] **Passo 2: Robots**

```ts
export default function robots(): MetadataRoute.Robots {
  return {
    rules: { userAgent: "*", allow: "/", disallow: ["/admin", "/api/"] },
    sitemap: `${SITE_URL}/sitemap.xml`,
  };
}
```

- [ ] **Passo 3: Verificar e commitar**

`npm run build && npm start`, depois `curl localhost:3000/sitemap.xml` e `curl localhost:3000/robots.txt`. O sitemap tem de trazer as duas línguas e os quatro projetos.

---

### Tarefa 4: Imagem Open Graph e dados estruturados

**Ficheiros:**
- Criar: `frontend/src/app/[locale]/opengraph-image.tsx`, `frontend/src/components/seo/StructuredData.tsx`
- Modificar: `app/[locale]/layout.tsx`

- [ ] **Passo 1: Imagem OG gerada**

```tsx
import { ImageResponse } from "next/og";

export const size = { width: 1200, height: 630 };
export const contentType = "image/png";

export default async function Image({ params }: { params: Promise<{ locale: string }> }) {
  const { locale } = await params;
  const subtitulo = locale === "en"
    ? "Application Support & Development · this site updates itself"
    : "Application Support & Development · este site atualiza-se sozinho";

  return new ImageResponse(
    (
      <div style={{ height: "100%", width: "100%", display: "flex", flexDirection: "column",
                    justifyContent: "center", padding: 80, background: "#f5f4f1", color: "#14161b" }}>
        <div style={{ fontSize: 84, fontWeight: 700, letterSpacing: -2 }}>DAVID CARDOSO</div>
        <div style={{ fontSize: 34, marginTop: 16, color: "#1a4fa3" }}>{subtitulo}</div>
      </div>
    ),
    size,
  );
}
```

Gerada e não um PNG no repositório: o texto muda com a língua, e um binário no git fica desatualizado sem ninguém dar por isso.

- [ ] **Passo 2: JSON-LD**

```tsx
export function StructuredData({ locale }: { locale: string }) {
  const dados = {
    "@context": "https://schema.org",
    "@type": "Person",
    name: "David Cardoso",
    jobTitle: locale === "en" ? "Application Support & Development" : "Suporte e Desenvolvimento Aplicacional",
    url: `${SITE_URL}/${locale}`,
    sameAs: [LINKEDIN_URL, GITHUB_URL],
  };
  // JSON.stringify e não string à mão: uma aspa no jobTitle partia o bloco todo.
  return <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(dados) }} />;
}
```

Este é o **único** `dangerouslySetInnerHTML` aceitável no projeto — o conteúdo é gerado aqui, não vem de fora. O resto do site continua sem ele (§772).

- [ ] **Passo 3: Verificar e commitar**

Com o build de produção a correr: `curl -I localhost:3000/pt/opengraph-image` devolve `image/png`; a página tem um `<script type="application/ld+json">` e o JSON é válido (`curl -s ... | grep -o '{.*}' | python -m json.tool`).

---

### Tarefa 5: StatusStrip de volta (RF-10)

**Ficheiros:**
- Criar: `frontend/src/components/layout/StatusStrip.tsx`
- Modificar: `app/[locale]/layout.tsx` (ou `Footer.tsx`), `lib/i18n/dictionary.ts`

**Interfaces:**
- Consome: `GET /api/proxy/system-status` (já existe) → `{ sources: [{ source, state, syncedAt, summary }] }`.

- [ ] **Passo 1: O componente**

Uma linha discreta, com um ponto por fonte, o estado em texto e a hora da última sincronização. Estados: `live`, `stale`, `fault` — as três cores já existem em `globals.css` (`--color-live`, `--color-stale`, `--color-fault`), e **cada uma leva texto**, não só cor (§5 do Documento de Design).

```tsx
"use client";

import { useEffect, useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import type { SystemStatus } from "@/lib/api/types";

export function StatusStrip() {
  const { t } = useLocale();
  const [status, setStatus] = useState<SystemStatus | null>(null);
  const [falhou, setFalhou] = useState(false);

  useEffect(() => {
    let vivo = true;
    fetch("/api/proxy/system-status", { cache: "no-store" })
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(String(r.status)))))
      .then((d) => vivo && setStatus(d))
      .catch(() => vivo && setFalhou(true));
    return () => { vivo = false; };
  }, []);

  // Sem resposta não se inventa estado nenhum: a tira desaparece em vez de dizer "live".
  if (falhou || !status || status.sources.length === 0) return null;
  // ... render
}
```

É um Client Component de propósito: é a única coisa do site que quer estar fresca a cada visita, e pô-la no servidor prendia-a à cache ISR de 5 minutos — que é precisamente o que ela existe para desmentir.

- [ ] **Passo 2: Strings**

`status.live`, `status.stale`, `status.fault`, `status.title` nas duas línguas.

- [ ] **Passo 3: Verificar a sério**

Com o back-end a correr: a tira mostra `github` com a hora da última sincronização. Parar o back-end e recarregar: a tira desaparece, e nada no site afirma um estado que não conhece. Voltar a ligar e confirmar que reaparece.

- [ ] **Passo 4: Commit**

---

### Tarefa 6: ADRs publicados

**Ficheiros:**
- Criar: `docs/adr/README.md`, `docs/adr/ADR-001-monolito-modular.md` … `ADR-008-*.md`

- [ ] **Passo 1: Extrair os cinco do Documento Técnico**

ADR-001 (monólito modular), ADR-002 (Next.js App Router), ADR-003 (JWT próprio sem Keycloak), ADR-004 (contexto do chatbot no system prompt, RAG adiado), ADR-005 (Docker Compose numa VPS, sem Kubernetes). Um ficheiro cada, no formato: **Contexto · Decisão · Alternativas · Consequências · Estado**.

- [ ] **Passo 2: Escrever os três que faltam**

Decisões tomadas durante a construção e que só existem em mensagens de commit:

- **ADR-006 — Degradação honesta em vez de estado vazio** (Semana 6): `ApiResult` com `missing` vs `unreachable`, e a interface a dizer qual é.
- **ADR-007 — Watchtower em vez de deploy por SSH** (Semana 7): não guardar chave de produção nos segredos do GitHub, ao custo de até 2 min de atraso.
- **ADR-008 — Rate limiting na base de dados em vez de Redis** (Semana 7): uma tabela e um `INSERT ... ON CONFLICT` chegam para 3/hora e 20/hora; Redis seria mais uma peça para manter.

- [ ] **Passo 3: Índice e ligação**

`docs/adr/README.md` com a tabela de todos, e uma linha no `README.md` a apontar.

- [ ] **Passo 4: Commit**

---

### Tarefa 7: README com diagramas de módulos

**Ficheiros:**
- Modificar: `README.md`

- [ ] **Passo 1: Diagrama de módulos**

Mermaid (o GitHub renderiza sem plugins), a partir da estrutura real do Modulith:

```mermaid
graph TD
    portfolio[portfolio] --> shared
    integrations[integrations] --> shared
    chat[chat] --> shared
    chat --> portfolio
    contact[contact] --> shared
    auth[auth] --> shared
    notification[notification] --> shared
    integrations -. RepoSyncedEvent .-> portfolio
    contact -. ContactSubmittedEvent .-> notification
```

As setas a tracejado são eventos, não chamadas — é a diferença que o `ModularityTests` protege.

- [ ] **Passo 2: Diagrama do fluxo de dados**

Do push no GitHub até à página atualizada, passando pelo webhook, pela sincronização, pelos eventos e pela revalidação ISR.

- [ ] **Passo 3: Secção "porquê assim"**

Cinco linhas, cada uma a apontar para o ADR respetivo. O critério da semana é *o README explica as decisões* — não *o README lista tecnologias*.

- [ ] **Passo 4: Verificar e commitar**

Ver os diagramas renderizados no GitHub depois do push (o Mermaid falha em silêncio quando a sintaxe está errada — fica um bloco de código normal).

---

### Tarefa 8: Acessibilidade e Lighthouse ≥ 90 nas quatro categorias

- [ ] **Passo 1: Build de produção**

```bash
npm run build && npm start
```

- [ ] **Passo 2: Medir as quatro categorias**

Nas seis páginas, nas duas línguas:

```bash
npx lighthouse http://localhost:3000/pt --chrome-flags="--headless=new" --output=json --output-path=lh.json
```

- [ ] **Passo 3: Corrigir o que estiver abaixo de 90**

Suspeitos prováveis, por ordem: imagens sem dimensões, fontes sem `display: swap`, JSON-LD a bloquear o parser, e o `ChatDock` a entrar no bundle inicial.

- [ ] **Passo 4: Acessibilidade a sério, não só o número**

Navegar o site inteiro só com teclado: `Tab` chega ao "saltar para o conteúdo", aos links do nav, ao seletor de língua, ao formulário e ao chat; `Esc` fecha o chat; o foco vê-se em todos. O seletor de língua tem `aria-current`.

- [ ] **Passo 5: Commit**

---

### Tarefa 9: Verificação ponta a ponta e fecho

**Resultado da verificação, 2026-08-23** (tudo medido no build de produção, `npm run build` + `npm start`):

| Página | Performance | Acessibilidade | Boas práticas | SEO |
|---|---|---|---|---|
| `/pt` | 92 | 100 | 100 | 100 |
| `/en` | 94 | 100 | 100 | 100 |
| `/pt/projetos` | 90 | 100 | 100 | 100 |
| `/pt/experiencia` | 94 | 100 | 100 | 100 |
| `/pt/sobre` | 95 | 100 | 100 | 100 |
| `/pt/contacto` | 94 | 100 | 100 | 100 |
| `/pt/projetos/cardosos` | 93 | 100 | 100 | 100 |
| `/en/projetos/cardosos` | 93 | 100 | 100 | 100 |

- `./mvnw -B test` — 80 testes, 0 falhas, 2 ignorados (os smoke tests que precisam de chaves reais)
- `npm run build` **com o back-end parado** — passa
- `/` e `/projetos` redirecionam com 308 para `/pt`; `/xx` dá 404 e não uma página portuguesa com URL inventado
- Zero links internos sem prefixo de língua, confirmado no DOM das duas versões
- Trocar de língua em `/en/projetos/cardosos` vai dar ao mesmo projeto em `/pt`
- `sitemap.xml` com 18 URLs nas duas línguas, `robots.txt` a bloquear `/admin` e `/api/`, imagem OG a devolver `image/png`
- Tira de estado nas duas línguas com o back-end ligado, e ausente com ele parado

**Duas correções saíram desta verificação**, ambas no commit `fcbd4c8`: a página de detalhe não tinha
`meta description` quando o repositório não tem descrição no GitHub (SEO 92), e o painel de chat não
fechava com `Esc`.

**Armadilha para quem repetir:** o `npm start` antigo não morre com `pkill -f next-server` no Windows.
Duas medições seguidas deram resultados de código diferente — confirmar sempre que o PID que serve a
porta 3000 é mais recente do que o `.next/BUILD_ID`.


- [ ] `./mvnw test` e `npm run build` sem back-end
- [ ] Os cinco testes não negociáveis, por nome, na saída do Maven
- [ ] Percurso completo no browser nas duas línguas, com o back-end ligado e desligado
- [ ] `sitemap.xml`, `robots.txt` e a imagem OG servidos pelo build de produção
- [ ] Lighthouse ≥ 90 nas quatro categorias, Accessibility 100
- [ ] Atualizar `README.md` e `PENDENTES.md`: RF-10 cumprido; **RF-03 e RF-12 escritos como mudança de âmbito**
- [ ] Commit, merge para `main`, tag `v0.8.0`
- [ ] Confirmar que o CI ficou verde e que o `publish` publicou as imagens

---

## Auto-revisão

**Cobertura (§1398, Semana 8):**
- i18n PT/EN → Tarefas 1 e 2 ✓ (sem `next-intl`, ver Desvios)
- SEO: sitemap → Tarefa 3 ✓; OG images → Tarefa 4 ✓; dados estruturados → Tarefa 4 ✓
- README com diagramas de módulos → Tarefa 7 ✓
- ADRs publicados → Tarefa 6 ✓
- Revisão de acessibilidade → Tarefa 8 ✓
- Critério "Lighthouse ≥ 90 nas quatro categorias" → Tarefa 8 ✓
- Critério "README explica as decisões" → Tarefas 6 e 7 ✓
- RF-10 (elemento assinatura) → Tarefa 5 ✓
- RF-03 e RF-12 → **fora de âmbito por decisão do David**, escritas na Tarefa 9

**Placeholders:** nenhum. A Tarefa 6 diz exatamente que oito ADRs escrever e com que secções; a Tarefa 7 traz o diagrama já escrito.

**Consistência de tipos:** `Locale` passa a vir de `lib/i18n/routing.ts` e o `dictionary.ts` importa-o de lá — não podem existir dois. `localizedPath(locale, path)` é a mesma assinatura no `LocaleLink`, no sitemap e no seletor de língua.

**Risco identificado:** a Tarefa 1 mexe em todos os links internos e o `tsc` não deteta um `href` sem prefixo — fica um link que sai do locale e volta ao português a meio da navegação inglesa. Por isso o Passo 8 é clicar em todos, não só compilar.
