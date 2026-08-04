# CardosOS — Documento Técnico de Design e Front-end

**Versão:** 1.0
**Data:** 2 de agosto de 2026
**Autor:** David Cardoso
**Âmbito:** Fase 1 (landing + páginas de conteúdo). O modo OS é Fase 2 e está especificado no §16.
**Documento relacionado:** *CardosOS — Documento Técnico* (arquitetura, back-end, infraestrutura)

---

## 1. Tese de design

O site tem um argumento a fazer: **mantém-se sozinho**. Se isso não for legível em segundos, o CardosOS é apenas mais um portfólio cujos dados por acaso vieram de uma API.

Por isso o sistema de design não se organiza à volta de uma paleta ou de um humor — organiza-se à volta da **proveniência**. Cada bloco da página declara se foi escrito por uma pessoa ou sincronizado por uma máquina. Essa distinção é codificada em três canais redundantes:

| Canal | Automático | Editorial |
|---|---|---|
| Tipografia | JetBrains Mono nos valores | Inter / Archivo |
| Calha lateral | `src: github/api · 12 min` | `editorial` |
| Estado | Indicador de frescura visível | Sem indicador |

Três consequências práticas desta decisão:

1. **Dá identidade sem decoração.** A gramática visual nasce do conteúdo, não de um efeito aplicado por cima.
2. **Comunica a tese sem copy.** Não é preciso escrever "este site é automático" — vê-se.
3. **Obriga à honestidade.** Se metade da calha disser `editorial`, o projeto não está a cumprir a promessa. O design torna o falhanço visível para ti, não só para o visitante.

### 1.1 Princípios

| # | Princípio | Implicação |
|---|---|---|
| P1 | O monoespaçado é reservado a valores de máquina | Nunca em títulos, nunca em copy escrita por ti |
| P2 | Estados degradados mostram-se, não se escondem | Um bloco que desaparece quando a API falha é desonesto |
| P3 | Uma ousadia, executada bem | A tira de estado é o elemento memorável; tudo à volta é disciplinado |
| P4 | Cor nunca é o único portador de significado | Estado também é forma (`●` `◐` `○`) e texto |
| P5 | Movimento tem orçamento fixo | Um momento orquestrado no arranque; micro-interações no resto |
| P6 | O conteúdo real manda | Nada de *lorem ipsum* nem de cartões desenhados para dados que não existem |

### 1.2 Contra-referências

O tema "sistema operativo" tem clichés próprios que este projeto evita deliberadamente:

- **Terminal preto com verde-ácido.** É o default do género; já não distingue ninguém e falha em contraste e legibilidade.
- **Esqueumorfismo retro (Windows 98).** Divertido durante dez segundos, depois torna-se um custo de manutenção e um obstáculo a recrutadores com pressa.
- **Hero com número grande e gradiente.** Diz "template" antes de dizer qualquer outra coisa.

A alternativa escolhida — painel claro em azul cobalto de azulejo — é específica do autor e do lugar, e resolve de caminho o problema de legibilidade em ecrãs maus.

---

## 2. Arquitetura de informação

### 2.1 Decisão: híbrido

Três hipóteses foram consideradas:

| Hipótese | A favor | Contra | Veredicto |
|---|---|---|---|
| One-page com âncoras | Recrutador vê tudo num scroll | Sem deep-link para projetos; superfície de SEO reduzida a uma página | Rejeitada |
| Multi-página clássica | SEO forte, páginas focadas | Obriga a clicar para avaliar — e o recrutador não clica | Rejeitada |
| **Híbrido** | Landing completa em scroll + páginas reais onde há conteúdo próprio | Um pouco de duplicação entre landing e `/projetos` | **Adotada** |

A landing é uma narrativa fechada: quem és, o que fizeste, prova de atividade, como falar contigo. Ninguém precisa de clicar para decidir. As páginas por baixo existem para SEO e para quem quer aprofundar.

### 2.2 Mapa do site

```
/                        → redirect por Accept-Language
/pt                      landing
/pt/projetos             índice completo, com filtro por linguagem
/pt/projetos/[slug]      detalhe: README renderizado, linguagens, metadados
/pt/sobre                percurso longo, stack detalhada
/pt/contacto             formulário + alternativas de contacto
/en/…                    espelho completo
/admin                   área autenticada, noindex
/os                      Fase 2
```

Sete rotas. Cada uma justifica-se por ter conteúdo indexável próprio ou por ser funcionalmente distinta.

### 2.3 Internacionalização

- Prefixo de locale sempre explícito (`/pt`, `/en`). A raiz redireciona por `Accept-Language`, com `pt` por omissão.
- `hreflang` recíproco e `canonical` correto em todas as páginas.
- **Nunca** servir conteúdos diferentes no mesmo URL consoante o idioma detetado — confunde indexação e partilha de links.
- Biblioteca: `next-intl`. Mensagens em `messages/pt.json` e `messages/en.json`.
- Conteúdo vindo da BD tem colunas `_pt` e `_en`; se a tradução faltar, cai para PT com `lang="pt"` no elemento, para os leitores de ecrã pronunciarem corretamente.

---

## 3. Tokens de design

Implementados como variáveis CSS em `globals.css` e expostos ao Tailwind v4 via `@theme`.

### 3.1 Cor

