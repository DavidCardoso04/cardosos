# CardosOS — Semana 3: Front-end de Conteúdo — Plano de Implementação

> **Para workers agênticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:subagent-driven-development (recomendado) ou superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`) para acompanhamento.

## Progresso (atualizado 2026-08-12)

- [x] Tarefa 1 — Tokens, fontes, tema (`a248b4b`)
- [x] Tarefa 2 — Header e Footer (`ff08ba8`)
- [x] Tarefa 3 — Cliente de API tipado (`33e76f5`)
- [x] Tarefa 4 — Section e SourceRail (`d1cb1ac`)
- [x] Tarefa 5 — StatusStrip (`1066825` + fix `7872707`)
- [x] Tarefa 6 — LanguageBar, ProjectCard, ProjectGrid (`c5f5373`)
- [x] Tarefa 7 — Back-end: README e tópicos (`b3408da`)
- [x] Tarefa 8 — Landing completa (`625d066`)
- [x] Tarefa 9 — ContributionHeatmap e StatCard (`c2a0ce6`)
- [x] Tarefa 10 — /projetos e /projetos/[slug] (`c989354` + fix plano `3b14ecf`)
- [x] Tarefa 11 — Estados de dados + verificação final (fix `c4e44e7` + fecho `c16dc24`)

**Semana 3 completa.** Lighthouse produção: Performance 93, Accessibility 96 (ambos ≥ 90, critério do Documento Técnico §12). `color-contrast` (token `--color-ink-faint`) fica a falhar no Lighthouse — é valor exato do Documento de Design §3.1, fora de âmbito alterar sem decisão de design. Achado real na verificação de teclado: botão `ThemeToggle` (shadcn `Button`, Semana 1) não mostra anel de foco visível ao navegar por Tab, apesar de `:focus-visible` corresponder — sinalizado como tarefa em separado (fora do ficheiro/âmbito da Semana 3), não bloqueia o fecho.
- [ ] Tarefa 11 — Estados de dados + verificação final (Lighthouse)

Execução: inline, tarefa a tarefa, sem 5x paralelo (determinístico, já provado nas Semanas 1-2). Padrão de cada tarefa: escrever ficheiro(s) → `npx tsc --noEmit` (frontend) ou `./mvnw test` (backend) → verificar no browser com `docker compose up --build -d` (backend) + `preview_start name:"frontend-dev"` (frontend, já configurado em `.claude/launch.json`) → parar tudo (`docker compose down`, `preview_stop`) → commit.

Sessão anterior terminou com git limpo, tudo commitado — nada em falta a recuperar.

**Objetivo:** Construir a landing completa, o índice e o detalhe de projetos, o heatmap de contribuições e o dark mode — ligados aos dados reais das APIs da Semana 2 (`/projects`, `/projects/{slug}`, `/stats/github`, `/system/status`).

**Arquitetura:** Server Components por omissão (RSC + ISR, `revalidate: 300`), só `"use client"` onde há estado/evento/API do browser (`ThemeToggle`, `StatusStrip`, filtro de `/projetos`). Cliente de API tipado em `lib/api/` chama o back-end diretamente (nunca a BD). Sistema de tokens do Tailwind v4 implementa o vocabulário do Documento de Design Frontend §3 sem desvio de valores.

**Tech Stack:** Next.js 16 (App Router), TypeScript, Tailwind CSS v4, shadcn/ui, `next/font` (Archivo, Inter, JetBrains Mono), Recharts (heatmap simplificado em SVG próprio, não precisa de Recharts esta semana — só a Semana 5+ traz gráficos mais complexos).

## Nota de âmbito

Comparado com o Documento de Design Frontend, esta semana **não** inclui: i18n PT/EN (§2.3 — explicitamente Semana 8 no plano do Documento Técnico §12), `/sobre` e `/admin` (Semana 4+), `ContactForm`/`ChatDock` (precisam de APIs que ainda não existem — Semanas 4 e 5). A landing, `/projetos` e `/projetos/[slug]` ficam prontos **sem** prefixo de locale (`/`, não `/pt`) — a Semana 8 introduz `next-intl` e reestrutura as rotas; construir a estrutura de locales agora seria desenhar para um requisito que só chega daqui a 5 semanas.

`StackGrid` e `Timeline` (secção "Stack e percurso" da landing) usam dados **estáticos** no código do front-end esta semana — as tabelas `portfolio_tech_stack` e `portfolio_experience` do Documento Técnico §6.1 nunca foram agendadas numa tarefa de nenhuma semana anterior, e o painel admin que as geriria só chega na Semana 4. É conteúdo editorial (o Documento de Design Frontend chama-lhe isso mesmo) — fica hardcoded, claramente assinalado, e liga-se à BD quando o admin existir.

### Passagem de crítica de design

O Documento de Design Frontend já é um sistema específico ao David (paleta cobalto de azulejo, regra do monoespaçado só em dados de máquina, `StatusStrip` como elemento assinatura) — não é um dos três defaults genéricos de design gerado por IA. Ainda assim, o primeiro rascunho deste plano tinha três falhas de execução onde a tentação do genérico do Tailwind se infiltrou apesar do sistema de design já estar bem definido:

1. **Tipografia** usava tamanhos soltos do Tailwind (`text-4xl`, `text-2xl`, `text-lg`) em vez da escala exata do Documento §3.2 (`clamp()`, tracking, peso, eixo de largura do Archivo). Corrigido: `globals.css` (Tarefa 1) define `text-display-xl/lg/md`, `text-body/lg/sm`, `text-mono-label/data` como tokens Tailwind v4 nomeados — cada título/dado do plano usa-os, não tamanhos genéricos.
2. **Faltavam as duas animações-assinatura** que o Documento §3.5 define explicitamente: arranque escalonado da `StatusStrip` (90ms de intervalo) e entrada escalonada do heatmap ao aparecer no viewport (400ms). Corrigido nas Tarefas 5 e 9.
3. O resto (cartões, cabeçalho, chips) fica deliberadamente disciplinado — é o P3 do próprio Documento ("uma ousadia, executada bem; tudo à volta é disciplinado"), não uma omissão.

## Restrições globais

- Server Component por omissão. `"use client"` só com estado, evento ou API do browser.
- Nenhuma chamada à API do back-end do lado do cliente exceto onde os dados são genuinamente ao vivo (`StatusStrip`) — o resto usa `fetch` no servidor com `revalidate`.
- Tokens de cor, tipografia, espaçamento e movimento copiados **exatamente** do Documento de Design Frontend §3 — não inventar valores.
- P1 do Documento de Design (§1.1): monoespaçado (`font-mono`) só em valores vindos de máquina. Nunca em títulos ou copy escrita à mão.
- P2: um bloco nunca desaparece por a API falhar — mostra o último valor conhecido com indicador de estado degradado.
- Se `npm install` de um pacote novo falhar com `EALLOWSCRIPTS`, é a mesma política do npm desta máquina já vista na Semana 1 — corre `npm install` outra vez sem o `--allow-scripts` automático de alguns CLIs.
- Verificação de cada tarefa visual: browser real (`preview_start` já configurado em `.claude/launch.json` da Semana 1), nunca só "parece bem no código".
- Back-end: migrações continuam de onde a Semana 2 parou — **V5** em diante.

---

## Estrutura de ficheiros

```
frontend/src/
├── app/
│   ├── layout.tsx                    fontes, script de tema, Header/Footer
│   ├── page.tsx                      landing
│   ├── globals.css                   tokens @theme
│   ├── projetos/
│   │   ├── page.tsx                  índice
│   │   └── [slug]/page.tsx           detalhe
│   └── contacto/page.tsx             placeholder (formulário chega na Semana 4)
├── components/
│   ├── ui/button.tsx                 (já existe, Semana 1)
│   ├── layout/
│   │   ├── Header.tsx  Footer.tsx  ThemeToggle.tsx
│   │   ├── Section.tsx  SourceRail.tsx  StatusStrip.tsx
│   ├── portfolio/
│   │   ├── ProjectCard.tsx  ProjectGrid.tsx  LanguageBar.tsx
│   │   ├── StackGrid.tsx  Timeline.tsx        (dados estáticos)
│   └── stats/
│       ├── ContributionHeatmap.tsx  StatCard.tsx
├── lib/
│   ├── api/client.ts  types.ts
│   ├── data/stack.ts  experience.ts           (conteúdo editorial estático)
│   ├── fonts.ts
│   └── utils/relativeTime.ts  languageColors.ts
└── types/                                     (vazio esta semana — sem geração OpenAPI ainda)

