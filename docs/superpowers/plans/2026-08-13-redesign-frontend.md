# CardosOS — Redesign do Front-end — Plano de Implementação

> **Para workers agênticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:subagent-driven-development (recomendado) ou superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`) para acompanhamento.

## Progresso (atualizado 2026-08-13)

- [x] Tarefa 1 — Tokens, fontes, layout base (`66feac0`)
- [x] Tarefa 2 — Dicionário PT/EN e LocaleProvider (`a8132a1`)
- [x] Tarefa 3 — Nav e Footer (`9014b2a`)
- [x] Tarefa 4 — Hero (`848e993`)
- [x] Tarefa 5 — Secção Sobre + cartão AGORA (`d944fbb`)
- [x] Tarefa 6 — Secção Projetos (`c73b704`)
- [x] Tarefa 7 — Secção Experiência (`00339fb`)
- [x] Tarefa 8 — Secção Stack (`7146bdd`)
- [x] Tarefa 9 — Secção CTA final (`7713eb5`)
- [x] Tarefa 10 — ChatDock (`125ed00`)
- [x] Tarefa 11 — Páginas de projetos + verificação final (`a078502` + fix de contraste `20b8942`)

**Redesign completo.** Lighthouse em produção: Performance 95, Accessibility 100, zero falhas de acessibilidade.

Dois achados reais durante a execução, ambos corrigidos:
1. **Durações da experiência contavam menos um mês.** `end` é o primeiro dia do último mês trabalhado, por isso a contagem tem de ser inclusiva nos dois extremos (Jan 2022 a Ago 2022 são 8 meses, não 7). Corrigido em `monthsBetween`.
2. **A paleta do mockup falhava o contraste WCAG AA em 27 elementos.** Todo o texto mono pequeno esbatido (`.62`/`.42`/`.28` de opacidade da tinta) ficava entre 1.9:1 e 2.7:1, muito abaixo do mínimo de 4.5:1. Os tokens foram escurecidos para `.72`/`.64`/`.60`, mantendo a hierarquia de três níveis. Foi a decisão certa por a paleta ser nossa e alterável — ao contrário da Semana 3, em que os valores vinham fixos do Documento de Design e a falha teve de ficar.

**Objetivo:** Substituir o front-end atual pelo desenho do mockup `CardosOS Landing.dc (3).html` — nova paleta, nova tipografia, nova estrutura de landing — mantendo intactos o contrato de API (`lib/api/`) e o back-end.

**Arquitetura:** Server Components continuam a buscar os dados (`getProjects`, `getSystemStatus`); as secções com texto traduzível passam a Client Components que leem o locale de um `LocaleProvider` (contexto no cliente) e recebem os dados por props. Nenhuma chamada nova ao back-end — o cliente de API da Semana 3 fica exatamente como está.

**Tech Stack:** Next.js 16 (App Router), TypeScript, Tailwind CSS v4, `next/font` (Archivo, Inter, JetBrains Mono). Sem bibliotecas novas.

## Decisões tomadas com o utilizador (2026-08-13)

Estas respostas fecham as ambiguidades entre o mockup e o que já existe. Não voltar a questioná-las durante a execução:

1. **Âmbito: sistema todo.** O nav, as cores e a tipografia do mockup passam a ser a base global — não é só a landing. `Header`/`Footer`/tokens são substituídos e as outras páginas herdam-nos.
2. **Dark mode desaparece.** O mockup tem um único tema (fundo bege claro, secção Experiência escura por desenho, não por tema). `ThemeToggle` e todo o mecanismo `data-theme` saem. Isto **reverte deliberadamente** a Tarefa 1 da Semana 3 — está registado aqui para não parecer uma regressão acidental a quem ler o git log.
3. **Secções sem API real (AGORA, chat) entram já com dados de exemplo**, com nota visível a dizer que são dados de exemplo. As APIs chegam nas Semanas 4/5+.
4. **Toggle PT/EN entra já**, como troca de texto no cliente — não é a i18n completa (`next-intl` + rotas por locale) que continua agendada para a Semana 8.
5. **Heatmap e StatCards saem da landing.** `ContributionHeatmap.tsx` e `StatCard.tsx` ficam no repositório sem uso — o mockup não tem essa secção. Não apagar os ficheiros: voltam quando houver uma página de estatísticas.
6. **Secção Stack fica**, adaptada ao novo estilo — é uma secção a mais face ao mockup, pedida explicitamente.
7. **Cartões de projeto têm conteúdo editorial estático por projeto** (excerto de código + categoria Feito/A explorar), num ficheiro à parte tipo `lib/data/stack.ts`. Projetos sincronizados sem entrada editorial aparecem **sem** painel de código — nunca com código inventado.

## Restrições globais

- Valores de cor, tipografia e espaçamento copiados **exatamente** do mockup — não inventar valores nem "melhorar" à mão.
- `"use client"` só onde há estado, evento, API do browser, ou consumo do locale. As páginas continuam a buscar dados no servidor.
- Nenhuma alteração a `lib/api/client.ts` nem a `lib/api/types.ts` — o contrato com o back-end não muda neste trabalho.
- Nenhuma alteração ao back-end.
- Dados que vêm de máquina (datas, contagens, linguagens, estado de sincronização) continuam em `font-mono`; texto escrito à mão nunca em mono. O mockup respeita esta regra (`data-provenance="machine"` nos elementos mono) — manter.
- Verificação de cada tarefa visual: browser real (`preview_start name:"frontend-dev"`), nunca só "parece bem no código".
- Um commit por tarefa.

## Ficheiros que este plano NÃO toca

`lib/api/client.ts`, `lib/api/types.ts`, `app/api/proxy/system-status/route.ts`, `lib/utils/languageColors.ts`, todo o `backend/`.

---

## Estrutura de ficheiros

```
frontend/src/
├── app/
│   ├── globals.css                    REESCRITO — tokens do mockup
│   ├── layout.tsx                     REESCRITO — sem tema, com LocaleProvider
│   ├── page.tsx                       REESCRITO — nova landing
│   ├── projetos/page.tsx              adaptado ao novo estilo
│   └── projetos/[slug]/page.tsx       adaptado ao novo estilo
├── components/
│   ├── layout/
│   │   ├── Nav.tsx                    NOVO (substitui Header.tsx)
│   │   ├── Footer.tsx                 REESCRITO
│   │   ├── SectionShell.tsx           NOVO — envelope com marca de água + título
│   │   ├── Header.tsx                 APAGADO
│   │   ├── ThemeToggle.tsx            APAGADO
│   │   ├── StatusStrip.tsx            APAGADO (o mockup não tem tira de estado)
│   │   ├── Section.tsx                APAGADO (substituído por SectionShell)
│   │   └── SourceRail.tsx             REESCRITO — estilo "calha" do mockup
│   ├── landing/
│   │   ├── Hero.tsx                   NOVO
│   │   ├── AboutSection.tsx           NOVO
│   │   ├── NowCard.tsx                NOVO
│   │   ├── ProjectsSection.tsx        NOVO
│   │   ├── ExperienceSection.tsx      NOVO
│   │   ├── StackSection.tsx           NOVO
│   │   └── CtaSection.tsx             NOVO
│   ├── chat/ChatDock.tsx              NOVO
│   ├── portfolio/
│   │   ├── ProjectCard.tsx            REESCRITO — cartão do mockup
│   │   ├── ProjectGrid.tsx            REESCRITO
│   │   ├── LanguageBar.tsx            mantido, sem alterações
│   │   ├── StackGrid.tsx              APAGADO (substituído por StackSection)
│   │   └── Timeline.tsx               APAGADO (substituído por ExperienceSection)
│   └── stats/                         intocado, sem uso nesta landing
├── lib/
│   ├── i18n/dictionary.ts             NOVO — strings PT/EN
│   ├── i18n/LocaleProvider.tsx        NOVO — contexto de locale
│   ├── data/experience.ts             REESCRITO — forma do mockup
│   ├── data/stack.ts                  mantido, sem alterações
│   ├── data/projectEditorial.ts       NOVO — excerto de código + categoria
│   ├── data/socials.ts                NOVO
│   └── fonts.ts                       modificado — sem eixo wdth
```

---

### Tarefa 1: Tokens, fontes, layout base

**Ficheiros:**
- Modificar: `frontend/src/app/globals.css` (reescrita completa)
- Modificar: `frontend/src/lib/fonts.ts`
- Modificar: `frontend/src/app/layout.tsx` (reescrita completa)
- Apagar: `frontend/src/components/layout/ThemeToggle.tsx`
- Apagar: `frontend/src/components/layout/StatusStrip.tsx`
- Apagar: `frontend/src/components/layout/Header.tsx` (**divergência encontrada na execução:** o plano original apagava-o só na Tarefa 3, mas `Header.tsx` importa `ThemeToggle`, por isso apagar o `ThemeToggle` aqui parte a compilação de imediato. O `layout.tsx` desta tarefa já deixou de usar `Header`, por isso apagá-lo agora não custa nada.)

**Interfaces:**
- Produz: tokens `--color-*`, `--font-*` e as classes de tipografia usados por **todas** as tarefas seguintes. Nenhuma tarefa seguinte define cores próprias.

- [ ] **Passo 1: Reescrever `globals.css`**

```css
@import "tailwindcss";