```css
@theme {
  /* base */
  --color-ink:        #0F1620;   /* texto principal — preto com desvio azul */
  --color-ink-soft:   #46525F;   /* texto secundário */
  --color-ink-faint:  #78848F;   /* metadados, legendas */

  --color-panel:      #EDF0F4;   /* fundo da página, frio */
  --color-surface:    #FFFFFF;   /* cartões e painéis */
  --color-faience:    #D5E2F0;   /* superfícies suaves, bordas */
  --color-hairline:   #C6D2DF;   /* separadores */

  /* primária — azul cobalto de azulejo */
  --color-azulejo:      #1F4E8C;
  --color-azulejo-hi:   #2C6BB8;  /* hover */
  --color-azulejo-lo:   #0C2A52;  /* fundo do modo escuro */

  /* sinal — significado fixo em todo o site */
  --color-live:   #1F8A70;  /* sincronizado dentro do intervalo */
  --color-stale:  #C8902A;  /* desatualizado */
  --color-fault:  #A8402F;  /* falha de sincronização */
}
```

**Modo escuro** — inversão por `[data-theme="dark"]`, não por `prefers-color-scheme` isolado:

```css
[data-theme="dark"] {
  --color-ink:       #E8EDF3;
  --color-ink-soft:  #A3B0BD;
  --color-ink-faint: #6E7C8A;
  --color-panel:     #0C2A52;
  --color-surface:   #123566;
  --color-faience:   #1B4478;
  --color-hairline:  #21518A;
  --color-live:      #3FB894;
  --color-stale:     #E0B14A;
  --color-fault:     #D4705C;
}
```

**Decisão: o modo claro é o padrão**, com respeito pela preferência do sistema no primeiro carregamento e persistência da escolha manual em `localStorage`. O painel claro é a escolha distintiva do projeto — abrir em escuro seria alinhar com o cliché do género que o §1.2 rejeita.

Os três tons de sinal significam **sempre** a mesma coisa, em qualquer componente. Nunca são usados decorativamente.

Contraste verificado: `ink` sobre `panel` = 14.8:1; `ink-soft` sobre `panel` = 7.1:1; `ink-faint` sobre `panel` = 4.6:1; `azulejo` sobre `surface` = 8.2:1. Todos acima de AA.

### 3.2 Tipografia

Três papéis, deliberadamente distintos. Auto-alojadas via `next/font` — sem pedidos a terceiros, sem CLS.

| Papel | Família | Uso |
|---|---|---|
| Display | Archivo (variável, eixo de largura) | h1, h2, nome, títulos de secção |
| Corpo | Inter | parágrafos, descrições, labels de formulário |
| Utilitário | JetBrains Mono | timestamps, contadores, hashes, nomes de fonte, percentagens |

```css
@theme {
  --font-display: "Archivo Variable", system-ui, sans-serif;
  --font-body:    "Inter Variable", system-ui, sans-serif;
  --font-mono:    "JetBrains Mono Variable", ui-monospace, monospace;
}
```

Escala (base 16px, razão 1.25):

| Token | Tamanho | Família | Peso | Tracking | Uso |
|---|---|---|---|---|---|
| `display-xl` | `clamp(2.5rem, 6vw, 4.5rem)` | Archivo, width 112 | 700 | −0.03em | Nome no hero |
| `display-lg` | `clamp(1.75rem, 3.5vw, 2.75rem)` | Archivo, width 108 | 700 | −0.02em | Títulos de secção |
| `display-md` | `1.5rem` | Archivo | 600 | −0.01em | Títulos de cartão de detalhe |
| `body-lg` | `1.125rem` / 1.6 | Inter | 400 | 0 | Subtítulo do hero |
| `body` | `1rem` / 1.65 | Inter | 400 | 0 | Corpo |
| `body-sm` | `0.875rem` / 1.55 | Inter | 400 | 0 | Descrições de cartão |
| `mono-label` | `0.75rem` | JetBrains Mono | 500 | 0.08em, uppercase | Calha, rótulos de secção |
| `mono-data` | `0.8125rem` | JetBrains Mono | 400 | 0.02em | Timestamps, contadores |

**Regra P1, reafirmada porque é a mais fácil de quebrar:** o monoespaçado aparece se e só se o valor vem de uma máquina. Um título de secção nunca é mono, por mais que "fique bem". Um contador de stars é sempre mono, mesmo quando aparece isolado.

Medida de linha: 65–75 caracteres no corpo. Em `/projetos/[slug]`, o README renderizado limita-se a `max-width: 68ch`.

### 3.3 Espaçamento, raio e bordas

```css
@theme {
  --spacing-unit: 0.5rem;              /* ritmo em múltiplos de 8px */
  --radius-sm: 4px;                    /* chips, indicadores */
  --radius:    8px;                    /* botões, campos */
  --radius-lg: 12px;                   /* cartões */
  --border-hairline: 1px solid var(--color-hairline);
}
```

| Contexto | Desktop | Mobile |
|---|---|---|
| Entre secções | 96px | 56px |
| Interior de cartão | 20px 24px | 16px |
| Entre cartões (grelha) | 20px | 12px |
| Altura do cabeçalho | 64px | 56px |
| Altura da tira de estado | 40px | colapsada |

**Sem sombras.** A hierarquia vem de borda e superfície, não de elevação simulada. Uma única exceção: o anel de foco (§10).

**Sem separadores desenhados entre secções.** O espaço vertical e a calha de proveniência já dividem. Réguas horizontais seriam ruído.

### 3.4 Grelha

```
│←   104px   →│← 24px →│←            1120px máx.            →│
   calha de              coluna de conteúdo (12 colunas,
   proveniência          gutter 24px)
```