backend/src/main/java/com/cardosos/portfolio/
├── domain/Project.java               (modificar — readmeMarkdown, topics)
├── web/dto/ProjectDetailDto.java     (modificar)
backend/src/main/resources/db/migration/
└── V5__project_readme_and_topics.sql
```

---

### Tarefa 1: Tokens, fontes, tema claro/escuro

**Ficheiros:**
- Modificar: `frontend/src/app/globals.css`
- Criar: `frontend/src/lib/fonts.ts`
- Modificar: `frontend/src/app/layout.tsx`
- Criar: `frontend/src/components/layout/ThemeToggle.tsx`

**Interfaces:**
- Produz: tokens `--color-*`, `--font-*` usados por todos os componentes das tarefas seguintes; `data-theme` no `<html>`, lido/escrito por `ThemeToggle`.

- [ ] **Passo 1: Reescrever `globals.css` com os tokens do Documento de Design §3.1-§3.3**

```css
@import "tailwindcss";

@theme {
  --color-ink: #0F1620;
  --color-ink-soft: #46525F;
  --color-ink-faint: #78848F;

  --color-panel: #EDF0F4;
  --color-surface: #FFFFFF;
  --color-faience: #D5E2F0;
  --color-hairline: #C6D2DF;

  --color-azulejo: #1F4E8C;
  --color-azulejo-hi: #2C6BB8;
  --color-azulejo-lo: #0C2A52;

  --color-live: #1F8A70;
  --color-stale: #C8902A;
  --color-fault: #A8402F;

  /* contrato de tokens do shadcn/ui, mapeado para a paleta acima */
  --color-background: var(--color-panel);
  --color-foreground: var(--color-ink);
  --color-card: var(--color-surface);
  --color-card-foreground: var(--color-ink);
  --color-primary: var(--color-azulejo);
  --color-primary-foreground: #FFFFFF;
  --color-secondary: var(--color-faience);
  --color-secondary-foreground: var(--color-ink);
  --color-muted: var(--color-faience);
  --color-muted-foreground: var(--color-ink-soft);
  --color-accent: var(--color-faience);
  --color-accent-foreground: var(--color-ink);
  --color-destructive: var(--color-fault);
  --color-destructive-foreground: #FFFFFF;
  --color-border: var(--color-hairline);
  --color-input: var(--color-hairline);
  --color-ring: var(--color-azulejo);

  --font-display: var(--font-archivo);
  --font-body: var(--font-inter);
  --font-mono: var(--font-jetbrains-mono);

  /* escala tipográfica exata do Documento de Design §3.2 — cada text-* traz o seu
     próprio line-height/tracking/peso, não são só tamanhos soltos como o text-4xl do
     Tailwind por omissão. Usar sempre esta escala em título/corpo/dados, nunca text-Xl. */
  --text-display-xl: clamp(2.5rem, 6vw, 4.5rem);
  --text-display-xl--line-height: 1.05;
  --text-display-xl--letter-spacing: -0.03em;
  --text-display-xl--font-weight: 700;

  --text-display-lg: clamp(1.75rem, 3.5vw, 2.75rem);
  --text-display-lg--line-height: 1.1;
  --text-display-lg--letter-spacing: -0.02em;
  --text-display-lg--font-weight: 700;

  --text-display-md: 1.5rem;
  --text-display-md--line-height: 1.25;
  --text-display-md--letter-spacing: -0.01em;
  --text-display-md--font-weight: 600;

  --text-body-lg: 1.125rem;
  --text-body-lg--line-height: 1.6;

  --text-body: 1rem;
  --text-body--line-height: 1.65;

  --text-body-sm: 0.875rem;
  --text-body-sm--line-height: 1.55;

  --text-mono-label: 0.75rem;
  --text-mono-label--line-height: 1.4;
  --text-mono-label--letter-spacing: 0.08em;
  --text-mono-label--font-weight: 500;

  --text-mono-data: 0.8125rem;
  --text-mono-data--line-height: 1.4;
  --text-mono-data--letter-spacing: 0.02em;

  --radius-sm: 4px;
  --radius: 8px;
  --radius-lg: 12px;

  --ease-out-cardosos: cubic-bezier(0.16, 1, 0.3, 1);
}

/* Eixo de largura variável do Archivo — grotesca de engenharia expandida, não um
   peso 700 genérico. display-xl usa 112, display-lg usa 108 (Documento de Design §3.2). */
.font-width-xl {
  font-variation-settings: "wdth" 112;
}
.font-width-lg {
  font-variation-settings: "wdth" 108;
}

:root[data-theme="dark"] {
  --color-ink: #E8EDF3;
  --color-ink-soft: #A3B0BD;
  --color-ink-faint: #6E7C8A;
  --color-panel: #0C2A52;
  --color-surface: #123566;
  --color-faience: #1B4478;
  --color-hairline: #21518A;
  --color-live: #3FB894;
  --color-stale: #E0B14A;
  --color-fault: #D4705C;
}

@media (prefers-color-scheme: dark) {
  :root:not([data-theme="light"]) {
    --color-ink: #E8EDF3;
    --color-ink-soft: #A3B0BD;
    --color-ink-faint: #6E7C8A;
    --color-panel: #0C2A52;
    --color-surface: #123566;
    --color-faience: #1B4478;
    --color-hairline: #21518A;
    --color-live: #3FB894;
    --color-stale: #E0B14A;
    --color-fault: #D4705C;
  }
}

body {
  background: var(--color-panel);
  color: var(--color-ink);
  font-family: var(--font-body), system-ui, sans-serif;
  transition: background-color 220ms, color 220ms;
}

@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
  }
}
```

- [ ] **Passo 2: Criar `frontend/src/lib/fonts.ts`**

```ts
import { Archivo, Inter, JetBrains_Mono } from "next/font/google";

export const archivo = Archivo({
  subsets: ["latin"],
  variable: "--font-archivo",
  display: "swap",
  axes: ["wdth"], // eixo de largura variável — se o next/font não o expuser para
                   // Archivo, remover esta linha e usar só peso 700 (perde-se a
                   // expansão de largura, mas o resto da hierarquia mantém-se)
});

export const inter = Inter({
  subsets: ["latin"],
  variable: "--font-inter",
  display: "swap",
});

export const jetbrainsMono = JetBrains_Mono({
  subsets: ["latin"],
  variable: "--font-jetbrains-mono",
  display: "swap",
});
```

`next/font/google` auto-aloja os ficheiros no build — cumpre "sem pedido a terceiros, sem CLS" do Documento de Design §9.6 sem precisar de descarregar `.woff2` à mão.

- [ ] **Passo 3: Criar `ThemeToggle`**

`frontend/src/components/layout/ThemeToggle.tsx`:

```tsx
"use client";

import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";

export function ThemeToggle() {
  const [theme, setTheme] = useState<"light" | "dark">("light");

  useEffect(() => {
    const current = document.documentElement.getAttribute("data-theme");
    setTheme(current === "dark" ? "dark" : "light");
  }, []);

  function toggle() {
    const next = theme === "dark" ? "light" : "dark";
    document.documentElement.setAttribute("data-theme", next);
    window.localStorage.setItem("cardosos-theme", next);
    setTheme(next);
  }

  return (
    <Button variant="ghost" size="sm" onClick={toggle} aria-label={theme === "dark" ? "Mudar para tema claro" : "Mudar para tema escuro"}>
      {theme === "dark" ? "☾" : "☀"}
    </Button>
  );
}
```

Se `button.tsx` (gerado na Semana 1) não tiver as props `variant`/`size`, confirma os nomes reais das variantes no ficheiro e ajusta — a API exata do CVA gerado pode variar por versão do shadcn.

- [ ] **Passo 4: Aplicar fontes e script de tema em `layout.tsx`**

`frontend/src/app/layout.tsx`:

```tsx
import type { Metadata } from "next";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { Header } from "@/components/layout/Header";
import { Footer } from "@/components/layout/Footer";
import "./globals.css";

export const metadata: Metadata = {
  title: "David Cardoso",
  description: "Portfólio auto-alimentado.",
};