@theme {
  /* superfícies — valores exatos do mockup */
  --color-paper: #f5f4f1;
  --color-surface: #ffffff;
  --color-footer: #efedea;
  --color-nightfall: #0f1218;
  --color-codeblock: #0d1015;

  /* tinta */
  --color-ink: #14161b;
  --color-ink-soft: rgba(20, 22, 27, 0.62);
  --color-ink-faint: rgba(20, 22, 27, 0.42);
  --color-ink-ghost: rgba(20, 22, 27, 0.28);

  /* tinta sobre fundo escuro */
  --color-paper-soft: rgba(245, 244, 241, 0.58);
  --color-paper-faint: rgba(245, 244, 241, 0.4);

  /* acento */
  --color-accent: #1a4fa3;
  --color-accent-deep: #12336b;

  /* linhas */
  --color-hairline: rgba(20, 22, 27, 0.12);
  --color-hairline-strong: rgba(20, 22, 27, 0.2);
  --color-hairline-dark: rgba(245, 244, 241, 0.14);

  /* sinal — mantido do Documento de Design para o chat e estados de dados */
  --color-live: #1a4fa3;
  --color-stale: #c68a12;
  --color-fault: #b4402f;

  --font-display: var(--font-archivo);
  --font-body: var(--font-inter);
  --font-mono: var(--font-jetbrains-mono);

  /* escala tipográfica do mockup */
  --text-hero: clamp(34px, 10.6vw, 172px);
  --text-hero--line-height: 0.86;
  --text-hero--letter-spacing: -0.045em;
  --text-hero--font-weight: 800;

  --text-watermark: clamp(96px, 15vw, 232px);
  --text-watermark--line-height: 0.8;
  --text-watermark--letter-spacing: -0.05em;
  --text-watermark--font-weight: 800;

  --text-section: 34px;
  --text-section--line-height: 1;
  --text-section--letter-spacing: -0.02em;
  --text-section--font-weight: 700;

  --text-cta: clamp(40px, 5.4vw, 76px);
  --text-cta--line-height: 1.02;
  --text-cta--letter-spacing: -0.035em;
  --text-cta--font-weight: 700;

  --text-card-title: 20px;
  --text-card-title--line-height: 1.2;
  --text-card-title--letter-spacing: -0.015em;
  --text-card-title--font-weight: 600;

  --text-job-title: 23px;
  --text-job-title--line-height: 1.2;
  --text-job-title--letter-spacing: -0.015em;
  --text-job-title--font-weight: 600;

  --text-lead: 16.5px;
  --text-lead--line-height: 1.62;

  --text-body: 14.5px;
  --text-body--line-height: 1.55;

  --text-nav: 13.5px;

  --text-mono-label: 9.5px;
  --text-mono-label--line-height: 1.4;
  --text-mono-label--letter-spacing: 0.08em;

  --text-mono-data: 10.5px;
  --text-mono-data--line-height: 1.4;

  --text-mono-code: 11px;
  --text-mono-code--line-height: 1.62;
  --text-mono-code--letter-spacing: -0.005em;

  --radius-chip: 5px;
  --radius-card: 14px;
  --radius-pill: 999px;
}

html {
  scroll-behavior: smooth;
}

body {
  background: var(--color-paper);
  color: var(--color-ink);
  font-family: var(--font-body), system-ui, sans-serif;
  -webkit-font-smoothing: antialiased;
}

/* pulsação do indicador "ao vivo" — mockup, secção AGORA */
@keyframes live-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.35; }
}

@media (prefers-reduced-motion: reduce) {
  html { scroll-behavior: auto; }
  *, *::before, *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
  }
}
```

Nota: o mockup escreve as cores esbatidas como `rgba(20,22,27,.62)` em vez de um tom sólido. Manter `rgba` nos tokens em vez de converter para hex — sobre o fundo bege `#f5f4f1` o resultado visual não é o mesmo, e o mockup é a referência.

- [ ] **Passo 2: Modificar `fonts.ts` — remover o eixo de largura**

`frontend/src/lib/fonts.ts`, substituir o objeto `archivo`:

```ts
export const archivo = Archivo({
  subsets: ["latin"],
  variable: "--font-archivo",
  display: "swap",
});
```

O mockup usa pesos (500–800), não o eixo `wdth` variável. Remover `axes: ["wdth"]` elimina a incerteza que a Semana 3 registou sobre esse eixo estar ou não disponível.

- [ ] **Passo 3: Reescrever `layout.tsx`**

`frontend/src/app/layout.tsx`:

```tsx
import type { Metadata } from "next";
import { archivo, inter, jetbrainsMono } from "@/lib/fonts";
import { LocaleProvider } from "@/lib/i18n/LocaleProvider";
import { Nav } from "@/components/layout/Nav";
import { Footer } from "@/components/layout/Footer";
import { ChatDock } from "@/components/chat/ChatDock";
import "./globals.css";

export const metadata: Metadata = {
  title: "David Cardoso",
  description: "Application Support & Development. Este site atualiza-se sozinho.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="pt" className={`${archivo.variable} ${inter.variable} ${jetbrainsMono.variable}`}>
      <body>
        <LocaleProvider>
          <div className="relative overflow-x-hidden">
            <Nav />
            <main id="conteudo">{children}</main>
            <Footer />
            <ChatDock />
          </div>
        </LocaleProvider>
      </body>
    </html>
  );
}
```

`Nav`, `Footer`, `ChatDock` e `LocaleProvider` são criados nas Tarefas 2, 3 e 10 — este ficheiro já os importa, por isso a aplicação **não compila** até à Tarefa 3 (e o `ChatDock` até à Tarefa 10). É esperado: a verificação real no browser desta tarefa acontece no fim da Tarefa 3, e a landing completa no fim da Tarefa 10. Para não ficar com o projeto partido entre tarefas, o Passo 4 cria versões mínimas temporárias.

Repara que já não há `suppressHydrationWarning` nem script de tema: sem `data-theme` a mexer no `<html>` antes da hidratação, deixou de ser preciso.

- [ ] **Passo 4: Criar esboços mínimos para manter o projeto a compilar**

Estes três ficheiros são substituídos pelas versões reais nas Tarefas 2, 3 e 10. Existem só para o `tsc` passar agora.

`frontend/src/lib/i18n/LocaleProvider.tsx`:

```tsx
"use client";

import type { ReactNode } from "react";

export function LocaleProvider({ children }: { children: ReactNode }) {
  return <>{children}</>;
}
```

`frontend/src/components/layout/Nav.tsx`:

```tsx
export function Nav() {
  return <nav />;
}
```

`frontend/src/components/chat/ChatDock.tsx`:

```tsx
export function ChatDock() {
  return null;
}
```

- [ ] **Passo 5: Apagar os ficheiros do sistema de tema e da tira de estado**

```bash
cd frontend
rm src/components/layout/ThemeToggle.tsx
rm src/components/layout/StatusStrip.tsx
rm src/components/layout/Header.tsx
```

`StatusStrip` sai porque o mockup não tem tira de estado por baixo do cabeçalho — a proveniência dos dados passa a viver nas calhas (`SourceRail`) de cada secção. A rota `app/api/proxy/system-status/route.ts` **fica** (não custa nada e volta a ser útil quando houver uma página de estado).

- [ ] **Passo 6: Compilar**

```bash
cd frontend
npx tsc --noEmit
```

Esperado: sem erros. `Footer.tsx` ainda é o antigo e continua a compilar; é reescrito na Tarefa 3.

- [ ] **Passo 7: Commit**

```bash
git add frontend/src/app/globals.css frontend/src/lib/fonts.ts frontend/src/app/layout.tsx frontend/src/lib/i18n frontend/src/components/layout frontend/src/components/chat
git commit -m "feat: tokens e layout base do novo desenho, sem sistema de tema"
```

---

### Tarefa 2: Dicionário PT/EN e `LocaleProvider`

**Ficheiros:**
- Criar: `frontend/src/lib/i18n/dictionary.ts`
- Modificar: `frontend/src/lib/i18n/LocaleProvider.tsx` (substitui o esboço da Tarefa 1)
- Criar: `frontend/src/lib/data/socials.ts`

**Interfaces:**
- Produz: `useLocale()` → `{ locale, setLocale, t }`, onde `t` é a árvore de strings do locale ativo. **Todas** as tarefas seguintes leem texto daqui, nunca com literais no meio do JSX.
- Produz: `SOCIALS` — lista usada pelo Hero (Tarefa 4) e pelo Footer (Tarefa 3).

- [ ] **Passo 1: Criar o dicionário**

`frontend/src/lib/i18n/dictionary.ts` (strings copiadas do mockup, `strings.pt` e `strings.en`):