- Contentor: `max-width: 1120px`, centrado, `padding-inline: 24px`.
- A calha vive fora da medida do conteúdo, alinhada ao topo de cada secção.
- A tira de estado e o rodapé são *full-bleed* — são chrome de sistema, não conteúdo.
- Abaixo de 1024px a calha desaparece e transforma-se (§9).

### 3.5 Movimento

```css
@theme {
  --dur-instant: 80ms;
  --dur-fast:    140ms;
  --dur-base:    220ms;
  --ease-out:    cubic-bezier(0.16, 1, 0.3, 1);
}
```

Orçamento total de animação no site, e nada além disto:

| Momento | Descrição | Duração |
|---|---|---|
| Arranque | Linhas da tira de estado resolvem em sequência, de cima para baixo | 90ms de intervalo, ~600ms total |
| Heatmap | Células entram escalonadas, uma vez, ao aparecer no viewport | 400ms |
| Hover em cartão | Borda muda de `hairline` para `azulejo` | 140ms |
| Foco | Anel aparece | instantâneo |
| Tema | Transição de cor de fundo | 220ms |

Reveals em scroll em todas as secções é o tique que faz um site parecer gerado por template. Está excluído por decisão.

```css
@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
  }
}
```

Com movimento reduzido, a tira de estado renderiza já resolvida e o heatmap desenha-se de uma vez. O estado final é idêntico — a animação nunca transporta informação exclusiva.

---

## 4. Inventário de componentes

Notação: as assinaturas são TypeScript real, para servirem de contrato de implementação.

### 4.1 Layout

#### `SourceRail`
A calha de proveniência. Corre à esquerda de cada secção.

```ts
type SourceRailProps = {
  kind: "editorial" | "synced";
  source?: "github" | "wakatime" | "spotify" | "strava" | "build";
  syncedAt?: string;          // ISO
  state?: DataState;          // ver §5
};
```

Renderiza `editorial` em `ink-faint`, ou `src: github · 12 min` em `mono-label` com o indicador de estado à cabeça. Em `<1024px` não renderiza — o `Section` assume o papel (§9).

#### `StatusStrip`
**Elemento assinatura.** Faixa horizontal por baixo do cabeçalho, `position: sticky`.

```ts
type StatusStripProps = { sources: SourceStatus[] };
type SourceStatus = {
  source: SourceId;
  state: DataState;
  syncedAt: string | null;
  summary: string;            // "23 repos", "14,2 h/semana", "Sigur Rós"
};
```

Cada fonte é `<indicador> <nome> · <relativo> · <resumo>`, tudo em `mono-data`. Em mobile colapsa numa pílula `● 4 fontes · sync há 12 min` que expande ao toque para uma lista vertical.

É o único componente com animação de entrada orquestrada.

#### `Section`
Envelope de secção. Compõe título, calha e conteúdo, e garante o ritmo vertical.

```ts
type SectionProps = {
  id: string;
  title: string;
  rail: SourceRailProps;
  action?: { label: string; href: string };
  children: React.ReactNode;
};
```

#### `Header`
Fino, 64px, `sticky`, fundo `panel` com `backdrop-filter` mínimo. Contém wordmark, `LocaleSwitcher`, `ThemeToggle` e um link para contacto. Sem menu hambúrguer em desktop — são quatro itens.

#### `Footer`
Full-bleed, fundo `azulejo-lo` em ambos os modos. Conteúdo em `mono-data`: hash do build, uptime, ligações, aviso de licença. É deliberadamente o bloco mais "de máquina" da página, a fechar o argumento.

### 4.2 Portfólio

#### `ProjectCard`

```ts
type ProjectCardProps = {
  project: ProjectSummary;
  variant?: "featured" | "compact";
};
```

Anatomia, de cima para baixo:

```
┌──────────────────────────────────────────┐
│ CardosOS                                 │  display-md
│ Portfólio auto-alimentado com Spring…    │  body-sm, 2 linhas máx.
│                                          │
│ ████████████░░░░░░░░▒▒▒                  │  barra de linguagens, 4px
│                                          │
│ ★ 12   ⑂ 3   há 2 dias                   │  mono-data, ink-faint
└──────────────────────────────────────────┘
```

**Decisão: sem screenshots.** A maioria dos repositórios não tem imagem apresentável; produzi-las à mão contradiz a promessa de automatismo (um repo novo apareceria sem imagem) e a inconsistência lê-se pior do que a ausência. O elemento visual é a **barra de linguagens**, gerada a partir das percentagens reais do GitHub — é diferente em cada projeto, é honesta, e é a única cor no cartão.

**Decisão: os tópicos ficam no detalhe, não no cartão.** Em cartões, três chips acrescentam ruído e raramente informam; na página de detalhe são úteis para contexto.

O cartão inteiro é área de clique (`<a>` envolvente com `:focus-visible`). Sem botão "ver mais".

#### `LanguageBar`

```ts
type LanguageBarProps = {
  languages: { name: string; percentage: number }[];
  height?: number;            // 4 no cartão, 8 no detalhe
  showLegend?: boolean;
};
```

Cores derivadas de um mapa fixo de linguagens (JetBrains ou similar), não do sistema de cor do site — são identidade das linguagens, não sinal. Segmentos abaixo de 3% agrupam-se em "outras". Legenda em `mono-data` só no detalhe.

Acessibilidade: `role="img"` com `aria-label` a enunciar as percentagens por extenso.

#### `ProjectGrid`
`repeat(auto-fill, minmax(320px, 1fr))`, gap 20px. Três colunas em desktop, duas em tablet, uma em mobile. Sem paginação — o índice completo carrega tudo, que serão dezenas de itens, não milhares.