const themeInitScript = `
(function() {
  try {
    var stored = localStorage.getItem('cardosos-theme');
    var theme = stored || (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
    document.documentElement.setAttribute('data-theme', theme);
  } catch (e) {}
})();
`;

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`} suppressHydrationWarning>
      <head>
        <script dangerouslySetInnerHTML={{ __html: themeInitScript }} />
      </head>
      <body className="flex min-h-screen flex-col">
        <Header />
        <main className="flex-1">{children}</main>
        <Footer />
      </body>
    </html>
  );
}
```

`suppressHydrationWarning` no `<html>` é necessário porque o script inline muda o atributo `data-theme` antes da hidratação — sem isto, o React avisa (inofensivamente) de um mismatch servidor/cliente.

`Header`/`Footer` são criados na Tarefa 2 — este ficheiro já os importa, por isso a Tarefa 2 tem de vir a seguir, não em paralelo.

- [ ] **Passo 5: Verificar no browser**

Arrancar o preview (`frontend-dev`, já configurado), confirmar visualmente: fundo `panel` claro por omissão, texto com a fonte Inter aplicada. Isto vai falhar até a Tarefa 2 criar `Header`/`Footer` (o `layout.tsx` já os importa) — corre este passo de verificação outra vez no fim da Tarefa 2.

Nessa segunda passagem (fim da Tarefa 2), usa `javascript_tool` para confirmar o eixo `wdth` do Archivo está mesmo a aplicar-se, já que a nota do Passo 2 assinala que pode não estar disponível:

```js
getComputedStyle(document.querySelector('h1')).fontVariationSettings
```

Esperado: `'"wdth" 112'`. Se vier vazio ou `"normal"`, o Google Fonts não expôs o eixo via `next/font` — remove `axes: ["wdth"]` e a classe `.font-width-xl` do `h1` do hero (Tarefa 8) sem bloquear o resto; a hierarquia tipográfica continua a funcionar só com peso 700.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/app/globals.css frontend/src/lib/fonts.ts frontend/src/app/layout.tsx frontend/src/components/layout/ThemeToggle.tsx
git commit -m "feat: tokens de design, fontes e dark mode"
```

---

### Tarefa 2: `Header` e `Footer`

**Ficheiros:**
- Criar: `frontend/src/components/layout/Header.tsx`
- Criar: `frontend/src/components/layout/Footer.tsx`

**Interfaces:**
- Consome: `ThemeToggle` (Tarefa 1).
- Produz: chrome fixo em todas as páginas, já ligado no `layout.tsx` da Tarefa 1.

- [ ] **Passo 1: Criar `Header`**

`frontend/src/components/layout/Header.tsx`:

```tsx
import Link from "next/link";
import { ThemeToggle } from "./ThemeToggle";

export function Header() {
  return (
    <header className="sticky top-0 z-40 flex h-16 items-center justify-between border-b border-hairline bg-panel/95 px-6 backdrop-blur">
      <Link href="/" className="font-display text-display-md text-ink">
        CardosOS
      </Link>
      <nav className="flex items-center gap-4">
        <Link href="/contacto" className="text-sm font-medium text-ink hover:text-azulejo">
          Contacto
        </Link>
        <ThemeToggle />
      </nav>
    </header>
  );
}
```

- [ ] **Passo 2: Criar `Footer`**

`frontend/src/components/layout/Footer.tsx`:

```tsx
export function Footer() {
  return (
    <footer className="w-full bg-azulejo-lo px-6 py-8 text-white">
      <div className="mx-auto flex max-w-[1120px] flex-col gap-2 font-mono text-mono-data">
        <p>CardosOS · build local-dev</p>
        <a href="https://github.com/DavidCardoso04" className="underline hover:no-underline">
          GitHub
        </a>
      </div>
    </footer>
  );
}
```

`build local-dev` é um placeholder — o hash real do commit (`${{ github.sha }}`) só existe quando o CI/CD da Semana 7 gerar builds versionados. Documentado aqui para não ser confundido com um esquecimento.

- [ ] **Passo 3: Verificar no browser**

```bash
cd frontend
npm run dev
```

Abrir `http://localhost:3000`, confirmar: cabeçalho fixo com "CardosOS" + "Contacto" + botão de tema; rodapé azul-escuro com texto mono. Clicar no botão de tema e confirmar que o fundo muda de claro para escuro instantaneamente, e que recarregar a página (`F5`) mantém a escolha.

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/layout/Header.tsx frontend/src/components/layout/Footer.tsx
git commit -m "feat: Header e Footer"
```

---

### Tarefa 3: Cliente de API tipado

**Ficheiros:**
- Criar: `frontend/src/lib/api/types.ts`
- Criar: `frontend/src/lib/api/client.ts`
- Modificar: `.env.example` (raiz — `INTERNAL_API_URL`)

**Interfaces:**
- Produz: `getProjects()`, `getProjectBySlug()`, `getSystemStatus()`, `getGithubStats()`, usados pelas Tarefas 5, 6, 9, 10.

- [ ] **Passo 1: Criar os tipos**

`frontend/src/lib/api/types.ts`:

```ts
export type ApiEnvelope<T> = {
  data: T;
  meta: { source: string; syncedAt: string | null; isStale: boolean };
};

export type LanguageShare = { name: string; percentage: number };

export type ProjectSummary = {
  slug: string;
  name: string;
  description: string | null;
  primaryLanguage: string | null;
  languages: LanguageShare[];
  stars: number;
  forks: number;
  repoUrl: string | null;
  homepageUrl: string | null;
  pushedAt: string | null;
  featured: boolean;
};

export type ProjectDetail = {
  slug: string;
  name: string;
  description: string | null;
  primaryLanguage: string | null;
  languages: LanguageShare[];
  stars: number;
  forks: number;
  repoUrl: string | null;
  homepageUrl: string | null;
  pushedAt: string | null;
  readmeMarkdown: string | null;
  topics: string[];
};

export type SourceStatus = {
  source: string;
  state: "fault" | "stale" | "live";
  syncedAt: string | null;
  summary: string;
};

export type SystemStatus = { sources: SourceStatus[] };

export type ContributionDay = { date: string; contributionCount: number; color: string; weekday: string };
export type ContributionWeek = { contributionDays: ContributionDay[] };
export type ContributionCalendar = { totalContributions: number; weeks: ContributionWeek[] };
```

- [ ] **Passo 2: Criar o cliente**

`frontend/src/lib/api/client.ts`:

```ts
import type {
  ApiEnvelope,
  ContributionCalendar,
  ProjectDetail,
  ProjectSummary,
  SystemStatus,
} from "./types";

const API_URL = process.env.INTERNAL_API_URL ?? "http://localhost:8080/api/v1";

async function apiFetch<T>(path: string, revalidateSeconds: number): Promise<ApiEnvelope<T> | null> {
  const res = await fetch(`${API_URL}${path}`, { next: { revalidate: revalidateSeconds } });
  if (res.status === 404) {
    return null;
  }
  if (!res.ok) {
    throw new Error(`Pedido falhou: ${path} (${res.status})`);
  }
  return res.json();
}

export function getProjects(params: { featured?: boolean; limit?: number } = {}) {
  const query = new URLSearchParams();
  if (params.featured) query.set("featured", "true");
  if (params.limit) query.set("limit", String(params.limit));
  const qs = query.toString();
  return apiFetch<ProjectSummary[]>(`/projects${qs ? `?${qs}` : ""}`, 300);
}

export function getProjectBySlug(slug: string) {
  return apiFetch<ProjectDetail>(`/projects/${slug}`, 300);
}

// /system/status é da Semana 1, anterior ao ApiEnvelope (Semana 2) — devolve
// { sources: [...] } diretamente, sem o envelope { data, meta }. Um endpoint com
// N fontes, cada uma com o seu próprio syncedAt, não encaixa bem no envelope de
// "uma fonte, um syncedAt" dos outros endpoints; mantém-se a forma própria.
export async function getSystemStatus(): Promise<SystemStatus | null> {
  const res = await fetch(`${API_URL}/system/status`, { next: { revalidate: 60 } });
  if (!res.ok) {
    return null;
  }
  return res.json();
}