```ts
export type Locale = "pt" | "en";

export const DICTIONARY = {
  pt: {
    skip: "Saltar para o conteúdo",
    nav: {
      about: "Sobre",
      projects: "Projetos",
      experience: "Experiência",
      colophon: "Este site",
      contact: "Contacto",
    },
    hero: {
      role: "Application Support & Development",
      line: "Mantenho aplicações de pé e construo as ferramentas pequenas que faltam por perto.",
      cta: "Ver projetos",
    },
    about: {
      label: "SOBRE",
      more: "Ver mais sobre mim",
      p1: "Trabalho em suporte e desenvolvimento de aplicações — o sítio onde o software encontra as pessoas que dependem dele. Diagnosticar o que falhou, corrigir, e evitar que volte a acontecer.",
      p2: "Construo ferramentas pequenas e específicas: APIs, monitorização, automações que poupam horas repetidas. Prefiro sistemas que se explicam a sistemas que impressionam.",
      p3: "Este site não é uma página estática. Lê-se a si próprio: projetos, horas e atividade vêm de APIs, não de texto que escrevi há seis meses.",
    },
    now: {
      title: "AGORA",
      rail: "fonte · spotify · wakatime · strava",
      updated: "⟳ há 4 min",
      note: "dados de exemplo · ligam-se às APIs reais numa fase posterior",
      rows: [
        { label: "a ouvir", source: "spotify", value: "Bicep — Glue", meta: "álbum Bicep · 3:42 / 6:28" },
        { label: "esta semana", source: "wakatime", value: "14h 22m", meta: "TypeScript 62% · Go 21% · SQL 11%" },
        { label: "última atividade", source: "strava", value: "Corrida 8,4 km", meta: "há 2 dias · 41:07 · 4:53 /km" },
      ],
    },
    projects: {
      label: "PROJETOS",
      all: "Ver todos",
      rail: "fonte · github api",
      empty: "Sem projetos visíveis ainda.",
      filters: { all: "Todos", done: "Feitos", wip: "A explorar" },
      badges: { done: "Feito", wip: "A explorar" },
    },
    stack: {
      label: "STACK",
      rail: "conteúdo editorial",
      categories: {
        LANGUAGE: "Linguagens",
        FRAMEWORK: "Frameworks",
        DATABASE: "Bases de dados",
        TOOL: "Ferramentas",
        CLOUD: "Cloud",
      },
    },
    exp: {
      label: "EXPERIÊNCIA",
      rail: "fonte · calculado a partir das datas",
      nowTag: "Agora",
      note: "conteúdo editorial · liga-se à base de dados quando o painel de administração existir",
    },
    cta: {
      label: "CONTACTO",
      title: "Tens um sistema que precisa de quem o mantenha?",
      button: "Falar comigo",
      handle: "linkedin.com/in/davidcardoso",
    },
    chat: {
      fab: "Perguntar sobre mim",
      placeholder: "Escreve a tua pergunta…",
      send: "Enviar",
      close: "Fechar",
      disclaimer: "Respostas geradas por IA. Podem estar erradas — confirma o que for importante.",
      states: { idle: "assistente ia · pronto", thinking: "a pensar…", error: "erro · fallback ativo" },
      seed: "Olá. Pergunta-me sobre a stack do David, os projetos ou o percurso — respondo com base no conteúdo deste site.",
      fallback: "O modelo ainda não está ligado. Enquanto isso: os projetos estão em /projetos. Para falar com o David, LinkedIn.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["Sobre", "#sobre"], ["Projetos", "#projetos"], ["Experiência", "#experiencia"]] },
        { title: "Páginas", links: [["Todos os projetos", "/projetos"]] },
        { title: "Fontes de dados", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
  en: {
    skip: "Skip to content",
    nav: {
      about: "About",
      projects: "Projects",
      experience: "Experience",
      colophon: "This site",
      contact: "Contact",
    },
    hero: {
      role: "Application Support & Development",
      line: "I keep applications running and build the small tools missing around them.",
      cta: "See projects",
    },
    about: {
      label: "ABOUT",
      more: "More about me",
      p1: "I work in application support and development — where software meets the people who depend on it. Diagnose what broke, fix it, then stop it happening again.",
      p2: "I build small, specific tools: APIs, monitoring, automations that save repeated hours. I prefer systems that explain themselves to systems that impress.",
      p3: "This site is not a static page. It reads itself: projects, hours and activity come from APIs, not from copy I wrote six months ago.",
    },
    now: {
      title: "NOW",
      rail: "source · spotify · wakatime · strava",
      updated: "⟳ 4 min ago",
      note: "example data · wired to the real APIs at a later stage",
      rows: [
        { label: "now playing", source: "spotify", value: "Bicep — Glue", meta: "album Bicep · 3:42 / 6:28" },
        { label: "this week", source: "wakatime", value: "14h 22m", meta: "TypeScript 62% · Go 21% · SQL 11%" },
        { label: "last activity", source: "strava", value: "Run 8.4 km", meta: "2 days ago · 41:07 · 4:53 /km" },
      ],
    },
    projects: {
      label: "PROJECTS",
      all: "View all",
      rail: "source · github api",
      empty: "No visible projects yet.",
      filters: { all: "All", done: "Shipped", wip: "Exploring" },
      badges: { done: "Shipped", wip: "Exploring" },
    },
    stack: {
      label: "STACK",
      rail: "editorial content",
      categories: {
        LANGUAGE: "Languages",
        FRAMEWORK: "Frameworks",
        DATABASE: "Databases",
        TOOL: "Tools",
        CLOUD: "Cloud",
      },
    },
    exp: {
      label: "EXPERIENCE",
      rail: "source · computed from dates",
      nowTag: "Now",
      note: "editorial content · wired to the database once the admin panel exists",
    },
    cta: {
      label: "CONTACT",
      title: "Got a system that needs someone to keep it alive?",
      button: "Talk to me",
      handle: "linkedin.com/in/davidcardoso",
    },
    chat: {
      fab: "Ask about me",
      placeholder: "Type your question…",
      send: "Send",
      close: "Close",
      disclaimer: "AI-generated answers. They can be wrong — verify anything that matters.",
      states: { idle: "ai assistant · ready", thinking: "thinking…", error: "error · fallback active" },
      seed: "Hi. Ask me about David's stack, his projects or his track record — I answer from this site's content.",
      fallback: "The model is not wired up yet. Meanwhile: projects live at /projetos. To reach David, LinkedIn.",
    },
    footer: {
      sitemap: [
        { title: "Landing", links: [["About", "#sobre"], ["Projects", "#projetos"], ["Experience", "#experiencia"]] },
        { title: "Pages", links: [["All projects", "/projetos"]] },
        { title: "Data sources", links: [["GitHub", "https://github.com/DavidCardoso04"]] },
      ] as ReadonlyArray<{ title: string; links: ReadonlyArray<readonly [string, string]> }>,
    },
  },
} as const;

export type Dictionary = (typeof DICTIONARY)["pt"];
```

Três desvios deliberados face ao texto do mockup, todos por honestidade de conteúdo (P1/P2 do Documento de Design — o site não deve afirmar coisas falsas sobre si próprio):

- O mockup tem no nav um contador `12` em Projetos e `4a7m` em Experiência. Saem: o número real de projetos vem da API e é passado por prop (Tarefa 3), e o total de experiência é derivado das datas reais (Tarefa 7).
- O mockup lista Spotify/WakaTime/Strava no mapa do site e nos ícones sociais. Fica só o GitHub, que é a única fonte realmente ligada. As outras voltam quando as integrações existirem.
- As notas "dados de exemplo" do mockup dizem "a grelha é preenchida pela base de dados". Onde a grelha **já** é preenchida pela base de dados (Projetos), a nota sai — seria mentira ao contrário.

- [ ] **Passo 2: Criar `LocaleProvider` a sério**

`frontend/src/lib/i18n/LocaleProvider.tsx` (substitui o esboço da Tarefa 1):

```tsx
"use client";

import { createContext, useContext, useState, type ReactNode } from "react";
import { DICTIONARY, type Dictionary, type Locale } from "./dictionary";

type LocaleContextValue = {
  locale: Locale;
  setLocale: (locale: Locale) => void;
  t: Dictionary;
};

const LocaleContext = createContext<LocaleContextValue | null>(null);

export function LocaleProvider({ children }: { children: ReactNode }) {
  const [locale, setLocale] = useState<Locale>("pt");
  return (
    <LocaleContext.Provider value={{ locale, setLocale, t: DICTIONARY[locale] as Dictionary }}>
      {children}
    </LocaleContext.Provider>
  );
}

export function useLocale(): LocaleContextValue {
  const context = useContext(LocaleContext);
  if (!context) {
    throw new Error("useLocale tem de ser usado dentro de LocaleProvider");
  }
  return context;
}
```

O `as Dictionary` é preciso porque `DICTIONARY` é `as const`: sem ele, `DICTIONARY[locale]` tem o tipo da união dos dois locales, e o TypeScript recusa por os literais serem diferentes. `Dictionary` (a forma do PT) é a forma canónica — o EN tem de a cumprir, e cumpre.

Sem persistência em `localStorage`: a escolha de idioma vive só enquanto a página estiver aberta. Persistir a escolha faz sentido junto com rotas por locale, o que é trabalho da Semana 8.

- [ ] **Passo 3: Criar `socials.ts`**

`frontend/src/lib/data/socials.ts`:

```ts
export type Social = { tag: string; name: string; url: string };

// Conteúdo editorial estático. Só entram perfis que existem mesmo.
export const SOCIALS: Social[] = [
  { tag: "gh", name: "GitHub", url: "https://github.com/DavidCardoso04" },
  { tag: "in", name: "LinkedIn", url: "https://www.linkedin.com/in/davidcardoso" },
];

export const LINKEDIN_URL = "https://www.linkedin.com/in/davidcardoso";
```

- [ ] **Passo 4: Compilar**

```bash
cd frontend
npx tsc --noEmit
```

Esperado: sem erros. Sem verificação visual — não há UI ainda a consumir isto.

- [ ] **Passo 5: Commit**

```bash
git add frontend/src/lib/i18n frontend/src/lib/data/socials.ts
git commit -m "feat: dicionário PT/EN e contexto de locale"
```

---

### Tarefa 3: `Nav` e `Footer`

**Ficheiros:**
- Modificar: `frontend/src/components/layout/Nav.tsx` (substitui o esboço da Tarefa 1)
- Modificar: `frontend/src/components/layout/Footer.tsx` (reescrita completa)
- (`Header.tsx` já foi apagado na Tarefa 1 — ver a nota de divergência lá.)

**Interfaces:**
- Consome: `useLocale()` (Tarefa 2), `SOCIALS`/`LINKEDIN_URL` (Tarefa 2).
- Produz: chrome fixo em todas as páginas, já montado no `layout.tsx` da Tarefa 1.

- [ ] **Passo 1: Criar `Nav`**

`frontend/src/components/layout/Nav.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { LINKEDIN_URL } from "@/lib/data/socials";

export function Nav() {
  const { locale, setLocale, t } = useLocale();

  return (
    <>
      <a
        href="#conteudo"
        className="absolute left-[-9999px] top-2 z-[99] rounded-md bg-ink px-4 py-2.5 font-body text-[12px] font-medium text-paper focus:left-4"
      >
        {t.skip}
      </a>

      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-x-0 top-0 z-[1] h-[180px] bg-gradient-to-b from-ink/[0.09] to-transparent"
      />

      <nav className="relative z-[3] mx-auto flex max-w-[1560px] flex-wrap items-center gap-x-7 gap-y-3.5 px-[clamp(20px,3.4vw,56px)] pt-[22px]">
        <div className="flex items-center gap-0.5 font-mono text-[11px] font-medium leading-none">
          <button
            type="button"
            onClick={() => setLocale("pt")}
            className={`cursor-pointer px-1.5 py-1 tracking-[0.06em] ${locale === "pt" ? "text-ink" : "text-ink-faint"}`}
          >
            PT
          </button>
          <span className="text-ink-ghost">|</span>
          <button
            type="button"
            onClick={() => setLocale("en")}
            className={`cursor-pointer px-1.5 py-1 tracking-[0.06em] ${locale === "en" ? "text-ink" : "text-ink-faint"}`}
          >
            EN
          </button>
        </div>

        <div className="flex-1" />

        <div className="flex flex-wrap items-center gap-x-[clamp(16px,2vw,30px)] gap-y-3">
          <a href="/#sobre" className="font-body text-nav font-medium text-ink hover:text-accent">
            {t.nav.about}
          </a>
          <a href="/#projetos" className="font-body text-nav font-medium text-ink hover:text-accent">
            {t.nav.projects}
          </a>
          <a href="/#experiencia" className="font-body text-nav font-medium text-ink hover:text-accent">
            {t.nav.experience}
          </a>
          <span aria-hidden="true" className="h-4 w-px bg-hairline-strong" />
          <a
            href={LINKEDIN_URL}
            className="flex items-center gap-2 rounded-pill bg-ink px-[18px] py-[11px] font-body text-[13px] font-medium text-paper hover:bg-accent"
          >
            {t.nav.contact}
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        </div>
      </nav>
    </>
  );
}
```

Os links do nav usam `/#sobre` e não `#sobre` para funcionarem também a partir de `/projetos` (com `#sobre` puro, o browser procuraria a âncora na página atual e não faria nada).

O mockup tinha ainda um link "Este site" (`/este-site`) — sai, porque essa página não existe nem está agendada em nenhuma semana. Um link de nav para uma página que dá 404 é pior do que não ter o link.

- [ ] **Passo 2: Reescrever `Footer`**