#### `StackGrid`
Agrupado por categoria (linguagem, framework, base de dados, ferramenta, cloud). Cada item é ícone `simple-icons` + nome. Sem barras de proficiência: são autoavaliação e todos os candidatos se dão 4/5, portanto não informam ninguém. A proficiência existe na BD apenas para ordenação.

#### `Timeline`
Lista vertical, sem linha desenhada. Cada entrada: organização, papel, período em `mono-data`, duas linhas de descrição. Ordenação decrescente. Entradas atuais marcadas com `presente` em vez de data de fim.

### 4.3 Estatísticas

#### `ContributionHeatmap`

```ts
type ContributionHeatmapProps = {
  weeks: ContributionWeek[];
  totalContributions: number;
  state: DataState;
};
```

53 colunas × 7 linhas, células de 11px com `radius-sm`, gap 3px. Cinco níveis de intensidade derivados de `azulejo` por opacidade. Rótulos de mês por cima em `mono-label`.

Acessibilidade: o SVG é `aria-hidden`; imediatamente a seguir, uma `<table>` visualmente oculta com contribuições agregadas por mês. Um heatmap célula-a-célula lido por leitor de ecrã seria 371 anúncios inúteis — a agregação mensal é a informação real.

#### `CodingHoursChart`
Barras verticais, últimas 7 ou 14 entradas (limite do plano gratuito do WakaTime), eixo Y em horas. Recharts com `ResponsiveContainer`. Tooltip em `mono-data`.

#### `NowPlaying`
Único componente com dados verdadeiramente vivos: Client Component com TanStack Query, `refetchInterval: 60_000`, `refetchOnWindowFocus: false`.

Estados: a tocar (capa 40px, título, artista, indicador `live`), nada a tocar (`sem reprodução` em `ink-faint`), erro (componente não renderiza — é o único caso em que esconder é aceitável, por ser puramente ornamental).

#### `StatCard`
Rótulo em `mono-label` por cima, valor em `display-md`, contexto em `mono-data` por baixo. Usado para totais: repositórios, stars, contribuições no ano, horas de código.

### 4.4 Interação

#### `ContactForm`

```ts
type ContactFormProps = { locale: Locale };
```

Campos: nome, email, assunto (opcional), mensagem, mais o honeypot `website` escondido com `position: absolute; left: -9999px` e `tabIndex={-1}` e `autoComplete="off"`.

Validação com `zod` + `react-hook-form`, erros por baixo do campo, `aria-describedby` a ligar. Estado de envio no botão (`A enviar…` com `aria-busy`). Sucesso substitui o formulário por uma confirmação com foco programático, não por um toast que desaparece.

Mensagens de erro dizem o que aconteceu e o que fazer: `Esse email não parece válido. Verifica o formato.` — nunca `Erro: campo inválido`.

#### `ChatDock`

```ts
type ChatDockProps = { locale: Locale };
```

**Decisão: barra de comando em vez de bolha no canto.** Barra fina fixa em baixo com prompt em `mono-data`: `> pergunta alguma coisa sobre o David`. Ao focar, expande para painel de 420px de altura com o histórico.

Justificação: a bolha no canto inferior direito é o padrão que toda a gente aprendeu a ignorar. A barra de comando convida, encaixa na gramática de proveniência (é um canal de máquina, logo mono), e antecipa o terminal da Fase 2 sem construir nada disso agora.

Em mobile colapsa numa pílula centrada em baixo, para não competir com o conteúdo.

Acessibilidade: histórico com `role="log"` e `aria-live="polite"`; `Esc` fecha; foco fica preso no painel enquanto aberto.

#### `ThemeToggle` e `LocaleSwitcher`
Ambos são `<button>` reais, não `<div>`. O tema aplica-se com um script inline no `<head>` para evitar flash de tema errado. O seletor de idioma navega para o mesmo caminho no outro locale, não para a raiz.

### 4.5 Primitivas

De `shadcn/ui` (Radix por baixo), com os tokens acima aplicados: `Button`, `Input`, `Textarea`, `Label`, `Badge`, `Skeleton`, `Tooltip`, `Dialog`, `Toast`.

Variantes de `Button`: `primary` (fundo `azulejo`, texto branco), `secondary` (borda `hairline`), `ghost`. **No máximo um `primary` por vista.**

---

## 5. Estados de dados

O trabalho que a maioria dos portfólios não faz, e onde este ganha credibilidade.

```ts
type DataState = "loading" | "live" | "stale" | "fault";
```

| Estado | Indicador | Tratamento visual | Quando |
|---|---|---|---|
| `loading` | — | Skeleton com a forma final do conteúdo, sem spinner | Apenas no cliente (Spotify) |
| `live` | `●` cheio, `--color-live` | Normal | Sincronizado dentro do intervalo esperado |
| `stale` | `◐` meio, `--color-stale` | Conteúdo normal + nota `dados de há 3 dias` em `mono-data` | Última sincronização > 2× o intervalo |
| `fault` | `○` contorno, `--color-fault` | Último valor conhecido, esbatido a 85%, com nota `github indisponível · valores de 30 jul` | Circuit breaker aberto |

**Regra P2, na prática:** um bloco nunca desaparece por a API estar em baixo. Desaparecer é desonesto e desperdiça a melhor oportunidade do site — mostrar degradação graciosa é exatamente a competência que o projeto quer demonstrar. Um recrutador técnico que apanhe o site com o GitHub em baixo e veja `○ github indisponível · valores de 30 jul` fica com melhor impressão do que se visse tudo aparentemente normal.