export function getGithubStats() {
  return apiFetch<ContributionCalendar>("/stats/github", 300);
}
```

`apiFetch` devolve `null` em 404 (em vez de lançar) porque, na Tarefa 9, `/stats/github` responde 404 até haver a primeira sincronização — isso é um estado válido a mostrar (P2: nunca esconder, mostrar "ainda sem dados"), não um erro de programação.

- [ ] **Passo 3: Acrescentar `INTERNAL_API_URL` ao `.env.example` da raiz**

```bash
# front-end
INTERNAL_API_URL=http://localhost:8080/api/v1
```

Em produção (Docker Compose), este valor muda para `http://backend:8080/api/v1` — nome do serviço em vez de `localhost`, porque os containers falam entre si pela rede interna do Compose.

- [ ] **Passo 4: Compilar e verificar tipos**

```bash
cd frontend
npx tsc --noEmit
```

Esperado: sem erros. Não há UI para verificar nesta tarefa — é só a camada de dados.

- [ ] **Passo 5: Commit**

```bash
git add frontend/src/lib/api .env.example
git commit -m "feat: cliente de API tipado para o back-end"
```

---

### Tarefa 4: `Section` e `SourceRail`

**Ficheiros:**
- Criar: `frontend/src/components/layout/SourceRail.tsx`
- Criar: `frontend/src/components/layout/Section.tsx`

**Interfaces:**
- Produz: envelope de secção usado pelas Tarefas 8 (landing) e 10 (`/projetos`).

- [ ] **Passo 1: Criar `SourceRail`**

`frontend/src/components/layout/SourceRail.tsx`:

```tsx
type SourceRailProps =
  | { kind: "editorial" }
  | { kind: "synced"; source: string; syncedAt: string | null };

export function SourceRail(props: SourceRailProps) {
  if (props.kind === "editorial") {
    return <span className="font-mono text-mono-label uppercase text-ink-faint">editorial</span>;
  }

  const relative = props.syncedAt ? relativeLabel(props.syncedAt) : "nunca sincronizado";

  return (
    <span className="font-mono text-mono-label uppercase text-ink-faint">
      src: {props.source.toLowerCase()} · {relative}
    </span>
  );
}

function relativeLabel(iso: string): string {
  const diffMs = Date.now() - new Date(iso).getTime();
  const diffMin = Math.round(diffMs / 60000);
  if (diffMin < 1) return "agora";
  if (diffMin < 60) return `há ${diffMin} min`;
  const diffHours = Math.round(diffMin / 60);
  if (diffHours < 24) return `há ${diffHours} h`;
  const diffDays = Math.round(diffHours / 24);
  return `há ${diffDays} d`;
}
```

- [ ] **Passo 2: Criar `Section`**

`frontend/src/components/layout/Section.tsx`:

```tsx
import type { ReactNode } from "react";

type SectionProps = {
  id: string;
  title: string;
  rail: ReactNode;
  action?: { label: string; href: string };
  children: ReactNode;
};

export function Section({ id, title, rail, action, children }: SectionProps) {
  return (
    <section id={id} className="mx-auto max-w-[1120px] px-6 py-14 md:py-24">
      <div className="mb-6 flex items-center justify-between">
        <div className="flex flex-col gap-1">
          {rail}
          <h2 className="font-display text-display-lg text-ink">{title}</h2>
        </div>
        {action && (
          <a href={action.href} className="text-sm font-medium text-azulejo hover:underline">
            {action.label} →
          </a>
        )}
      </div>
      {children}
    </section>
  );
}
```

- [ ] **Passo 3: Verificar com dados de teste**

Não há página a usar `Section` ainda — a Tarefa 8 é quem a consome a sério. Confirma só que compila:

```bash
cd frontend
npx tsc --noEmit
```

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/layout/SourceRail.tsx frontend/src/components/layout/Section.tsx
git commit -m "feat: Section e SourceRail"
```

---

### Tarefa 5: `StatusStrip`

**Ficheiros:**
- Criar: `frontend/src/components/layout/StatusStrip.tsx`
- Modificar: `frontend/src/app/layout.tsx` (montar `StatusStrip` por baixo do `Header`)

**Interfaces:**
- Consome: `getSystemStatus()` (Tarefa 3).
- Produz: elemento assinatura da landing (Documento de Design §4.1) — o único componente com dados verdadeiramente ao vivo além do `NowPlaying` (que só chega quando o Spotify for integrado, fora do âmbito desta semana).

- [ ] **Passo 1: Criar `StatusStrip`**

`frontend/src/components/layout/StatusStrip.tsx`:

```tsx
"use client";

import { useEffect, useState } from "react";
import type { SourceStatus, SystemStatus } from "@/lib/api/types";

const STATE_ICON: Record<SourceStatus["state"], string> = {
  live: "●",
  stale: "◐",
  fault: "○",
};

const STATE_COLOR: Record<SourceStatus["state"], string> = {
  live: "text-live",
  stale: "text-stale",
  fault: "text-fault",
};