`frontend/src/components/layout/Footer.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SOCIALS } from "@/lib/data/socials";

export function Footer() {
  const { t } = useLocale();

  return (
    <footer className="border-t border-hairline bg-footer px-0 pb-[30px] pt-[clamp(40px,5vw,56px)]">
      <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
        <div className="flex flex-wrap gap-2.5 border-b border-hairline pb-11">
          {SOCIALS.map((social) => (
            <a
              key={social.tag}
              href={social.url}
              className="flex items-center gap-2.5 rounded-pill border border-hairline bg-surface py-2 pl-2.5 pr-[15px] font-body text-[13px] font-medium text-ink hover:border-accent hover:text-accent"
            >
              <span
                aria-hidden="true"
                className="flex h-5 w-5 items-center justify-center rounded-chip border border-hairline-strong font-mono text-[8.5px] font-medium text-ink-soft"
              >
                {social.tag}
              </span>
              {social.name}
            </a>
          ))}
        </div>

        <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,150px),1fr))] gap-8 pb-2 pt-10">
          {t.footer.sitemap.map((column) => (
            <div key={column.title}>
              <h2 className="mb-4 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
                {column.title}
              </h2>
              <div className="flex flex-col gap-[11px]">
                {column.links.map(([name, href]) => (
                  <a key={name} href={href} className="font-body text-[15px] font-medium text-ink hover:text-accent">
                    {name}
                  </a>
                ))}
              </div>
            </div>
          ))}
        </div>
      </div>
    </footer>
  );
}
```

`<h2>` e não `<h3>` nas colunas do mapa do site: o `heading-order` do Lighthouse falhou exatamente por um salto destes na Semana 3 — as colunas do rodapé não estão dentro de nenhuma secção com `<h2>`, por isso `<h2>` é o nível certo aqui.

- [ ] **Passo 3: Compilar e verificar no browser**

```bash
cd frontend
npx tsc --noEmit
```

A `page.tsx` ainda é a antiga (importa `Section`, `StackGrid`, `Timeline`, que ainda existem) — continua a compilar. Arrancar o preview (`preview_start name:"frontend-dev"`) e confirmar em `http://localhost:3000`: fundo bege claro, nav no topo com PT|EN à esquerda e o botão preto "Contacto" à direita, rodapé bege-escuro com os dois chips sociais e as colunas do mapa do site. Clicar em `EN` e confirmar que os textos do nav e do rodapé mudam de idioma.

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/layout
git commit -m "feat: Nav e Footer do novo desenho, com troca PT/EN"
```

---

### Tarefa 4: Hero

**Ficheiros:**
- Criar: `frontend/src/components/landing/Hero.tsx`
- Modificar: `frontend/src/app/page.tsx`

**Interfaces:**
- Consome: `useLocale()` (Tarefa 2), `SOCIALS` (Tarefa 2).
- Produz: topo da landing. A `page.tsx` fica temporariamente só com o hero — as restantes secções entram nas Tarefas 5 a 9.

- [ ] **Passo 1: Criar `Hero`**

`frontend/src/components/landing/Hero.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SOCIALS } from "@/lib/data/socials";

export function Hero() {
  const { t } = useLocale();

  return (
    <header className="relative mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
      <h1 className="mt-[clamp(64px,10.4vw,132px)] whitespace-nowrap text-center font-display text-hero text-ink">
        <span className="text-transparent [-webkit-text-stroke:1.5px_#14161b]">DAVID</span> CARDOSO
      </h1>

      <div className="mt-[clamp(80px,19vw,256px)] flex flex-wrap items-end justify-between gap-x-12 gap-y-9 pb-10">
        <div className="max-w-[420px] flex-[1_1_320px]">
          <h2 className="mb-2.5 font-display text-[21px] font-semibold leading-[1.2] tracking-[-0.01em]">
            {t.hero.role}
          </h2>
          <p className="mb-[22px] font-body text-body text-ink-soft text-pretty">{t.hero.line}</p>
          <a
            href="#projetos"
            className="inline-flex items-center gap-2 rounded-pill bg-accent px-5 py-[13px] font-body text-nav font-medium text-white hover:bg-accent-deep"
          >
            {t.hero.cta}
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        </div>

        <div className="flex flex-col items-end gap-[9px]">
          {SOCIALS.map((social) => (
            <a
              key={social.tag}
              href={social.url}
              className="flex min-w-[148px] items-center gap-2.5 rounded-pill border border-hairline bg-surface py-2 pl-2.5 pr-[15px] font-body text-[13px] font-medium text-ink hover:border-accent hover:text-accent"
            >
              <span
                aria-hidden="true"
                className="flex h-5 w-5 items-center justify-center rounded-chip border border-hairline-strong font-mono text-[8.5px] font-medium text-ink-soft"
              >
                {social.tag}
              </span>
              {social.name}
            </a>
          ))}
        </div>
      </div>
    </header>
  );
}
```

O `-webkit-text-stroke` em "DAVID" é o efeito do mockup: primeira palavra em contorno, segunda preenchida. Fica em sintaxe arbitrária do Tailwind porque não há utilitário nativo para isto.

- [ ] **Passo 2: Reduzir `page.tsx` ao hero**

`frontend/src/app/page.tsx` (substituição completa):

```tsx
import { Hero } from "@/components/landing/Hero";

export default function HomePage() {
  return <Hero />;
}
```

A `page.tsx` deixa de ser `async` e de buscar dados por agora — volta a buscá-los na Tarefa 6, quando a secção de projetos entrar.

- [ ] **Passo 3: Verificar no browser**

Com o preview a correr, abrir `http://localhost:3000`. Confirmar: "DAVID" em contorno e "CARDOSO" preenchido, numa só linha, ocupando quase toda a largura; por baixo, à esquerda o cargo + frase + botão azul "Ver projetos", à direita os chips GitHub/LinkedIn alinhados à direita.

Reduzir a janela para largura de telemóvel (`resize_window preset:"mobile"`) e confirmar que o título encolhe com o `clamp()` sem cortar nem provocar barra de deslocamento horizontal.

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/landing/Hero.tsx frontend/src/app/page.tsx
git commit -m "feat: hero do novo desenho"
```

---

### Tarefa 5: Secção Sobre + cartão AGORA

**Ficheiros:**
- Criar: `frontend/src/components/layout/SectionShell.tsx`
- Modificar: `frontend/src/components/layout/SourceRail.tsx` (reescrita completa)
- Criar: `frontend/src/components/landing/NowCard.tsx`
- Criar: `frontend/src/components/landing/AboutSection.tsx`
- Modificar: `frontend/src/app/page.tsx`
- Apagar: `frontend/src/components/layout/Section.tsx`

**Interfaces:**
- Produz: `SectionShell` — o envelope (marca de água + título com `/` + calha) usado pelas Tarefas 6, 8 e 9.
- Produz: `SourceRail` com a nova assinatura `{ label: string; tone?: "light" | "dark" }` — **diferente** da assinatura da Semana 3 (`{ kind: "editorial" } | { kind: "synced"; ... }`). Todos os usos antigos são substituídos por esta tarefa e pela Tarefa 11.

- [ ] **Passo 1: Reescrever `SourceRail`**

`frontend/src/components/layout/SourceRail.tsx`:

```tsx
export function SourceRail({ label, tone = "light" }: { label: string; tone?: "light" | "dark" }) {
  const color = tone === "dark" ? "text-paper-faint" : "text-ink-faint";
  const line = tone === "dark" ? "bg-paper-faint/60" : "bg-hairline-strong";

  return (
    <div className={`flex items-center gap-2 font-mono text-mono-label uppercase ${color}`}>
      <span aria-hidden="true" className={`h-px w-5 ${line}`} />
      {label}
    </div>
  );
}
```

- [ ] **Passo 2: Criar `SectionShell`**

`frontend/src/components/layout/SectionShell.tsx`:

```tsx
import type { ReactNode } from "react";

type SectionShellProps = {
  id: string;
  label: string;
  tone?: "light" | "dark";
  action?: ReactNode;
  rail?: ReactNode;
  children: ReactNode;
};

export function SectionShell({ id, label, tone = "light", action, rail, children }: SectionShellProps) {
  const isDark = tone === "dark";

  return (
    <section
      id={id}
      className={`relative scroll-mt-6 overflow-hidden pb-[clamp(64px,8.4vw,104px)] pt-[clamp(60px,8vw,96px)] ${
        isDark ? "bg-nightfall text-paper" : "border-t border-hairline"
      }`}
    >
      <div
        aria-hidden="true"
        className={`pointer-events-none absolute left-[clamp(20px,3.4vw,56px)] right-0 top-10 z-0 whitespace-nowrap font-display text-watermark ${
          isDark ? "text-paper/[0.06]" : "text-accent/[0.06]"
        }`}
      >
        {label}
      </div>

      <div className="relative z-[1] mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)]">
        <div className="mb-4 flex items-baseline justify-between gap-6">
          <h2 className="font-display text-section">
            <span className={isDark ? "text-paper-soft" : "text-ink-ghost"}>/</span>
            {label}
          </h2>
          {action}
        </div>
        {rail && <div className="mb-6">{rail}</div>}
        {children}
      </div>
    </section>
  );
}
```

- [ ] **Passo 3: Criar `NowCard`**

`frontend/src/components/landing/NowCard.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";

export function NowCard() {
  const { t } = useLocale();

  return (
    <div className="max-w-[440px] flex-[1_1_340px] rounded-card border border-hairline bg-surface px-6 pb-5 pt-[22px]">
      <div className="mb-1.5 flex items-center justify-between">
        <span className="font-display text-[15px] font-bold tracking-[0.14em]">{t.now.title}</span>
        <span className="flex items-center gap-1.5 font-mono text-[10.5px] text-ink-faint">
          <span
            aria-hidden="true"
            className="h-1.5 w-1.5 rounded-full bg-accent"
            style={{ animation: "live-pulse 2.4s ease-in-out infinite" }}
          />
          {t.now.updated}
        </span>
      </div>

      <div className="border-b border-hairline pb-3.5">
        <SourceRail label={t.now.rail} />
      </div>

      <div className="flex flex-col">
        {t.now.rows.map((row) => (
          <div key={row.source} className="flex flex-col gap-[5px] border-b border-hairline py-[15px]">
            <div className="flex items-center gap-[7px]">
              <span aria-hidden="true" className="h-[5px] w-[5px] rounded-full bg-accent" />
              <span className="font-mono text-[10px] uppercase tracking-[0.09em] text-ink-faint">{row.label}</span>
              <span className="flex-1" />
              <span className="font-mono text-[10px] text-ink-ghost">{row.source}</span>
            </div>
            <span className="font-mono text-[14px] font-medium tracking-[-0.01em] text-ink">{row.value}</span>
            <span className="font-mono text-[11px] text-ink-soft">{row.meta}</span>
          </div>
        ))}
      </div>

      <p className="mt-3.5 font-mono text-mono-data text-ink-ghost">{t.now.note}</p>
    </div>
  );
}
```

A nota `t.now.note` ("dados de exemplo · ligam-se às APIs reais numa fase posterior") não existe no mockup e é obrigatória aqui: sem ela o cartão afirma estar a mostrar o que o David está a ouvir agora, o que não é verdade até o Spotify estar ligado. É exatamente o tipo de desonestidade que o P2 do Documento de Design proíbe.

- [ ] **Passo 4: Criar `AboutSection`**

`frontend/src/components/landing/AboutSection.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { NowCard } from "./NowCard";