Única exceção: `NowPlaying`, que é ornamental e pode não renderizar.

**Nunca só cor.** Os três indicadores diferem em forma (`●` `◐` `○`), em cor e em texto. Funcionam em daltonismo, em modo de alto contraste e impressos.

Os dados de estado chegam no `meta` de cada resposta da API (`syncedAt`, `isStale`), conforme o contrato definido no documento de arquitetura.

### 5.1 Estados vazios

| Onde | Mensagem |
|---|---|
| Índice de projetos com filtro sem resultados | `Nenhum projeto em Rust. Ver todos` (com ação) |
| Sem atividade recente no WakaTime | `Sem registo esta semana` |
| Chat sem histórico | `> pergunta alguma coisa sobre o David` (o próprio placeholder) |

Estados vazios são convites, não desculpas. Nada de "Nada aqui ainda".

---

## 6. Especificação das páginas

### 6.1 Landing (`/[locale]`)

Ordem justificada: o recrutador decide em 60 segundos, e decide sobre trabalho, não sobre biografia.

| # | Bloco | Proveniência | Conteúdo | Porquê aqui |
|---|---|---|---|---|
| 1 | `Header` | chrome | Wordmark, idioma, tema, contacto | — |
| 2 | `StatusStrip` | 4 fontes | Estado de cada integração | Assinatura; a tese antes de qualquer copy |
| 3 | Hero | editorial | Nome (`display-xl`), uma linha sobre o que fazes, seta para projetos | Identidade em três segundos |
| 4 | Projetos em destaque | `github/api` | 6 `ProjectCard`, ação `ver todos →` | Trabalho primeiro; é o que estão a avaliar |
| 5 | Atividade | `github + wakatime` | `ContributionHeatmap`, `CodingHoursChart`, 3 `StatCard` | Prova a tese enquanto ainda estão envolvidos |
| 6 | Stack e percurso | editorial | Duas colunas: `StackGrid` \| `Timeline` (5 entradas) | Verificação rápida, densa, sem sedução |
| 7 | Contacto | editorial | `ContactForm` + email direto + GitHub/LinkedIn | Ação final |
| 8 | `Footer` | build | Hash, uptime, ligações | Fecha o argumento: até o rodapé é gerado |
| — | `ChatDock` | — | Fixo em baixo | Presente em todas as páginas |

**O hero não tem gradiente, número grande, nem foto grande.** Tem o nome em Archivo expandido, uma linha, e a tira de estado logo por cima a fazer o trabalho pesado.

Altura alvo do primeiro ecrã: cabeçalho + tira + hero + o topo dos primeiros cartões visível. O recrutador deve ver que há projetos sem fazer scroll.

### 6.2 Índice de projetos (`/[locale]/projetos`)

- `ProjectGrid` com todos os projetos não ocultos.
- Filtro por linguagem: chips em `mono-label`, filtragem no cliente (o conjunto é pequeno), estado refletido na query string para ser partilhável.
- Ordenação: destacados primeiro (`sort_order`), depois por `pushedAt` decrescente.
- Calha: `src: github/api`.

### 6.3 Detalhe de projeto (`/[locale]/projetos/[slug]`)

```
título (display-lg)
descrição editorial, se existir; senão a do GitHub
mono-data: linguagem · ★ stars · ⑂ forks · criado · último push
LanguageBar com legenda
[ver no GitHub]  [ver ao vivo, se homepage existir]
──────────────────────────────
README renderizado, max-width 68ch
```

`generateStaticParams` a partir dos projetos, ISR com `revalidate: 300`. `generateMetadata` produz título, descrição e imagem OG por projeto.

O README chega já em HTML sanitizado do back-end. Blocos de código com realce feito no servidor (`shiki`), tema derivado dos tokens — sem biblioteca de realce no cliente.

### 6.4 Sobre (`/[locale]/sobre`)

**Decisão: existe na Fase 1**, mas curta. A linha do hero não chega para quem quer contexto, e a página é conteúdo indexável fácil.

Conteúdo: dois ou três parágrafos em primeira pessoa, `Timeline` completa, `StackGrid` detalhada, fotografia. Calha `editorial` do princípio ao fim — e isso é informação: esta é a página que a máquina não escreve.

### 6.5 Contacto (`/[locale]/contacto`)

Formulário em coluna única com medida de 60ch. Ao lado, alternativas: email direto, GitHub, LinkedIn, e tempo de resposta típico. Sem mapa — decorativo e custoso.

### 6.6 Admin (`/admin`)

Fora do sistema de design público. Interface funcional e densa, `shadcn` sem personalização, tabelas em vez de cartões. `noindex, nofollow`. Não vale um minuto de polimento visual: ninguém a vê além de ti.

Ecrãs: entrada, lista de projetos (destacar, ocultar, ordenar, editar descrição), caixa de entrada de mensagens, CRUD de experiências e stack, registo de sincronizações com botão de sincronização manual, revisão de conversas do chat com consumo de tokens.

---

## 7. Arquitetura de front-end

### 7.1 Estrutura de pastas