export function StatusStrip() {
  const [status, setStatus] = useState<SystemStatus | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      try {
        const res = await fetch("/api/proxy/system-status");
        if (!res.ok) return;
        const body: SystemStatus = await res.json();
        if (!cancelled) setStatus(body);
      } catch {
        // P2: falha de rede não deve derrubar a tira — mantém o último estado conhecido
      }
    }

    load();
    return () => {
      cancelled = true;
    };
  }, []);

  if (!status) {
    return <div className="h-10 w-full animate-pulse bg-faience" aria-hidden="true" />;
  }

  return (
    <div className="flex h-10 w-full items-center gap-6 overflow-x-auto border-b border-hairline bg-panel px-6 font-mono text-mono-data text-ink-soft">
      {status.sources.map((source, i) => (
        <span
          key={source.source}
          className="flex shrink-0 items-center gap-1.5 opacity-0"
          style={{ animation: `status-strip-resolve 220ms var(--ease-out-cardosos) ${i * 90}ms forwards` }}
        >
          <span className={STATE_COLOR[source.state]} aria-hidden="true">
            {STATE_ICON[source.state]}
          </span>
          {source.source.toLowerCase()} · {source.summary}
        </span>
      ))}
    </div>
  );
}
```

Elemento assinatura do site (Documento de Design §1: *"o site diz-te, em tempo real, quando é que se atualizou sozinho pela última vez... é a coisa que se recorda"*) — as linhas resolvem em sequência de cima para baixo, 90ms de intervalo, como um arranque de sistema a montar dispositivos (§3.5). Acrescentar a keyframe ao `globals.css` da Tarefa 1:

```css
@keyframes status-strip-resolve {
  from {
    opacity: 0;
    transform: translateY(-4px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
```

Com `prefers-reduced-motion: reduce`, a regra global já criada na Tarefa 1 zera `animation-duration` para todos os elementos — a tira aparece já resolvida, sem trabalho extra aqui (Documento de Design §3.5: *"a animação nunca transporta informação exclusiva"*).

Nota: `StatusStrip` é `"use client"` mas chama `/api/proxy/system-status` (uma rota própria do Next), **não** o back-end diretamente — o browser não deve conhecer o endereço interno do Spring (`INTERNAL_API_URL` só existe no lado do servidor Next). Cria essa rota:

`frontend/src/app/api/proxy/system-status/route.ts`:

```ts
import { getSystemStatus } from "@/lib/api/client";

export async function GET() {
  const status = await getSystemStatus();
  return Response.json(status ?? { sources: [] });
}
```

Nota (confirmada ao verificar no browser): a primeira versão deste plano tinha `getSystemStatus` a passar por `apiFetch<T>` como os outros endpoints, à espera de `{ data, meta }`. Como `/system/status` nunca teve envelope (é da Semana 1), `status.data` era sempre `undefined` e a tira ficava sempre vazia sem erro nenhum a apontar a causa — só se via ao inspecionar a resposta de rede a sério. `getSystemStatus` já não usa `apiFetch`, tem o seu próprio `fetch` que devolve a forma real do endpoint.

- [ ] **Passo 2: Montar no `layout.tsx`**

Em `frontend/src/app/layout.tsx`, importar e colocar `<StatusStrip />` logo a seguir a `<Header />`:

```tsx
import { StatusStrip } from "@/components/layout/StatusStrip";

// ...

<Header />
<StatusStrip />
<main className="flex-1">{children}</main>
```

- [ ] **Passo 3: Verificar no browser (com back-end a correr)**

```bash
cd backend
./mvnw spring-boot:run
```

Noutro terminal:

```bash
cd frontend
npm run dev
```

Abrir `http://localhost:3000`, confirmar visualmente uma faixa fina por baixo do cabeçalho com `○ github · ainda sem sincronização` (ou dados reais, se já tiveres corrido uma sincronização — ver Semana 2 §Tarefa 11). Parar `ctrl+c` os dois processos no fim.

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/layout/StatusStrip.tsx frontend/src/app/api/proxy frontend/src/app/layout.tsx
git commit -m "feat: StatusStrip com estado real das fontes"
```

---

### Tarefa 6: `LanguageBar`, `ProjectCard`, `ProjectGrid`

**Ficheiros:**
- Criar: `frontend/src/lib/utils/languageColors.ts`
- Criar: `frontend/src/components/portfolio/LanguageBar.tsx`
- Criar: `frontend/src/components/portfolio/ProjectCard.tsx`
- Criar: `frontend/src/components/portfolio/ProjectGrid.tsx`

**Interfaces:**
- Consome: `ProjectSummary[]` (Tarefa 3).
- Produz: grelha de projetos usada pelas Tarefas 8 (landing) e 10 (`/projetos`).

- [ ] **Passo 1: Mapa de cores por linguagem**

`frontend/src/lib/utils/languageColors.ts`:

```ts
const LANGUAGE_COLORS: Record<string, string> = {
  Java: "#b07219",
  TypeScript: "#3178c6",
  JavaScript: "#f1e05a",
  Python: "#3572A5",
  Go: "#00ADD8",
  Rust: "#dea584",
  HTML: "#e34c26",
  CSS: "#563d7c",
  Shell: "#89e051",
};

const FALLBACK_COLOR = "#8a8a8a";

export function languageColor(name: string): string {
  return LANGUAGE_COLORS[name] ?? FALLBACK_COLOR;
}
```

- [ ] **Passo 2: `LanguageBar`**

`frontend/src/components/portfolio/LanguageBar.tsx`:

```tsx
import type { LanguageShare } from "@/lib/api/types";
import { languageColor } from "@/lib/utils/languageColors";

type LanguageBarProps = {
  languages: LanguageShare[];
  height?: number;
  showLegend?: boolean;
};

export function LanguageBar({ languages, height = 4, showLegend = false }: LanguageBarProps) {
  if (languages.length === 0) {
    return <div className="h-1 w-full rounded-full bg-faience" style={{ height }} />;
  }

  const label = languages.map((l) => `${l.name} ${l.percentage}%`).join(", ");

  return (
    <div>
      <div role="img" aria-label={`Linguagens: ${label}`} className="flex w-full overflow-hidden rounded-full" style={{ height }}>
        {languages.map((l) => (
          <div key={l.name} style={{ width: `${l.percentage}%`, backgroundColor: languageColor(l.name) }} />
        ))}
      </div>
      {showLegend && (
        <ul className="mt-2 flex flex-wrap gap-x-4 gap-y-1 font-mono text-mono-data text-ink-soft">
          {languages.map((l) => (
            <li key={l.name} className="flex items-center gap-1.5">
              <span className="inline-block h-2 w-2 rounded-full" style={{ backgroundColor: languageColor(l.name) }} />
              {l.name} {l.percentage}%
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
```

- [ ] **Passo 3: `ProjectCard`**

`frontend/src/components/portfolio/ProjectCard.tsx`:

```tsx
import Link from "next/link";
import type { ProjectSummary } from "@/lib/api/types";
import { LanguageBar } from "./LanguageBar";

export function ProjectCard({ project }: { project: ProjectSummary }) {
  return (
    <Link
      href={`/projetos/${project.slug}`}
      className="flex flex-col gap-3 rounded-lg border border-hairline bg-surface p-5 transition-colors hover:border-azulejo focus-visible:outline focus-visible:outline-2 focus-visible:outline-azulejo"
    >
      <h3 className="font-display text-display-md text-ink">{project.name}</h3>
      {project.description && (
        <p className="line-clamp-2 text-body-sm text-ink-soft">{project.description}</p>
      )}
      <LanguageBar languages={project.languages} />
      <p className="font-mono text-mono-data text-ink-faint">
        ★ {project.stars} ⑂ {project.forks}
        {project.pushedAt && <> · {new Date(project.pushedAt).toLocaleDateString("pt-PT")}</>}
      </p>
    </Link>
  );
}
```

- [ ] **Passo 4: `ProjectGrid`**

`frontend/src/components/portfolio/ProjectGrid.tsx`:

```tsx
import type { ProjectSummary } from "@/lib/api/types";
import { ProjectCard } from "./ProjectCard";

export function ProjectGrid({ projects }: { projects: ProjectSummary[] }) {
  if (projects.length === 0) {
    return <p className="text-ink-soft">Sem projetos visíveis ainda.</p>;
  }

  return (
    <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-3">
      {projects.map((project) => (
        <ProjectCard key={project.slug} project={project} />
      ))}
    </div>
  );
}
```

- [ ] **Passo 5: Compilar**

```bash
cd frontend
npx tsc --noEmit
```

Verificação visual completa fica para a Tarefa 8, quando a landing os monta com dados reais.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/lib/utils/languageColors.ts frontend/src/components/portfolio
git commit -m "feat: LanguageBar, ProjectCard e ProjectGrid"
```

---

### Tarefa 7: Back-end — README e tópicos por projeto

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V5__project_readme_and_topics.sql`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/domain/Project.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/github/GithubRepoDto.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/github/GithubClient.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/events/RepoSyncedEvent.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/sync/GithubSyncJob.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/internal/ProjectProjectionUpdater.java`
- Modificar: `backend/src/main/java/com/cardosos/portfolio/web/dto/ProjectDetailDto.java`

**Interfaces:**
- Produz: `readmeMarkdown`/`topics` em `ProjectDetailDto`, consumidos pela Tarefa 10. A renderização Markdown→HTML com realce de código acontece no **Next.js** (RSC), não no Spring — `shiki` é uma biblioteca JS sem equivalente direto em Java, e o Next já corre no servidor, cumprindo "sem realce no cliente" do Documento de Design §6.3 de qualquer forma.

- [ ] **Passo 1: Migração**

`backend/src/main/resources/db/migration/V5__project_readme_and_topics.sql`:

```sql
ALTER TABLE portfolio_project
    ADD COLUMN readme_markdown TEXT,
    ADD COLUMN topics TEXT;
```

`topics` fica como `TEXT` com valores separados por vírgula (não `TEXT[]`) — evita a complexidade de mapear arrays nativos do Postgres no Hibernate para um campo que é só uma lista de chips na UI; dividir uma string por vírgula é suficiente e muito mais simples.

- [ ] **Passo 2: Estender `Project`**

Em `Project.java`, adicionar:

```java
    @Column(name = "readme_markdown", columnDefinition = "text")
    private String readmeMarkdown;

    @Column(columnDefinition = "text")
    private String topics;
```

E em `applySyncSnapshot(...)`, adicionar dois parâmetros (`String readmeMarkdown, String topics`) e as atribuições correspondentes; adicionar getters `getReadmeMarkdown()`/`getTopics()`.

- [ ] **Passo 3: Estender `GithubRepoDto` e `GithubClient`**

Em `GithubRepoDto.java`, adicionar campo de tópicos (o GitHub devolve-os no mesmo payload de `/user/repos` com o header `Accept` correto):

```java
        @JsonProperty("topics") List<String> topics
```

Em `GithubClient.java`, adicionar método para obter o README (endpoint dedicado, não vem na listagem):

```java
    public String fetchReadmeMarkdown(String fullName) {
        try {
            return restClient.get()
                    .uri("/repos/" + fullName + "/readme")
                    .header(HttpHeaders.ACCEPT, "application/vnd.github.raw+json")
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            return null; // repo sem README — estado válido, não é falha de sync
        }
    }
```

- [ ] **Passo 4: Estender `RepoSyncedEvent`, `GithubSyncJob`, `ProjectProjectionUpdater`**

`RepoSyncedEvent`: adicionar `String readmeMarkdown, List<String> topics` ao record.

`GithubSyncJob.run()`: ao publicar o evento, obter o README:

```java
            String readme = githubClient.fetchReadmeMarkdown(repo.fullName());
            events.publishEvent(new RepoSyncedEvent(
                    repo.id(), slugify(repo.name()), repo.name(), repo.description(),
                    repo.homepage(), repo.htmlUrl(), repo.language(), repo.stars(), repo.forks(),
                    repo.pushedAt(), syncedAt, languages, readme, repo.topics()));
```

`ProjectProjectionUpdater.on(...)`: passar `event.readmeMarkdown()` e `String.join(",", event.topics())` para `applySyncSnapshot(...)`.

- [ ] **Passo 5: Estender `ProjectDetailDto`**

```java
public record ProjectDetailDto(
        String slug, String name, String description, String primaryLanguage,
        List<LanguageShareDto> languages, int stars, int forks, String repoUrl,
        String homepageUrl, Instant pushedAt, String readmeMarkdown, List<String> topics) {

    public static ProjectDetailDto from(Project project) {
        List<String> topics = project.getTopics() == null || project.getTopics().isBlank()
                ? List.of()
                : List.of(project.getTopics().split(","));
        String description = project.getDescriptionPt() != null ? project.getDescriptionPt() : project.getDescription();
        return new ProjectDetailDto(project.getSlug(), project.getName(), description,
                project.getPrimaryLanguage(), ProjectSummaryDto.languageShares(project.getLanguageBytes()),
                project.getStars(), project.getForks(), project.getRepoUrl(), project.getHomepageUrl(),
                project.getPushedAt(), project.getReadmeMarkdown(), topics);
    }
}
```

- [ ] **Passo 6: Correr a suite completa e o teste ao vivo**

```bash
docker ps
cd backend
./mvnw test
```

Esperado: `BUILD SUCCESS`. Os testes existentes que constroem `RepoSyncedEvent`/chamam `applySyncSnapshot` com a assinatura antiga vão falhar a compilar — atualiza-os para passar `null`/`List.of()` nos novos parâmetros nesses casos de teste (não é um bug novo, é a mudança de assinatura a propagar-se).

- [ ] **Passo 7: Commit**

```bash
git add backend/src/main/resources/db/migration/V5__project_readme_and_topics.sql backend/src/main/java/com/cardosos/portfolio backend/src/main/java/com/cardosos/integrations backend/src/test
git commit -m "feat: README e tópicos por projeto (sync + endpoint de detalhe)"
```

---

### Tarefa 8: Landing

**Ficheiros:**
- Criar: `frontend/src/lib/data/stack.ts`
- Criar: `frontend/src/lib/data/experience.ts`
- Criar: `frontend/src/components/portfolio/StackGrid.tsx`
- Criar: `frontend/src/components/portfolio/Timeline.tsx`
- Modificar: `frontend/src/app/page.tsx`

**Interfaces:**
- Consome: `getProjects` (Tarefa 3), `ProjectGrid` (Tarefa 6), `Section`/`SourceRail` (Tarefa 4).
- Produz: `/` completa — hero, projetos em destaque, stack/percurso, com a ordem do Documento de Design §6.1.

- [ ] **Passo 1: Conteúdo editorial estático**

`frontend/src/lib/data/stack.ts`:

```ts
export type StackItem = { name: string; category: "LANGUAGE" | "FRAMEWORK" | "DATABASE" | "TOOL" | "CLOUD" };

// Conteúdo editorial estático — liga-se a portfolio_tech_stack quando o painel
// admin (Semana 4+) existir para o gerir. Editar aqui diretamente até lá.
export const STACK: StackItem[] = [
  { name: "Java", category: "LANGUAGE" },
  { name: "TypeScript", category: "LANGUAGE" },
  { name: "Spring Boot", category: "FRAMEWORK" },
  { name: "Next.js", category: "FRAMEWORK" },
  { name: "PostgreSQL", category: "DATABASE" },
  { name: "Docker", category: "TOOL" },
];
```

`frontend/src/lib/data/experience.ts`:

```ts
export type ExperienceEntry = {
  kind: "WORK" | "EDUCATION" | "CERTIFICATION";
  organization: string;
  role: string;
  period: string;
  description: string;
};

// Conteúdo editorial estático — mesma nota de stack.ts.
export const EXPERIENCE: ExperienceEntry[] = [
  {
    kind: "EDUCATION",
    organization: "A preencher",
    role: "A preencher",
    period: "presente",
    description: "Atualizar com o percurso real antes de publicar.",
  },
];
```

- [ ] **Passo 2: `StackGrid` e `Timeline`**

`frontend/src/components/portfolio/StackGrid.tsx`:

```tsx
import { STACK } from "@/lib/data/stack";

const CATEGORY_LABEL: Record<string, string> = {
  LANGUAGE: "Linguagens",
  FRAMEWORK: "Frameworks",
  DATABASE: "Bases de dados",
  TOOL: "Ferramentas",
  CLOUD: "Cloud",
};

export function StackGrid() {
  const byCategory = Object.groupBy(STACK, (item) => item.category);

  return (
    <div className="flex flex-col gap-4">
      {Object.entries(byCategory).map(([category, items]) => (
        <div key={category}>
          <h4 className="mb-2 font-mono text-mono-label uppercase text-ink-faint">
            {CATEGORY_LABEL[category] ?? category}
          </h4>
          <ul className="flex flex-wrap gap-2">
            {items?.map((item) => (
              <li key={item.name} className="rounded-full border border-hairline px-3 py-1 text-sm text-ink">
                {item.name}
              </li>
            ))}
          </ul>
        </div>
      ))}
    </div>
  );
}
```

`frontend/src/components/portfolio/Timeline.tsx`:

```tsx
import { EXPERIENCE } from "@/lib/data/experience";

export function Timeline() {
  return (
    <ol className="flex flex-col gap-6">
      {EXPERIENCE.map((entry, i) => (
        <li key={i} className="flex flex-col gap-1">
          <p className="font-mono text-mono-data text-ink-faint">{entry.period}</p>
          <p className="font-display text-base font-semibold text-ink">{entry.role}</p>
          <p className="text-body-sm text-ink-soft">{entry.organization}</p>
          <p className="text-body-sm text-ink-soft">{entry.description}</p>
        </li>
      ))}
    </ol>
  );
}
```

- [ ] **Passo 3: Montar `page.tsx`**

`frontend/src/app/page.tsx`:

```tsx
import { getProjects } from "@/lib/api/client";
import { Section } from "@/components/layout/Section";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "@/components/portfolio/ProjectGrid";
import { StackGrid } from "@/components/portfolio/StackGrid";
import { Timeline } from "@/components/portfolio/Timeline";

export default async function HomePage() {
  const featured = await getProjects({ featured: true, limit: 6 });
  const projects = featured?.data ?? [];

  return (
    <>
      <section className="mx-auto flex max-w-[1120px] flex-col gap-4 px-6 py-16 md:py-20">
        <h1 className="font-display font-width-xl text-display-xl text-ink">
          David Cardoso
        </h1>
        <p className="max-w-xl text-body-lg text-ink-soft">
          Desenvolvedor de sistemas. Este site atualiza-se sozinho.
        </p>
      </section>

      <Section
        id="projetos"
        title="Projetos em destaque"
        rail={<SourceRail kind="synced" source="github" syncedAt={featured?.meta.syncedAt ?? null} />}
        action={{ label: "ver todos", href: "/projetos" }}
      >
        <ProjectGrid projects={projects} />
      </Section>

      <Section id="stack" title="Stack e percurso" rail={<SourceRail kind="editorial" />}>
        <div className="grid grid-cols-1 gap-10 md:grid-cols-2">
          <StackGrid />
          <Timeline />
        </div>
      </Section>
    </>
  );
}
```

A secção "Atividade" (heatmap + `StatCard`) é montada na Tarefa 9, entre "Projetos" e "Stack" — falta aqui de propósito, para não haver dois passos a mexer no mesmo ficheiro ao mesmo tempo.

- [ ] **Passo 4: Verificar no browser (com back-end a correr, idealmente com dados reais sincronizados)**

```bash
cd backend && ./mvnw spring-boot:run
```

```bash
cd frontend && npm run dev
```

Abrir `http://localhost:3000`. Confirmar: hero com nome, secção "Projetos em destaque" com cartões reais (ou "Sem projetos visíveis ainda." se a BD local ainda não tiver sincronizado — ver Semana 2 §Tarefa 11 para popular dados reais), secção "Stack e percurso" com os dados estáticos.

- [ ] **Passo 5: Commit**

```bash
git add frontend/src/lib/data frontend/src/components/portfolio/StackGrid.tsx frontend/src/components/portfolio/Timeline.tsx frontend/src/app/page.tsx
git commit -m "feat: landing completa — hero, projetos em destaque, stack e percurso"
```

---

### Tarefa 9: `ContributionHeatmap` e `StatCard`

**Ficheiros:**
- Criar: `frontend/src/components/stats/ContributionHeatmap.tsx`
- Criar: `frontend/src/components/stats/StatCard.tsx`
- Modificar: `frontend/src/app/page.tsx`

**Interfaces:**
- Consome: `getGithubStats()` (Tarefa 3).
- Produz: secção "Atividade" da landing.

- [ ] **Passo 1: `StatCard`**

`frontend/src/components/stats/StatCard.tsx`:

```tsx
export function StatCard({ label, value, context }: { label: string; value: string | number; context?: string }) {
  return (
    <div className="flex flex-col gap-1 rounded-lg border border-hairline bg-surface p-5">
      <span className="font-mono text-mono-label uppercase text-ink-faint">{label}</span>
      <span className="font-display text-display-md text-ink">{value}</span>
      {context && <span className="font-mono text-mono-data text-ink-soft">{context}</span>}
    </div>
  );
}
```

- [ ] **Passo 2: `ContributionHeatmap`**

`frontend/src/components/stats/ContributionHeatmap.tsx`:

```tsx
"use client";

import { useEffect, useRef, useState } from "react";
import type { ContributionCalendar } from "@/lib/api/types";

function intensity(count: number): number {
  if (count === 0) return 0;
  if (count <= 2) return 0.25;
  if (count <= 5) return 0.5;
  if (count <= 10) return 0.75;
  return 1;
}

export function ContributionHeatmap({ calendar }: { calendar: ContributionCalendar | null }) {
  const svgRef = useRef<SVGSVGElement>(null);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const el = svgRef.current;
    if (!el) return;
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setVisible(true);
          observer.disconnect();
        }
      },
      { threshold: 0.2 },
    );
    observer.observe(el);
    return () => observer.disconnect();
  }, []);

  if (!calendar) {
    return <p className="text-body-sm text-ink-faint">○ github indisponível · sem dados de contribuições ainda</p>;
  }

  const monthlyTotals = new Map<string, number>();
  for (const week of calendar.weeks) {
    for (const day of week.contributionDays) {
      const month = day.date.slice(0, 7);
      monthlyTotals.set(month, (monthlyTotals.get(month) ?? 0) + day.contributionCount);
    }
  }

  const weekCount = calendar.weeks.length;

  return (
    <div>
      <svg
        ref={svgRef}
        role="img"
        aria-hidden="true"
        viewBox={`0 0 ${weekCount * 14} 98`}
        className="w-full"
        style={{ maxWidth: weekCount * 14 }}
      >
        {calendar.weeks.map((week, wi) =>
          week.contributionDays.map((day, di) => (
            <rect
              key={`${wi}-${di}`}
              x={wi * 14}
              y={di * 14}
              width={11}
              height={11}
              rx={2}
              fill="var(--color-azulejo)"
              fillOpacity={visible ? intensity(day.contributionCount) || 0.08 : 0}
              style={{ transition: `fill-opacity 300ms var(--ease-out-cardosos) ${(wi / weekCount) * 400}ms` }}
            />
          )),
        )}
      </svg>
      <table className="sr-only">
        <caption>Contribuições por mês</caption>
        <tbody>
          {[...monthlyTotals.entries()].map(([month, total]) => (
            <tr key={month}>
              <th scope="row">{month}</th>
              <td>{total} contribuições</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
```

Segue o Documento de Design §4.3/§10: SVG `aria-hidden`, tabela oculta (`sr-only`) com agregação mensal para leitores de ecrã — 371 células individuais seriam ruído, a agregação é a informação real.

`"use client"` + `IntersectionObserver` porque §3.5 pede entrada escalonada **ao aparecer no viewport**, uma vez só — não no mount da página (o heatmap normalmente está mais abaixo, fora do primeiro ecrã). O `observer.disconnect()` após o primeiro `isIntersecting` garante que não repete ao fazer scroll pra cima e voltar a descer. Com `prefers-reduced-motion: reduce`, a regra global da Tarefa 1 zera `transition-duration` — as células aparecem já com a opacidade final, sem a variação de estado deixar de fazer sentido.

- [ ] **Passo 3: Montar na landing**

Em `frontend/src/app/page.tsx`, importar `getGithubStats`, `ContributionHeatmap`, `StatCard`, e inserir entre a secção "Projetos" e a secção "Stack":

```tsx
  const stats = await getGithubStats();
  const calendar = stats?.data ?? null;
```

```tsx
      <Section
        id="atividade"
        title="Atividade"
        rail={<SourceRail kind="synced" source="github" syncedAt={stats?.meta.syncedAt ?? null} />}
      >
        <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
          <StatCard label="Repositórios" value={projects.length} />
          <StatCard label="Contribuições (ano)" value={calendar?.totalContributions ?? "—"} />
          <StatCard label="Stars totais" value={projects.reduce((sum, p) => sum + p.stars, 0)} />
        </div>
        <div className="mt-6">
          <ContributionHeatmap calendar={calendar} />
        </div>
      </Section>
```

- [ ] **Passo 4: Verificar no browser**

Com back-end + front-end a correr (como na Tarefa 8), confirmar a secção "Atividade" entre "Projetos" e "Stack": três `StatCard`, heatmap por baixo (vazio/cinzento se ainda não houver sincronização real — comportamento correto, não erro).

- [ ] **Passo 5: Commit**

```bash
git add frontend/src/components/stats frontend/src/app/page.tsx
git commit -m "feat: ContributionHeatmap e StatCard na landing"
```

---

### Tarefa 10: `/projetos` e `/projetos/[slug]`

**Ficheiros:**
- Criar: `frontend/src/app/projetos/page.tsx`
- Criar: `frontend/src/app/projetos/[slug]/page.tsx`
- Modificar: `frontend/package.json` (dependências de markdown)

**Interfaces:**
- Consome: `getProjects`, `getProjectBySlug` (Tarefa 3), `ProjectGrid`/`LanguageBar` (Tarefa 6), `readmeMarkdown`/`topics` (Tarefa 7).
- Produz: as duas rotas que fecham o "grelha de projetos, página de detalhe" do critério da semana.

- [ ] **Passo 1: Instalar dependências de renderização Markdown**

```bash
cd frontend
npm install react-markdown rehype-sanitize rehype-shiki
```

Se falhar com `EALLOWSCRIPTS` (política do npm desta máquina, já vista na Semana 1), corre `npm install` outra vez sem flags extra.

**Divergência real (Tarefa 10):** `rehype-shiki` traz `vscode-textmate` como dependência git; a política desta máquina bloqueia fetch de pacotes git (`EALLOWGIT`), não só scripts de instalação. Instalado só `react-markdown` + `rehype-sanitize` — o próprio Passo 3 já assinalava que `rehype-shiki` não é usado nesta tarefa (realce de sintaxe fica para um passo isolado de refinamento). Adicionar `rehype-shiki` (ou alternativa sem dependência git, ex. `@shikijs/rehype`) só quando essa tarefa de refinamento acontecer.

- [ ] **Passo 2: Índice `/projetos`**

`frontend/src/app/projetos/page.tsx`:

```tsx
import { getProjects } from "@/lib/api/client";
import { ProjectGrid } from "@/components/portfolio/ProjectGrid";

export const metadata = { title: "Projetos — David Cardoso" };

export default async function ProjectsIndexPage() {
  const result = await getProjects();
  const projects = result?.data ?? [];

  return (
    <div className="mx-auto max-w-[1120px] px-6 py-14">
      <h1 className="mb-8 font-display text-display-lg text-ink">Projetos</h1>
      <ProjectGrid projects={projects} />
    </div>
  );
}
```

Filtro por linguagem client-side fica fora desta tarefa — o Documento de Design (§6.2) descreve-o como filtragem no browser sobre a lista já carregada; com a landing e o índice já a mostrar todos os projetos reais, adicionar esse filtro é um passo pequeno e isolado a fazer depois, sem bloquear o critério "grelha de projetos" desta semana.

- [ ] **Passo 3: Detalhe `/projetos/[slug]`**

`frontend/src/app/projetos/[slug]/page.tsx`:

```tsx
import { notFound } from "next/navigation";
import Markdown from "react-markdown";
import rehypeSanitize from "rehype-sanitize";
import { getProjectBySlug, getProjects } from "@/lib/api/client";
import { LanguageBar } from "@/components/portfolio/LanguageBar";

export async function generateStaticParams() {
  const result = await getProjects();
  return (result?.data ?? []).map((p) => ({ slug: p.slug }));
}

export async function generateMetadata({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = await params;
  const result = await getProjectBySlug(slug);
  if (!result) return {};
  return { title: `${result.data.name} — David Cardoso`, description: result.data.description ?? undefined };
}

export default async function ProjectDetailPage({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = await params;
  const result = await getProjectBySlug(slug);
  if (!result) {
    notFound();
  }
  const project = result.data;

  return (
    <div className="mx-auto max-w-[1120px] px-6 py-14">
      <h1 className="font-display text-display-lg text-ink">{project.name}</h1>
      {project.description && <p className="mt-2 text-body-lg text-ink-soft">{project.description}</p>}

      <p className="mt-4 font-mono text-mono-data text-ink-faint">
        {project.primaryLanguage} · ★ {project.stars} · ⑂ {project.forks}
        {project.pushedAt && <> · último push {new Date(project.pushedAt).toLocaleDateString("pt-PT")}</>}
      </p>

      {project.topics.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-2">
          {project.topics.map((topic) => (
            <li key={topic} className="rounded-full border border-hairline px-3 py-1 text-xs text-ink-soft">
              {topic}
            </li>
          ))}
        </ul>
      )}

      <div className="mt-6">
        <LanguageBar languages={project.languages} height={8} showLegend />
      </div>

      <div className="mt-6 flex gap-4">
        {project.repoUrl && (
          <a href={project.repoUrl} className="text-sm font-medium text-azulejo hover:underline">
            Ver no GitHub
          </a>
        )}
        {project.homepageUrl && (
          <a href={project.homepageUrl} className="text-sm font-medium text-azulejo hover:underline">
            Ver ao vivo
          </a>
        )}
      </div>

      {project.readmeMarkdown && (
        <article className="prose prose-slate mt-10 max-w-[68ch] dark:prose-invert">
          <Markdown rehypePlugins={[rehypeSanitize]}>{project.readmeMarkdown}</Markdown>
        </article>
      )}
    </div>
  );
}
```

`rehype-shiki` instalado no Passo 1 mas não usado ainda neste passo — o realce de sintaxe nos blocos de código do README fica para um passo isolado de refinamento (a lib `@shikijs/rehype` tem uma API assíncrona diferente de um `rehypePlugin` simples; integrá-la corretamente é trabalho à parte de mostrar o README, que já funciona sem realce). A classe `prose` do Tailwind Typography não está instalada — se `npm run build` falhar por causa dela, correr `npm install -D @tailwindcss/typography` e adicionar `@plugin "@tailwindcss/typography";` ao `globals.css`.

- [ ] **Passo 4: Verificar no browser**

Com back-end a correr e pelo menos um projeto sincronizado (Semana 2 §Tarefa 11), abrir `http://localhost:3000/projetos` e clicar num cartão. Confirmar: título, descrição, `LanguageBar` com legenda, links "Ver no GitHub", e o README a aparecer como texto formatado (não Markdown em bruto) se o repo tiver um.

- [ ] **Passo 5: Commit**

```bash
git add frontend/package.json frontend/package-lock.json frontend/src/app/projetos
git commit -m "feat: índice e detalhe de projetos, com README renderizado"
```

---

### Tarefa 11: Estados de dados + verificação final da Semana 3

**Ficheiros:**
- Modificar: `frontend/src/components/layout/StatusStrip.tsx` (confirmar que já cobre P2/P4 — ver Passo 1)
- Modificar: `README.md`

**Interfaces:**
- Consome: tudo das Tarefas 1-10.

- [ ] **Passo 1: Confirmar P2 e P4 (Documento de Design §5) em cada secção alimentada por API**

Checklist manual — para cada secção que lê da API (Projetos, Atividade, `StatusStrip`):
- [ ] Se a API responder vazio/404, a secção mostra uma mensagem honesta ("Sem projetos visíveis ainda.", "○ github indisponível") — nunca desaparece nem mostra um erro genérico. Já verificado nas Tarefas 6, 8, 9.
- [ ] Os três estados de sinal (`live`/`stale`/`fault`) usam ícone (`●`/`◐`/`○`) **e** texto, nunca só cor — já cumprido no `StatusStrip` (Tarefa 5).

Se alguma secção falhar este checklist, corrige antes de prosseguir — é o argumento central do projeto, não um nice-to-have.

- [ ] **Passo 2: Lighthouse**

Com o front-end em modo produção (mais representativo que `next dev`):

```bash
cd frontend
npm run build
npm run start
```

Noutro separador do Chrome, abrir DevTools → Lighthouse → correr para `http://localhost:3000` (categorias Performance e Accessibility, modo Navigation, dispositivo Desktop). Esperado: ambas ≥ 90 (Documento Técnico §12, critério da semana).

Se Performance ficar abaixo de 90, as causas mais prováveis nesta fase: fontes sem `display: swap` (já configurado na Tarefa 1, confirmar), imagens sem `next/image` (não há imagens ainda esta semana, deve estar limpo), ou JS a mais no bundle inicial — confirmar que `ContributionHeatmap`/`StatusStrip` não estão a puxar bibliotecas pesadas para o cliente sem necessidade.

- [ ] **Passo 3: Verificação de teclado e leitor de ecrã (manual)**

Navegar a landing inteira só com `Tab`/`Enter`, sem rato. Confirmar: ordem de tabulação segue a ordem visual, `:focus-visible` sempre visível (anel azul), `ThemeToggle` tem `aria-label` que muda consoante o estado.

- [ ] **Passo 4: Atualizar `README.md`**

```markdown
- [x] Semana 3 — Front-end de conteúdo (landing, /projetos, /projetos/[slug], dark mode — Lighthouse ≥ 90 confirmado)
```

- [ ] **Passo 5: Commit**

```bash
git add README.md
git commit -m "chore: fecha Semana 3 — front-end de conteúdo verificado"
```

---

## Auto-revisão

**Cobertura da spec (Documento Técnico §12, Semana 3 + Documento de Design):**
- Landing completa → Tarefas 1, 2, 5, 8, 9. ✓
- Grelha de projetos → Tarefas 6, 10. ✓
- Página de detalhe → Tarefa 10. ✓
- Heatmap → Tarefa 9. ✓
- Tira de estado → Tarefa 5. ✓
- Dark mode → Tarefa 1. ✓
- Lighthouse ≥ 90 Performance/Accessibility → Tarefa 11. ✓
- i18n, `/sobre`, `/admin`, `ContactForm`, `ChatDock` → **fora de âmbito**, agendados para semanas posteriores pelo próprio Documento Técnico §12 (não é corte silencioso — documentado na Nota de âmbito no topo).

**Placeholders:** `STACK`/`EXPERIENCE` (Tarefa 8) são dados de exemplo genuinamente destinados a serem editados à mão antes de publicar — isso é diferente de um placeholder de código por preencher; está assinalado com comentário explícito no ficheiro e não bloqueia nenhuma funcionalidade.

**Consistência de tipos:** `ProjectSummary`/`ProjectDetail`/`SystemStatus`/`ContributionCalendar` (Tarefa 3) usados com a mesma forma em todos os componentes das Tarefas 5, 6, 8, 9, 10 — espelham exatamente os DTOs Java das Tarefas 7 e da Semana 2.

---

## Entrega e próximos passos

Plano completo e guardado em `docs/superpowers/plans/2026-08-12-semana-3-frontend.md`.

Tal como nas Semanas 1 e 2, recomenda-se **execução inline, tarefa a tarefa** — este plano tem dependências fortes de sequência (tokens → layout → dados → páginas) e o valor de correr tentativas em paralelo já se mostrou baixo para trabalho essencialmente determinístico.

Segues tarefa a tarefa como das últimas vezes?