export function AboutSection() {
  const { t } = useLocale();

  return (
    <SectionShell id="sobre" label={t.about.label}>
      <div className="flex flex-wrap items-start gap-[clamp(40px,5vw,80px)]">
        <div className="min-w-0 flex-[1_1_440px]">
          <div className="flex max-w-[560px] flex-col gap-[18px]">
            <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.about.p1}</p>
            <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.about.p2}</p>
            <p className="font-body text-lead text-ink/[0.82] text-pretty">{t.about.p3}</p>
          </div>
        </div>
        <NowCard />
      </div>
    </SectionShell>
  );
}
```

O botão "Ver mais sobre mim" do mockup aponta para `/sobre`, página que não existe (Semana 4+). Sai daqui pela mesma razão do link "Este site" na Tarefa 3. A string `t.about.more` fica no dicionário à espera dessa página.

- [ ] **Passo 5: Montar na `page.tsx` e apagar o `Section` antigo**

`frontend/src/app/page.tsx`:

```tsx
import { Hero } from "@/components/landing/Hero";
import { AboutSection } from "@/components/landing/AboutSection";

export default function HomePage() {
  return (
    <>
      <Hero />
      <AboutSection />
    </>
  );
}
```

```bash
cd frontend
rm src/components/layout/Section.tsx
```

- [ ] **Passo 6: Verificar no browser**

Confirmar em `http://localhost:3000`: por baixo do hero, a palavra "SOBRE" em marca de água azul muito esbatida atrás do conteúdo; título `/SOBRE`; à esquerda três parágrafos; à direita o cartão branco "AGORA" com três linhas (a ouvir / esta semana / última atividade), o ponto azul a pulsar no canto superior direito, e a nota de dados de exemplo no fim.

Confirmar também que a marca de água **não** provoca barra de deslocamento horizontal (o `overflow-hidden` da `SectionShell` trata disso — se aparecer barra, é bug).

- [ ] **Passo 7: Commit**

```bash
git add frontend/src/components/layout frontend/src/components/landing frontend/src/app/page.tsx
git commit -m "feat: secção Sobre com cartão AGORA"
```

---

### Tarefa 6: Secção Projetos

**Ficheiros:**
- Criar: `frontend/src/lib/data/projectEditorial.ts`
- Modificar: `frontend/src/components/portfolio/ProjectCard.tsx` (reescrita completa)
- Modificar: `frontend/src/components/portfolio/ProjectGrid.tsx` (reescrita completa)
- Criar: `frontend/src/components/landing/ProjectsSection.tsx`
- Modificar: `frontend/src/app/page.tsx`
- Criar: `frontend/src/components/portfolio/ProjectsIndex.tsx` (**divergência encontrada na execução:** estava agendado para a Tarefa 11, mas mudar a assinatura de `ProjectGrid` parte a compilação de `app/projetos/page.tsx` de imediato — tem de vir junto com a mudança de assinatura, não três tarefas depois)
- Modificar: `frontend/src/app/projetos/page.tsx` (mesma razão)

**Interfaces:**
- Consome: `getProjects()` (Semana 3, intocado), `ProjectSummary` (Semana 3, intocado), `useLocale()` (Tarefa 2), `SectionShell`/`SourceRail` (Tarefa 5).
- Produz: `ProjectGrid` com a assinatura `{ projects: ProjectSummary[]; emptyLabel: string; badges: { done: string; wip: string } }`, usado pela landing e por `/projetos`.

- [ ] **Passo 1: Criar os dados editoriais por projeto**

`frontend/src/lib/data/projectEditorial.ts`:

```ts
export type ProjectCategory = "done" | "wip";

export type ProjectEditorial = {
  category: ProjectCategory;
  file: string;
  code: string;
};

// Conteúdo editorial estático, indexado pelo slug que vem da API do GitHub.
// Projetos sem entrada aqui aparecem sem painel de código — nunca inventar
// excertos: o painel mostra código real do repositório ou não mostra nada.
export const PROJECT_EDITORIAL: Record<string, ProjectEditorial> = {
  cardosos: {
    category: "wip",
    file: "web/SystemStatusController.java",
    code: `private SourceStatusDto statusFor(String source) {
    return syncLogRepository
            .findFirstBySourceAndStatusOrderByStartedAtDesc(source, "SUCCESS")
            .map(log -> {
                Duration age = Duration.between(log.getFinishedAt(), Instant.now());
                boolean stale = age.compareTo(EXPECTED_INTERVAL.multipliedBy(2)) > 0;
                return new SourceStatusDto(source, stale ? "stale" : "live", ...);
            })
            .orElseGet(() -> new SourceStatusDto(source, "fault", null, ...));
}`,
  },
};

export function editorialFor(slug: string): ProjectEditorial | null {
  return PROJECT_EDITORIAL[slug] ?? null;
}
```

Só há uma entrada porque só há um projeto cujo código real está à mão neste momento. Acrescentar entradas é editar este ficheiro — não é preciso mexer em componentes.

- [ ] **Passo 2: Reescrever `ProjectCard`**

`frontend/src/components/portfolio/ProjectCard.tsx`:

```tsx
"use client";

import Link from "next/link";
import type { ProjectSummary } from "@/lib/api/types";
import { editorialFor } from "@/lib/data/projectEditorial";
import { LanguageBar } from "./LanguageBar";

type ProjectCardProps = {
  project: ProjectSummary;
  badges: { done: string; wip: string };
};

export function ProjectCard({ project, badges }: ProjectCardProps) {
  const editorial = editorialFor(project.slug);

  return (
    <Link
      href={`/projetos/${project.slug}`}
      className="group block overflow-hidden rounded-card border border-hairline bg-surface text-ink hover:border-ink/[0.34] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent"
    >
      {editorial && (
        <div className="relative aspect-[16/10] overflow-hidden bg-codeblock px-[22px] py-5">
          <div className="flex items-center gap-2">
            <span aria-hidden="true" className="h-px w-3.5 bg-accent/90" />
            <span className="font-mono text-[9.5px] tracking-[0.07em] text-white/[0.42]">{editorial.file}</span>
          </div>
          <pre className="mt-3 whitespace-pre font-mono text-mono-code text-white/[0.72]">{editorial.code}</pre>
          <div
            aria-hidden="true"
            className="absolute inset-x-0 bottom-0 h-16 bg-gradient-to-b from-transparent to-codeblock"
          />
          <span className="absolute right-3.5 top-3.5 rounded-chip bg-paper/[0.94] px-2 py-[5px] font-mono text-[9px] font-medium uppercase tracking-[0.1em] text-ink">
            {badges[editorial.category]}
          </span>
          <span
            aria-hidden="true"
            className="absolute bottom-4 right-4 flex h-[42px] w-[42px] translate-y-1.5 items-center justify-center rounded-full bg-paper text-base text-ink opacity-0 transition-all duration-200 group-hover:translate-y-0 group-hover:opacity-100"
          >
            ↗
          </span>
        </div>
      )}

      <div className="px-[22px] pb-[18px] pt-5">
        <h3 className="mb-[7px] font-display text-card-title">{project.name}</h3>
        {project.description && (
          <p className="mb-[15px] font-body text-[14px] leading-[1.5] text-ink-soft text-pretty">
            {project.description}
          </p>
        )}

        <div className="mb-4 flex flex-wrap gap-1.5">
          {project.languages.slice(0, 3).map((language) => (
            <span
              key={language.name}
              className="rounded-chip border border-hairline px-2 py-1 font-mono text-[10px] uppercase tracking-[0.05em] text-ink-soft"
            >
              {language.name}
            </span>
          ))}
        </div>

        <LanguageBar languages={project.languages} />

        <div className="mt-4 flex items-center gap-[7px] border-t border-hairline pt-3.5">
          <span aria-hidden="true" className="h-[5px] w-[5px] rounded-full bg-accent" />
          <span className="font-mono text-mono-data text-ink-soft">
            ★ {project.stars} · ⑂ {project.forks}
          </span>
          <span className="flex-1" />
          {project.pushedAt && (
            <span className="font-mono text-[10px] text-ink-ghost">
              {new Date(project.pushedAt).toLocaleDateString("pt-PT")}
            </span>
          )}
        </div>
      </div>
    </Link>
  );
}
```

Diferença face ao mockup: os chips de tecnologia usam as linguagens reais que vêm da API (`project.languages`), não uma lista escrita à mão. O mockup tinha `p.stack` inventado por projeto; havendo dados reais, usam-se os reais.

`focus-visible:outline` explícito porque o problema do anel de foco invisível já apareceu neste projeto (botão do tema, Semana 3) — aqui fica com `outline` nativo, que não depende das utilidades `ring` do Tailwind v4.

- [ ] **Passo 3: Reescrever `ProjectGrid`**

`frontend/src/components/portfolio/ProjectGrid.tsx`:

```tsx
import type { ProjectSummary } from "@/lib/api/types";
import { ProjectCard } from "./ProjectCard";

type ProjectGridProps = {
  projects: ProjectSummary[];
  emptyLabel: string;
  badges: { done: string; wip: string };
};

export function ProjectGrid({ projects, emptyLabel, badges }: ProjectGridProps) {
  if (projects.length === 0) {
    return <p className="font-body text-ink-soft">{emptyLabel}</p>;
  }

  return (
    <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,340px),1fr))] gap-[26px]">
      {projects.map((project) => (
        <ProjectCard key={project.slug} project={project} badges={badges} />
      ))}
    </div>
  );
}
```

- [ ] **Passo 4: Criar `ProjectsSection`**

`frontend/src/components/landing/ProjectsSection.tsx`:

```tsx
"use client";

import { useState } from "react";
import type { ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "@/components/portfolio/ProjectGrid";
import { editorialFor } from "@/lib/data/projectEditorial";

type Filter = "all" | "done" | "wip";

export function ProjectsSection({ projects }: { projects: ProjectSummary[] }) {
  const { t } = useLocale();
  const [filter, setFilter] = useState<Filter>("all");

  const visible =
    filter === "all" ? projects : projects.filter((p) => editorialFor(p.slug)?.category === filter);

  const filters: Filter[] = ["all", "done", "wip"];

  return (
    <SectionShell
      id="projetos"
      label={t.projects.label}
      action={
        <a
          href="/projetos"
          className="inline-flex items-center gap-[7px] border-b border-hairline-strong pb-0.5 font-body text-[13px] font-medium text-ink hover:border-accent hover:text-accent"
        >
          {t.projects.all}
          <span aria-hidden="true" className="text-[11px]">↗</span>
        </a>
      }
    >
      <div className="mb-7 flex flex-wrap items-center justify-between gap-6">
        <div className="flex gap-2">
          {filters.map((key) => (
            <button
              key={key}
              type="button"
              onClick={() => setFilter(key)}
              className={`cursor-pointer rounded-pill border px-[15px] py-2 font-body text-[12.5px] font-medium ${
                filter === key
                  ? "border-ink bg-ink text-paper"
                  : "border-hairline-strong bg-transparent text-ink/[0.7]"
              }`}
            >
              {t.projects.filters[key]}
            </button>
          ))}
        </div>
        <SourceRail label={t.projects.rail} />
      </div>

      <ProjectGrid projects={visible} emptyLabel={t.projects.empty} badges={t.projects.badges} />
    </SectionShell>
  );
}
```

Os filtros "Feitos"/"A explorar" só têm efeito em projetos com entrada em `projectEditorial.ts` — os restantes não têm categoria e só aparecem em "Todos". É consequência direta de a categoria ser conteúdo editorial e não um campo da API; não é bug.

- [ ] **Passo 5: Montar na `page.tsx`**

`frontend/src/app/page.tsx`:

```tsx
import { getProjects } from "@/lib/api/client";
import { Hero } from "@/components/landing/Hero";
import { AboutSection } from "@/components/landing/AboutSection";
import { ProjectsSection } from "@/components/landing/ProjectsSection";

export default async function HomePage() {
  const result = await getProjects({ limit: 6 });
  const projects = result?.data ?? [];

  return (
    <>
      <Hero />
      <AboutSection />
      <ProjectsSection projects={projects} />
    </>
  );
}
```

Sem `featured: true`, ao contrário da Semana 3: `featured` é um campo editorial que só o painel de administração (Semana 4+) vai poder marcar, por isso hoje **nenhum** projeto o tem — filtrar por ele devolve sempre lista vazia. Mostrar os 6 mais recentes é honesto e funciona já.

- [ ] **Passo 6: Verificar no browser (com back-end e dados reais)**

```bash
cd "C:\Users\david\Desktop\Claude\CardosOs"
docker compose up -d
```

Confirmar `curl http://localhost:8080/api/v1/projects` devolve projetos. Se a base de dados local estiver vazia, sincronizar como está documentado no `README.md` (`GITHUB_TOKEN` no `.env`; a sincronização corre por cron de 6 em 6 horas).

Reiniciar o preview do front-end (`preview_stop` + `preview_start`) para o ISR não servir uma resposta em cache anterior à sincronização — foi exatamente isso que enganou durante a verificação da Semana 3.

Abrir `http://localhost:3000` e confirmar: secção "PROJETOS" com marca de água, três botões de filtro, calha `fonte · github api` à direita, e a grelha com os projetos reais. O cartão do `cardosos` tem painel de código escuro no topo com o excerto Java; os outros cartões não têm painel — começam logo pelo título. Passar o rato por cima do cartão com painel e confirmar que a seta ↗ aparece no canto inferior direito.

- [ ] **Passo 7: Commit**

```bash
git add frontend/src/lib/data/projectEditorial.ts frontend/src/components/portfolio frontend/src/components/landing/ProjectsSection.tsx frontend/src/app/page.tsx
git commit -m "feat: secção Projetos com cartões de código e filtros"
```

---

### Tarefa 7: Secção Experiência

**Ficheiros:**
- Modificar: `frontend/src/lib/data/experience.ts` (reescrita completa)
- Criar: `frontend/src/components/landing/ExperienceSection.tsx`
- Modificar: `frontend/src/app/page.tsx`
- Apagar: `frontend/src/components/portfolio/Timeline.tsx`

**Interfaces:**
- Consome: `useLocale()` (Tarefa 2), `SectionShell` (Tarefa 5).
- Produz: a única secção de fundo escuro da landing.

- [ ] **Passo 1: Reescrever `experience.ts`**

`frontend/src/lib/data/experience.ts`:

```ts
export type ExperienceEntry = {
  company: string;
  role: { pt: string; en: string };
  /** Primeiro dia do mês de início, formato ISO. */
  start: string;
  /** Primeiro dia do mês de fim, ou null se ainda é o emprego atual. */
  end: string | null;
};

// Conteúdo editorial estático — liga-se a portfolio_experience quando o painel
// de administração (Semana 4+) existir para o gerir. Editar aqui diretamente até lá.
// SUBSTITUIR PELOS DADOS REAIS DO DAVID ANTES DE PUBLICAR: as entradas abaixo vêm
// do mockup de desenho e são fictícias.
export const EXPERIENCE: ExperienceEntry[] = [
  {
    company: "Sistemas Atlântico",
    role: { pt: "Application Support & Development", en: "Application Support & Development" },
    start: "2024-03-01",
    end: null,
  },
  {
    company: "Norvia IT Services",
    role: { pt: "Analista de Suporte Técnico", en: "Technical Support Analyst" },
    start: "2022-09-01",
    end: "2024-02-01",
  },
  {
    company: "Datalis",
    role: { pt: "Service Desk", en: "Service Desk" },
    start: "2022-01-01",
    end: "2022-08-01",
  },
];

const MONTHS_PT = ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"];
const MONTHS_EN = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

function monthsBetween(startIso: string, endIso: string | null): number {
  const start = new Date(startIso);
  const end = endIso ? new Date(endIso) : new Date();
  return (end.getFullYear() - start.getFullYear()) * 12 + (end.getMonth() - start.getMonth());
}

export function formatDuration(months: number, locale: "pt" | "en"): string {
  const years = Math.floor(months / 12);
  const rest = months % 12;
  const yearTag = locale === "pt" ? "a" : "y";
  if (years === 0) return `${rest}m`;
  if (rest === 0) return `${years}${yearTag}`;
  return `${years}${yearTag} ${rest}m`;
}

export function entryDuration(entry: ExperienceEntry, locale: "pt" | "en"): string {
  return formatDuration(monthsBetween(entry.start, entry.end), locale);
}

export function entryRange(entry: ExperienceEntry, locale: "pt" | "en"): string {
  const months = locale === "pt" ? MONTHS_PT : MONTHS_EN;
  const start = new Date(entry.start);
  const label = (d: Date) => `${months[d.getMonth()]} ${d.getFullYear()}`;
  const now = locale === "pt" ? "Agora" : "Now";
  return `${label(start)} — ${entry.end ? label(new Date(entry.end)) : now}`;
}

export function totalExperience(locale: "pt" | "en"): string {
  const total = EXPERIENCE.reduce((sum, entry) => sum + monthsBetween(entry.start, entry.end), 0);
  const prefix = locale === "pt" ? "total " : "total ";
  return prefix + formatDuration(total, locale);
}
```

O mockup tinha as durações escritas à mão (`'2a 5m'`). Aqui são **calculadas** a partir das datas — é o que a própria calha da secção afirma (`fonte · calculado a partir das datas`), e evita que o site diga "2a 5m" para sempre enquanto o tempo passa.

`monthsBetween` usa `new Date()` para o emprego atual, o que significa que o valor é calculado no servidor durante a renderização. Como a página é estática com `revalidate: 300`, o número fica no máximo 5 minutos desatualizado — irrelevante numa contagem em meses.

- [ ] **Passo 2: Criar `ExperienceSection`**

`frontend/src/components/landing/ExperienceSection.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { EXPERIENCE, entryDuration, entryRange, totalExperience } from "@/lib/data/experience";

export function ExperienceSection() {
  const { locale, t } = useLocale();

  return (
    <SectionShell
      id="experiencia"
      label={t.exp.label}
      tone="dark"
      action={
        <span className="font-mono text-[13px] font-medium tracking-[0.02em] text-paper/[0.7]">
          {totalExperience(locale)}
        </span>
      }
      rail={<SourceRail label={t.exp.rail} tone="dark" />}
    >
      <div className="flex flex-col">
        {EXPERIENCE.map((entry) => (
          <div
            key={entry.company}
            className="flex flex-wrap items-center justify-between gap-x-6 gap-y-3.5 border-t border-hairline-dark py-[26px]"
          >
            <div>
              <h3 className="mb-[5px] font-display text-job-title">{entry.company}</h3>
              <p className="font-body text-[14px] leading-[1.4] text-paper-soft">{entry.role[locale]}</p>
            </div>
            <div className="flex items-center gap-3">
              {entry.end === null && (
                <span className="rounded-chip bg-accent px-2 py-[5px] font-mono text-[9.5px] font-medium uppercase tracking-[0.1em] text-white">
                  {t.exp.nowTag}
                </span>
              )}
              <span className="whitespace-nowrap font-mono text-[12.5px] text-paper/[0.72]">
                {entryRange(entry, locale)}
              </span>
              <span className="min-w-[62px] whitespace-nowrap text-right font-mono text-[12.5px] text-paper-faint">
                {entryDuration(entry, locale)}
              </span>
            </div>
          </div>
        ))}
        <div className="border-t border-hairline-dark" />
      </div>

      <p className="mt-5 font-mono text-mono-data tracking-[0.02em] text-paper/[0.32]">{t.exp.note}</p>
    </SectionShell>
  );
}
```

- [ ] **Passo 3: Montar na `page.tsx` e apagar o `Timeline` antigo**

Em `frontend/src/app/page.tsx`, importar `ExperienceSection` e colocá-la a seguir a `<ProjectsSection ... />`:

```tsx
import { ExperienceSection } from "@/components/landing/ExperienceSection";
```

```tsx
      <ProjectsSection projects={projects} />
      <ExperienceSection />
```

```bash
cd frontend
rm src/components/portfolio/Timeline.tsx
```

- [ ] **Passo 4: Verificar no browser**