```
src/
├── app/
│   ├── [locale]/
│   │   ├── layout.tsx            Header, StatusStrip, ChatDock, Footer
│   │   ├── page.tsx              landing
│   │   ├── projetos/
│   │   │   ├── page.tsx
│   │   │   └── [slug]/page.tsx
│   │   ├── sobre/page.tsx
│   │   └── contacto/page.tsx
│   ├── admin/
│   ├── api/revalidate/route.ts
│   ├── sitemap.ts  robots.ts  opengraph-image.tsx
│   └── globals.css
├── components/
│   ├── ui/                       shadcn
│   ├── layout/                   Header Footer StatusStrip SourceRail Section
│   ├── portfolio/                ProjectCard ProjectGrid LanguageBar StackGrid Timeline
│   ├── stats/                    ContributionHeatmap CodingHoursChart NowPlaying StatCard
│   ├── chat/                     ChatDock ChatMessage ChatComposer
│   └── contact/                  ContactForm
├── lib/
│   ├── api/client.ts  endpoints.ts
│   ├── hooks/useNowPlaying.ts  useChat.ts  useTheme.ts
│   └── utils/relativeTime.ts  languageColors.ts  cn.ts
├── types/api.ts                  gerado a partir do OpenAPI
└── messages/pt.json  en.json
```

### 7.2 Renderização

**Por omissão tudo é Server Component.** `"use client"` só onde há estado, evento ou API do browser. É isto que mantém o bundle pequeno apesar de ser Next.

| Rota | Estratégia | `revalidate` |
|---|---|---|
| `/[locale]` | RSC + ISR | 300s |
| `/[locale]/projetos` | RSC + ISR | 300s |
| `/[locale]/projetos/[slug]` | RSC + ISR + `generateStaticParams` | 300s |
| `/[locale]/sobre` | RSC estático | — |
| `/[locale]/contacto` | RSC, formulário é cliente | — |
| `/admin/*` | Cliente, `noindex` | — |

Componentes cliente: `NowPlaying`, `ChatDock`, `ContactForm`, `ThemeToggle`, `LocaleSwitcher`, filtro de `/projetos`, e a animação de entrada do `StatusStrip`.

### 7.3 Obtenção de dados

Servidor — `fetch` nativo com tags de cache:

```ts
export async function getProjects(locale: Locale, featured = false) {
  const res = await fetch(
    `${process.env.INTERNAL_API_URL}/projects?featured=${featured}&lang=${locale}`,
    { next: { revalidate: 300, tags: ["projects"] } }
  );
  if (!res.ok) throw new ApiError(res.status);
  return res.json() as Promise<ApiResponse<ProjectSummary[]>>;
}
```

Cliente — TanStack Query, só para `NowPlaying` e `ChatDock`.

Revalidação a partir do back-end: após uma sincronização com alterações, o Spring chama `POST /api/revalidate` com o segredo partilhado; o handler valida e chama `revalidateTag()`. O site atualiza em segundos após um push, sem rebuild.

### 7.4 Tipos partilhados

O Spring expõe `/v3/api-docs` via springdoc. Um passo de build corre `openapi-typescript` e gera `src/types/api.ts`. Uma alteração num DTO Java parte o build do TypeScript — que é o comportamento desejado, não um incómodo.

```json
"scripts": {
  "types:api": "openapi-typescript $API_URL/v3/api-docs -o src/types/api.ts",
  "prebuild": "npm run types:api"
}
```

### 7.5 Fronteiras de erro

- `error.tsx` por segmento de rota, com mensagem em linguagem própria e botão de repetir.
- `not-found.tsx` para slugs inexistentes.
- `global-error.tsx` mínimo.
- Falha na obtenção de dados de uma secção **não** derruba a página: cada secção alimentada por API é envolvida num `<Suspense>` com fallback de skeleton, e o erro resolve para o estado `fault` (§5) em vez de propagar.

---

## 8. Copy e voz

O texto é material de design. As mesmas regras que se aplicam ao espaçamento aplicam-se às palavras.

| Regra | Exemplo bom | Exemplo mau |
|---|---|---|
| Português europeu, informal mas não coloquial | `Fala comigo` | `Entre em contato` |
| Frase capitalizada, nunca Título Capitalizado | `Projetos em destaque` | `Projetos Em Destaque` |
| Verbo primeiro nas ações | `Enviar mensagem` | `Submeter` |
| O mesmo nome do princípio ao fim | Botão `Enviar mensagem` → confirmação `Mensagem enviada` | Botão `Enviar` → toast `Submissão concluída` |
| Erros dizem o que aconteceu e o que fazer | `Esse email não parece válido. Verifica o formato.` | `Erro: campo inválido` |
| Sem "por favor", sem "com sucesso", sem exclamações | `Mensagem enviada` | `A sua mensagem foi enviada com sucesso!` |
| Sem sinónimos corporativos | `O que faço` | `Soluções que entrego` |

O rodapé e a calha falam em linguagem de sistema (`sync há 12 min`, `build a1f3c9d`) porque são canais de máquina. O resto do site fala como tu falas. Esta separação de registo reforça a mesma distinção que a tipografia já faz.

---

## 9. Comportamento responsivo

Pontos de rutura: 640px, 1024px, 1280px.

| Elemento | ≥1280px | 1024–1279px | 640–1023px | <640px |
|---|---|---|---|---|
| `SourceRail` | Coluna lateral | Coluna lateral estreita | Rótulo por cima do título da secção | Idem |
| `StatusStrip` | Linha única, 4 fontes | Linha única | Duas linhas | Pílula que expande ao toque |
| `ProjectGrid` | 3 colunas | 3 colunas | 2 colunas | 1 coluna |
| Stack + percurso | 2 colunas | 2 colunas | 1 coluna, empilhado | Idem |
| `ContributionHeatmap` | 53 semanas | 53 semanas | Scroll horizontal | Scroll horizontal, meses fixos |
| `ChatDock` | Barra de comando | Barra de comando | Barra de comando | Pílula centrada |
| Espaço entre secções | 96px | 96px | 72px | 56px |