Confirmar: a seguir aos projetos, uma faixa de fundo quase preto que ocupa a largura toda; título `/EXPERIÊNCIA` claro sobre escuro, com o total (`total 4a 6m`, ou o que as datas derem hoje) alinhado à direita; três entradas com linha separadora, a primeira com a etiqueta azul "Agora". Trocar para EN e confirmar que os meses passam a inglês (`Mar 2024 — Now`) e a duração a `y`.

- [ ] **Passo 5: Commit**

```bash
git add frontend/src/lib/data/experience.ts frontend/src/components/landing/ExperienceSection.tsx frontend/src/app/page.tsx frontend/src/components/portfolio
git commit -m "feat: secção Experiência com durações calculadas"
```

---

### Tarefa 8: Secção Stack

**Ficheiros:**
- Criar: `frontend/src/components/landing/StackSection.tsx`
- Modificar: `frontend/src/app/page.tsx`
- Apagar: `frontend/src/components/portfolio/StackGrid.tsx`

**Interfaces:**
- Consome: `STACK` (`lib/data/stack.ts`, Semana 3, intocado), `useLocale()` (Tarefa 2), `SectionShell` (Tarefa 5).

Esta secção não existe no mockup — foi pedida explicitamente para não se perder o conteúdo de stack. Segue a mesma gramática visual das outras (marca de água, título com `/`, calha).

- [ ] **Passo 1: Criar `StackSection`**

`frontend/src/components/landing/StackSection.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SectionShell } from "@/components/layout/SectionShell";
import { SourceRail } from "@/components/layout/SourceRail";
import { STACK } from "@/lib/data/stack";

export function StackSection() {
  const { t } = useLocale();
  const byCategory = Object.groupBy(STACK, (item) => item.category);

  return (
    <SectionShell id="stack" label={t.stack.label} rail={<SourceRail label={t.stack.rail} />}>
      <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,220px),1fr))] gap-8">
        {Object.entries(byCategory).map(([category, items]) => (
          <div key={category}>
            <h3 className="mb-3 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
              {t.stack.categories[category as keyof typeof t.stack.categories] ?? category}
            </h3>
            <ul className="flex flex-wrap gap-2">
              {items?.map((item) => (
                <li
                  key={item.name}
                  className="rounded-pill border border-hairline bg-surface px-3.5 py-1.5 font-body text-[13px] font-medium text-ink"
                >
                  {item.name}
                </li>
              ))}
            </ul>
          </div>
        ))}
      </div>
    </SectionShell>
  );
}
```

`<h3>` sob o `<h2>` da `SectionShell` — nível correto, sem o salto que fez o `heading-order` falhar na Semana 3.

- [ ] **Passo 2: Montar na `page.tsx` e apagar o `StackGrid` antigo**

Importar e colocar a seguir a `<ExperienceSection />`:

```tsx
import { StackSection } from "@/components/landing/StackSection";
```

```tsx
      <ExperienceSection />
      <StackSection />
```

```bash
cd frontend
rm src/components/portfolio/StackGrid.tsx
```

- [ ] **Passo 3: Verificar no browser**

Confirmar: a seguir à faixa escura, secção "STACK" em fundo bege, com as categorias em maiúsculas mono e as tecnologias em pastilhas brancas com contorno. Trocar para EN e confirmar que os títulos de categoria mudam (`Linguagens` → `Languages`).

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/landing/StackSection.tsx frontend/src/app/page.tsx frontend/src/components/portfolio
git commit -m "feat: secção Stack no novo desenho"
```

---

### Tarefa 9: Secção CTA final

**Ficheiros:**
- Criar: `frontend/src/components/landing/CtaSection.tsx`
- Modificar: `frontend/src/app/page.tsx`

**Interfaces:**
- Consome: `useLocale()` (Tarefa 2), `LINKEDIN_URL` (Tarefa 2).

- [ ] **Passo 1: Criar `CtaSection`**

`frontend/src/components/landing/CtaSection.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { LINKEDIN_URL } from "@/lib/data/socials";

export function CtaSection() {
  const { t } = useLocale();

  return (
    <section className="relative overflow-hidden pb-[clamp(86px,11vw,132px)] pt-[clamp(84px,11vw,128px)] text-center">
      <div
        aria-hidden="true"
        className="pointer-events-none absolute inset-x-0 top-14 z-0 whitespace-nowrap text-center font-display text-watermark text-accent/[0.06]"
      >
        {t.cta.label}
      </div>

      <div className="relative z-[1] mx-auto max-w-[1000px] px-[clamp(20px,3.4vw,56px)]">
        <h2 className="mb-8 font-display text-cta text-balance">{t.cta.title}</h2>
        <a
          href={LINKEDIN_URL}
          className="inline-flex items-center gap-[9px] rounded-pill bg-ink px-[26px] py-4 font-body text-[15px] font-medium text-paper hover:bg-accent"
        >
          {t.cta.button}
          <span aria-hidden="true" className="text-[12px]">↗</span>
        </a>
        <p className="mt-[18px] font-mono text-[12px] tracking-[0.02em] text-ink-faint">{t.cta.handle}</p>
      </div>
    </section>
  );
}
```

Não usa `SectionShell` porque é a única secção centrada e sem título com `/` — o envelope não encaixa e forçá-lo seria pior do que repetir a marca de água aqui.

- [ ] **Passo 2: Montar na `page.tsx`**

```tsx
import { CtaSection } from "@/components/landing/CtaSection";
```

```tsx
      <StackSection />
      <CtaSection />
```

- [ ] **Passo 3: Verificar no browser**

Confirmar: no fim da página, antes do rodapé, título grande centrado com a pergunta, botão preto "Falar comigo" e o `linkedin.com/in/davidcardoso` em mono por baixo. Confirmar que o botão fica azul ao passar o rato.

- [ ] **Passo 4: Commit**

```bash
git add frontend/src/components/landing/CtaSection.tsx frontend/src/app/page.tsx
git commit -m "feat: secção final de contacto"
```

---

### Tarefa 10: `ChatDock`

**Ficheiros:**
- Modificar: `frontend/src/components/chat/ChatDock.tsx` (substitui o esboço da Tarefa 1)

**Interfaces:**
- Consome: `useLocale()` (Tarefa 2). Já está montado no `layout.tsx` da Tarefa 1.

O chatbot real chega na Semana 5 (Documento Técnico §12). Esta tarefa constrói a interface com o comportamento de fallback do mockup: a pergunta é aceite, e a resposta é sempre a mensagem de indisponibilidade. Nunca inventa respostas.

- [ ] **Passo 1: Criar `ChatDock`**

`frontend/src/components/chat/ChatDock.tsx`:

```tsx
"use client";

import { useEffect, useRef, useState } from "react";
import { useLocale } from "@/lib/i18n/LocaleProvider";

type Message = { from: "me" | "ai"; text: string };
type ChatState = "idle" | "thinking" | "error";

const STATE_COLOR: Record<ChatState, string> = {
  idle: "bg-live",
  thinking: "bg-stale",
  error: "bg-fault",
};

export function ChatDock() {
  const { t } = useLocale();
  const [open, setOpen] = useState(false);
  const [state, setState] = useState<ChatState>("idle");
  const [draft, setDraft] = useState("");
  const [messages, setMessages] = useState<Message[]>([]);
  const timer = useRef<ReturnType<typeof setTimeout> | null>(null);

  useEffect(() => {
    return () => {
      if (timer.current) clearTimeout(timer.current);
    };
  }, []);

  const shown: Message[] = messages.length > 0 ? messages : [{ from: "ai", text: t.chat.seed }];

  function send() {
    const text = draft.trim();
    if (!text) return;
    setMessages([...shown, { from: "me", text }]);
    setDraft("");
    setState("thinking");
    if (timer.current) clearTimeout(timer.current);
    timer.current = setTimeout(() => {
      setState("error");
      setMessages((current) => [...current, { from: "ai", text: t.chat.fallback }]);
    }, 900);
  }

  return (
    <div className="fixed bottom-[clamp(14px,2vw,26px)] right-[clamp(14px,2vw,26px)] z-40 flex flex-col items-end gap-3">
      {open && (
        <div
          role="dialog"
          aria-label="Chat"
          className="w-[min(352px,calc(100vw-34px))] overflow-hidden rounded-2xl border border-hairline bg-surface shadow-[0_24px_60px_rgba(20,22,27,0.16)]"
        >
          <div className="flex items-center gap-2.5 border-b border-hairline px-4 py-[15px]">
            <span aria-hidden="true" className={`h-[7px] w-[7px] rounded-full ${STATE_COLOR[state]}`} />
            <span className="font-mono text-[10.5px] font-medium uppercase tracking-[0.09em] text-ink-soft">
              {t.chat.states[state]}
            </span>
            <span className="flex-1" />
            <button
              type="button"
              onClick={() => setOpen(false)}
              aria-label={t.chat.close}
              className="cursor-pointer px-1 py-0.5 text-[15px] text-ink-faint"
            >
              ✕
            </button>
          </div>

          <div role="log" aria-live="polite" className="flex max-h-[300px] flex-col gap-3 overflow-y-auto p-4">
            {shown.map((message, index) => (
              <div
                key={index}
                className={`max-w-[86%] rounded-xl border px-3 py-2.5 font-body text-[13.5px] leading-[1.5] text-pretty ${
                  message.from === "me"
                    ? "self-end border-ink bg-ink text-paper"
                    : "self-start border-hairline bg-paper text-ink"
                }`}
              >
                {message.text}
              </div>
            ))}
          </div>

          <div className="flex gap-2 border-t border-hairline px-3.5 py-3">
            <input
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === "Enter") send();
              }}
              placeholder={t.chat.placeholder}
              className="flex-1 rounded-[9px] border border-hairline-strong px-3 py-2.5 font-body text-[13.5px] text-ink outline-none focus-visible:border-accent"
            />
            <button
              type="button"
              onClick={send}
              className="cursor-pointer rounded-[9px] bg-ink px-3.5 py-2.5 font-body text-[13px] font-medium text-paper"
            >
              {t.chat.send}
            </button>
          </div>

          <p className="m-0 px-4 pb-3.5 font-mono text-[10px] leading-[1.45] text-ink-faint">{t.chat.disclaimer}</p>
        </div>
      )}

      <button
        type="button"
        onClick={() => setOpen((current) => !current)}
        className="flex cursor-pointer items-center gap-2.5 rounded-pill bg-ink px-5 py-3.5 font-body text-[13.5px] font-medium text-paper shadow-[0_10px_30px_rgba(20,22,27,0.22)] hover:bg-accent"
      >
        <span aria-hidden="true" className="h-[7px] w-[7px] rounded-full bg-[#7aa6e6]" />
        {t.chat.fab}
      </button>
    </div>
  );
}
```

- [ ] **Passo 2: Verificar no browser**

Confirmar: botão preto flutuante no canto inferior direito com "Perguntar sobre mim". Clicar e confirmar que o painel abre com a mensagem inicial. Escrever uma pergunta e carregar em `Enter`: a pergunta aparece à direita a preto, o indicador de estado passa a "a pensar…" amarelo, e cerca de um segundo depois aparece a resposta de indisponibilidade com o indicador vermelho "erro · fallback ativo". Fechar no ✕.

- [ ] **Passo 3: Commit**

```bash
git add frontend/src/components/chat/ChatDock.tsx
git commit -m "feat: interface do chat com fallback até haver modelo ligado"
```

---

### Tarefa 11: Adaptar `/projetos` e `/projetos/[slug]` + verificação final

**Ficheiros:**
- Modificar: `frontend/src/app/projetos/[slug]/page.tsx`
- Modificar: `README.md`
- (`ProjectsIndex.tsx` e `app/projetos/page.tsx` já foram feitos na Tarefa 6 — ver a nota de divergência lá. Saltar os Passos 1 e 2 abaixo.)

**Interfaces:**
- Consome: tudo das Tarefas 1-10.

- [ ] **Passo 1: Criar `ProjectsIndex`**

A página `/projetos` precisa de `useLocale()` para os textos, mas quem busca os dados é a página (Server Component). Este componente faz a ponte.

`frontend/src/components/portfolio/ProjectsIndex.tsx`:

```tsx
"use client";

import type { ProjectSummary } from "@/lib/api/types";
import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";
import { ProjectGrid } from "./ProjectGrid";

export function ProjectsIndex({ projects }: { projects: ProjectSummary[] }) {
  const { t } = useLocale();

  return (
    <div className="mx-auto max-w-[1560px] px-[clamp(20px,3.4vw,56px)] py-14">
      <h1 className="mb-4 font-display text-section">
        <span className="text-ink-ghost">/</span>
        {t.projects.label}
      </h1>
      <div className="mb-8">
        <SourceRail label={t.projects.rail} />
      </div>
      <ProjectGrid projects={projects} emptyLabel={t.projects.empty} badges={t.projects.badges} />
    </div>
  );
}
```

- [ ] **Passo 2: Simplificar `/projetos`**

`frontend/src/app/projetos/page.tsx`:

```tsx
import { getProjects } from "@/lib/api/client";
import { ProjectsIndex } from "@/components/portfolio/ProjectsIndex";

export const metadata = { title: "Projetos — David Cardoso" };

export default async function ProjectsIndexPage() {
  const result = await getProjects();
  return <ProjectsIndex projects={result?.data ?? []} />;
}
```

- [ ] **Passo 3: Adaptar o detalhe ao novo sistema**

Em `frontend/src/app/projetos/[slug]/page.tsx`, substituir apenas o `return` do componente (a lógica de `generateStaticParams`, `generateMetadata` e `notFound()` fica igual):

```tsx
  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <h1 className="font-display text-section">{project.name}</h1>
      {project.description && <p className="mt-3 font-body text-lead text-ink-soft text-pretty">{project.description}</p>}

      <p className="mt-4 font-mono text-mono-data text-ink-faint">
        {project.primaryLanguage} · ★ {project.stars} · ⑂ {project.forks}
        {project.pushedAt && <> · {new Date(project.pushedAt).toLocaleDateString("pt-PT")}</>}
      </p>

      {project.topics.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-2">
          {project.topics.map((topic) => (
            <li
              key={topic}
              className="rounded-chip border border-hairline px-2 py-1 font-mono text-[10px] uppercase tracking-[0.05em] text-ink-soft"
            >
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
          <a
            href={project.repoUrl}
            className="inline-flex items-center gap-2 rounded-pill bg-ink px-[18px] py-[11px] font-body text-[13px] font-medium text-paper hover:bg-accent"
          >
            GitHub
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        )}
        {project.homepageUrl && (
          <a
            href={project.homepageUrl}
            className="inline-flex items-center gap-2 rounded-pill border border-hairline-strong px-[18px] py-[11px] font-body text-[13px] font-medium text-ink hover:border-ink"
          >
            Live
            <span aria-hidden="true" className="text-[11px]">↗</span>
          </a>
        )}
      </div>

      {project.readmeMarkdown && (
        <article className="prose prose-slate mt-10 max-w-[68ch]">
          <Markdown rehypePlugins={[rehypeSanitize]}>{project.readmeMarkdown}</Markdown>
        </article>
      )}
    </div>
  );
```

Remover `dark:prose-invert` do `<article>`: já não há tema escuro no site.

- [ ] **Passo 4: Compilar e verificar tudo no browser**

```bash
cd frontend
npx tsc --noEmit
npm run build
```

O `npm run build` precisa do back-end a correr (`generateStaticParams` chama a API) — foi assim que falhou na Semana 3.

Com o preview a correr, percorrer as três páginas: `/` (hero → sobre → projetos → experiência → stack → contacto), `/projetos`, e um detalhe (`/projetos/<slug>`). Confirmar que o nav e o rodapé aparecem iguais nas três, e que trocar para EN em qualquer página muda os textos e se mantém ao navegar entre secções da mesma página.

- [ ] **Passo 5: Verificação de acessibilidade e desempenho**

Com o front-end em modo produção (`npm run start`, com o back-end a correr), correr o Lighthouse. Nesta máquina não há Chrome instalado — usar o Edge, como já foi feito na Semana 3:

```bash
cd frontend
CHROME_PATH="C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe" npx --yes lighthouse http://localhost:3000 --only-categories=performance,accessibility --output=json --output-path=./lighthouse-report.json --chrome-flags="--headless --no-sandbox --disable-gpu"
```

O comando termina com um erro `EPERM` a limpar a pasta temporária — é inofensivo e acontece depois de o relatório já estar escrito. Ler os resultados:

```bash
node -e "const r=require('./lighthouse-report.json');console.log('Perf',Math.round(r.categories.performance.score*100),'A11y',Math.round(r.categories.accessibility.score*100));for(const ref of r.categories.accessibility.auditRefs){const a=r.audits[ref.id];if(a.score!==null&&a.score<1)console.log('FAIL:',ref.id)}"
```

Esperado: ambos ≥ 90. Corrigir as falhas de acessibilidade que apareçam — em especial `color-contrast`, porque a nova paleta tem muito texto esbatido (`ink-faint` a 42% sobre bege) que é candidato natural a falhar. Se `color-contrast` falhar, **escurecer o token** em `globals.css` até passar, em vez de aceitar a falha: aqui a paleta é nossa e alterável, ao contrário da situação da Semana 3 em que os valores vinham fixos do Documento de Design.

Apagar o relatório no fim (`rm lighthouse-report.json`) — é um ficheiro de trabalho, não entra no repositório.

- [ ] **Passo 6: Verificação de teclado**

Navegar a landing só com `Tab`, sem rato. Confirmar: o link "Saltar para o conteúdo" aparece ao primeiro `Tab`; a ordem segue a ordem visual; todos os elementos focados têm anel visível (foi um problema real na Semana 3 — os botões que usam `focus-visible:ring` do shadcn não mostravam nada; os componentes deste plano usam `outline`, que funciona).

- [ ] **Passo 7: Atualizar o `README.md`**

Acrescentar por baixo da lista de semanas:

```markdown
O front-end foi redesenhado em 2026-08-13 a partir de um mockup fornecido pelo David
(`docs/superpowers/plans/2026-08-13-redesign-frontend.md`). O site tem um único tema
(o modo escuro da Semana 3 foi removido) e um seletor PT/EN que troca texto no cliente —
a i18n completa com rotas por locale continua agendada para a Semana 8.
```

- [ ] **Passo 8: Commit**

```bash
git add frontend/src/app/projetos frontend/src/components/portfolio/ProjectsIndex.tsx README.md
git commit -m "feat: páginas de projetos no novo desenho e fecho do redesign"
```

---

## Auto-revisão

**Cobertura do mockup:**
- Nav com PT/EN, links e botão de contacto → Tarefa 3. ✓
- Hero com nome em contorno + preenchido, cargo, frase, CTA, chips sociais → Tarefa 4. ✓
- Secção Sobre com três parágrafos + cartão AGORA → Tarefa 5. ✓
- Secção Projetos com filtros, calha e cartões com painel de código → Tarefa 6. ✓
- Secção Experiência escura com etiqueta "Agora" e durações → Tarefa 7. ✓
- Secção CTA final centrada → Tarefa 9. ✓
- Rodapé com chips sociais e mapa do site → Tarefa 3. ✓
- ChatDock flutuante com estados e fallback → Tarefa 10. ✓
- Marcas de água por secção → Tarefa 5 (`SectionShell`) e Tarefa 9. ✓
- Link "Este site" (`/este-site`), botão "Ver mais sobre mim" (`/sobre`), contadores no nav, fontes Spotify/WakaTime/Strava no rodapé → **deliberadamente omitidos**, cada um justificado na tarefa respetiva (páginas inexistentes, dados inexistentes).

**Face ao que já existia:**
- `lib/api/` intocado. ✓
- `ContributionHeatmap`/`StatCard` mantidos no repositório, sem uso. ✓
- `StackGrid`/`Timeline`/`Section`/`Header`/`ThemeToggle`/`StatusStrip` apagados, cada um com substituto identificado. ✓
- `LanguageBar` reutilizado sem alterações. ✓

**Consistência de tipos:** `SourceRail` muda de assinatura na Tarefa 5 e todos os seus consumidores (Tarefas 5, 6, 7, 8, 11) usam a nova. `ProjectGrid` muda de assinatura na Tarefa 6 e os dois consumidores (Tarefa 6 e Tarefa 11) usam a nova. `ExperienceEntry` muda de forma na Tarefa 7 e o único consumidor é criado nessa mesma tarefa.

**Placeholders:** as entradas de `EXPERIENCE` (Tarefa 7) e as linhas do cartão AGORA (Tarefa 2) são dados fictícios vindos do mockup, assinalados em comentário no código e com nota visível na interface no caso do AGORA. São conteúdo a substituir, não código por escrever.

---

## Entrega e próximos passos

Plano completo e guardado em `docs/superpowers/plans/2026-08-13-redesign-frontend.md`.

Tal como nas Semanas 1-3, recomenda-se **execução inline, tarefa a tarefa** — as dependências de sequência são fortes (tokens → locale → chrome → secções) e o valor de correr tentativas em paralelo já se mostrou baixo neste projeto.