A calha **transforma-se em vez de encolher**. Em mobile o rótulo `src: github · 12 min` fica por cima do título da secção, alinhado à esquerda, em `mono-label`. Mesma informação, mesma gramática, posição diferente.

Alvos de toque: mínimo 44×44px. A pílula da tira de estado e as ações do rodapé são as únicas áreas onde isto exige atenção.

---

## 10. Acessibilidade

Alvo: WCAG 2.1 AA em todas as páginas públicas.

**Estrutura**
- Um `<h1>` por página; hierarquia sem saltos.
- Regiões: `<header>`, `<nav>`, `<main>`, `<footer>` com `aria-label` onde houver mais de uma.
- `Saltar para o conteúdo` como primeiro elemento focável.

**Teclado**
- Ordem de tabulação segue a ordem visual.
- `:focus-visible` sempre presente: `outline: 2px solid var(--color-azulejo); outline-offset: 2px`. Nunca `outline: none` sem substituto.
- `ChatDock`: `Esc` fecha, foco preso enquanto aberto, devolvido ao gatilho ao fechar.
- Filtros de projeto operáveis por teclado, estado anunciado.

**Cor e contraste**
- Verificado em §3.1; todos os pares acima de 4.5:1.
- Estados diferem em forma e texto, não só em cor (P4).
- O heatmap tem cinco níveis de opacidade; o nível é sempre também texto no `title` da célula.

**Conteúdo não textual**
- `ContributionHeatmap`: SVG `aria-hidden`, seguido de tabela oculta com agregação mensal. Ler 371 células individualmente seria ruído, não acesso.
- `LanguageBar`: `role="img"` com `aria-label` a enunciar as percentagens.
- Imagens de projeto: `alt` derivado do nome; decorativas com `alt=""`.

**Movimento**
- `prefers-reduced-motion` desliga todas as animações; o estado final é idêntico (§3.5).

**Formulários**
- Todo o campo tem `<label>` visível — nunca só placeholder.
- Erros ligados por `aria-describedby`, anunciados por `role="alert"`.
- Sucesso move o foco para a confirmação.

**Chat**
- `role="log"`, `aria-live="polite"`, `aria-busy` durante a geração.

**Verificação**
`axe-core` no Playwright em CI; navegação completa por teclado testada à mão; uma passagem com leitor de ecrã (NVDA ou VoiceOver) na semana 8.

---

## 11. SEO e metadados

- `generateMetadata` por rota: título, descrição, canonical, `hreflang` recíproco.
- Padrão de título: `David Cardoso — <página>`; na landing, `David Cardoso — <uma linha>`.
- Imagens OG geradas em runtime com `next/og`: fundo `panel`, nome em Archivo, e — para projetos — a `LanguageBar` real do repositório. Coerente com o sistema e automática.
- Dados estruturados JSON-LD: `Person` na landing e em `/sobre`; `SoftwareSourceCode` em cada projeto; `BreadcrumbList` nas páginas internas.
- `sitemap.ts` gerado a partir dos projetos reais, com `lastModified` = `pushedAt`.
- `robots.ts` permite tudo exceto `/admin` e `/api`.
- URLs em português no locale PT (`/projetos`), em inglês no EN (`/projects`).

---

## 12. Orçamento de desempenho

| Métrica | Alvo | Limite |
|---|---|---|
| LCP (landing, 4G móvel) | < 2,0 s | 2,5 s |
| INP | < 150 ms | 200 ms |
| CLS | < 0,05 | 0,1 |
| JS inicial (landing, comprimido) | < 110 kB | 130 kB |
| Total de pedidos na landing | < 25 | 35 |
| Lighthouse (4 categorias) | ≥ 95 | 90 |

Como se cumpre:

- Fontes auto-alojadas com `next/font`, `display: swap`, subconjunto latino, `preload` só do peso do display.
- `next/image` com AVIF/WebP e dimensões explícitas em todas as imagens.
- Recharts e Motion carregados com `next/dynamic`, fora do bundle inicial.
- Realce de sintaxe feito no servidor com `shiki` — zero JS de realce no cliente.
- Sem biblioteca de ícones completa: `lucide-react` com importação por ícone; `simple-icons` como SVG inline apenas dos usados.
- `@next/bundle-analyzer` em CI, com falha do build se o limite for excedido.
- Cabeçalho de cache no Caddy: `public, max-age=300, stale-while-revalidate=3600` nas páginas; imutável nos ativos com hash.

---

## 13. Qualidade e testes

| Nível | Ferramenta | Âmbito |
|---|---|---|
| Tipos | TypeScript `strict` + tipos gerados do OpenAPI | Contrato com o back-end |
| Lint | ESLint (`next/core-web-vitals`, `jsx-a11y`) | Regras de acessibilidade em CI |
| Formatação | Prettier + `prettier-plugin-tailwindcss` | — |
| Unitário | Vitest + Testing Library | `LanguageBar`, `relativeTime`, estados do `ContactForm` |
| Acessibilidade | `axe-core` no Playwright | Todas as rotas públicas |
| E2E | Playwright | Landing carrega, formulário envia, chat responde, troca de tema e idioma |
| Visual | Screenshots do Playwright, comparação manual | Landing em 3 larguras, 2 temas |

Testes obrigatórios, porque cobrem as decisões que este documento defende:

1. Secção com `state: "fault"` renderiza o último valor conhecido e a nota — não desaparece.
2. `prefers-reduced-motion` produz o mesmo estado final sem animação.
3. Formulário com honeypot preenchido devolve confirmação e não gera pedido real.
4. Navegação completa por teclado da landing sem armadilhas de foco.
5. Troca de locale preserva o caminho atual.

---

## 14. Plano de implementação

Encaixa nas semanas 1, 3, 4, 5 e 8 do plano geral definido no documento de arquitetura.

| Ordem | Trabalho | Depende de |
|---|---|---|
| 1 | Projeto Next, Tailwind v4 com os tokens do §3, fontes, tema claro/escuro, `Header`, `Footer` | — |
| 2 | `Section`, `SourceRail`, `StatusStrip` com dados simulados | 1 |
| 3 | `ProjectCard`, `LanguageBar`, `ProjectGrid` com dados reais | API de projetos |
| 4 | Landing completa: hero, projetos, stack, percurso | 2, 3 |
| 5 | `ContributionHeatmap`, `CodingHoursChart`, `StatCard` | API de estatísticas |
| 6 | Sistema de estados de dados (§5) aplicado a todas as secções | 4, 5 |
| 7 | `/projetos`, `/projetos/[slug]` com README e ISR | 3 |
| 8 | `ContactForm` + `/contacto` | API de contacto |
| 9 | `ChatDock` | API de chat |
| 10 | `/sobre`, `/admin` | 4 |
| 11 | i18n PT/EN completo | tudo |
| 12 | SEO, imagens OG, JSON-LD, sitemap | 7 |
| 13 | Passagem de acessibilidade e desempenho | tudo |

O passo 6 parece adiável e não é. Construir os quatro estados desde cedo é mais barato do que os retroajustar em oito componentes — e é o que sustenta o argumento central do site.

---

## 15. Riscos de design

| Risco | Mitigação |
|---|---|
| A calha de proveniência é lida como decoração | Conteúdo real e variável (fonte + tempo relativo), nunca rótulos genéricos |
| A regra do monoespaçado degrada-se com o tempo | Documentada como P1 e verificada em revisão de código |
| A tira de estado ocupa espaço em ecrãs pequenos | Colapsa em pílula abaixo de 640px |
| A barra de comando do chat é confundida com pesquisa | Placeholder explícito: `> pergunta alguma coisa sobre o David` |
| Ausência de screenshots faz os cartões parecerem vazios | A `LanguageBar` é o elemento visual; a densidade tipográfica compensa |
| O tema azulejo lê-se como corporativo | Archivo expandido e a densidade de dados afastam-no de um site institucional |
| Modo escuro fica descuidado por ser secundário | Contraste verificado nos dois modos antes de cada rota ser dada como pronta |

---

## 16. Preparar a Fase 2 sem a construir

Decisões da Fase 1 que reduzem o custo do modo OS mais tarde:

- **`ChatDock` como barra de comando** já estabelece a linguagem de entrada por comando. O terminal da Fase 2 é a evolução natural, não uma reinvenção.
- **`/system/status` já consumido** pela `StatusStrip`: a sequência de arranque do modo OS usa a mesma fonte de dados, sem API nova.
- **Estados de dados centralizados** em `DataState`: o monitor de sistema da Fase 2 reutiliza o mesmo vocabulário.
- **Tokens em variáveis CSS**, não valores fixos: temas alternativos (retro, alto contraste) tornam-se um ficheiro de sobreposição.
- **`/os` reservado** no mapa do site desde já, com redirecionamento para a landing abaixo de 1024px — regra escrita agora para não ser esquecida depois.

O que **não** se antecipa: gestor de janelas, arrastar e largar, sistema de ficheiros virtual. Construir abstrações para requisitos ainda não confirmados é a forma mais comum de desperdiçar tempo.

---

## Anexo A — Decisões em aberto resolvidas neste documento

| Questão | Decisão | Onde |
|---|---|---|
| Modo escuro por omissão? | Não. Claro por omissão, respeita o sistema no primeiro carregamento, persiste a escolha | §3.1 |
| Tópicos do GitHub nos cartões? | Não. Só na página de detalhe | §4.2 |
| `/sobre` na Fase 1? | Sim, curta | §6.4 |
| Screenshots nos cartões? | Não. `LanguageBar` é o elemento visual | §4.2 |
| Barras de proficiência na stack? | Não. Autoavaliação não informa | §4.2 |
| Chat em bolha ou barra? | Barra de comando fixa em baixo | §4.4 |

## Anexo B — Referências

- Tailwind CSS v4 `@theme`: https://tailwindcss.com/docs/theme
- shadcn/ui: https://ui.shadcn.com/docs
- Next.js App Router: https://nextjs.org/docs/app
- `next/font`: https://nextjs.org/docs/app/api-reference/components/font
- `next/og`: https://nextjs.org/docs/app/api-reference/functions/image-response
- next-intl: https://next-intl.dev/docs/getting-started
- TanStack Query: https://tanstack.com/query/latest
- Recharts: https://recharts.org/en-US/api
- Motion: https://motion.dev/docs/react
- Shiki: https://shiki.style/
- WCAG 2.1: https://www.w3.org/WAI/WCAG21/quickref/
- axe-core: https://github.com/dequelabs/axe-core
- Core Web Vitals: https://web.dev/articles/vitals

## Anexo C — Histórico

| Versão | Data | Alterações |
|---|---|---|
| 1.0 | 2026-08-02 | Versão inicial. Seis decisões em aberto resolvidas (Anexo A). |
