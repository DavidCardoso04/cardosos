# Bloco de identidade da `/sobre` — plano de implementação

> **Para quem executa:** as tarefas fazem-se por ordem, uma de cada vez, com um commit por
> tarefa. Os passos usam `- [ ]` para marcar progresso.

**Objetivo:** dar à página `/[locale]/sobre` um retrato e uma ficha de factos, para deixar
de repetir os três parágrafos que a capa já mostra.

**Arquitetura:** dois componentes novos (`Portrait`, `QuickFacts`) montados num bloco de
duas colunas entre o `PageHeader` e os parágrafos. As três linhas editoriais da ficha vêm do
dicionário i18n; as duas últimas ("agora" e "formação") derivam de `getExperience()`,
filtrando as entradas com `current: true`. A página é que faz as chamadas à API — os
componentes recebem tudo por props, como já acontece com a stack.

**Stack:** Next 16 (App Router), React 19, Tailwind v4 com tokens em `globals.css`, `sharp`
(já presente em `frontend/node_modules`) para o recorte da fotografia.

**Especificação:** `docs/superpowers/specs/2026-08-27-sobre-bloco-identidade-design.md`

## Progresso

- [x] Tarefa 1 — recorte da fotografia · `e2612ba`
- [x] Tarefa 2 — chaves i18n e `QuickFacts` · `4b81fc9`
- [x] Tarefa 3 — `Portrait` e montagem na página · `88e9584`
- [x] Tarefa 4 — retrato no JSON-LD e verificação final · `0786e9a`

## Restrições globais

- **Nenhum texto literal nos componentes.** Todas as cadeias visíveis vivem em
  `DICTIONARY.pt` e `DICTIONARY.en`. O site tem `/pt` e `/en` com URL próprio.
- **Nada de dados biográficos inventados.** Onde falta informação, a linha não se renderiza.
- **A distinção `missing` vs `unreachable` respeita-se** (P2 do Documento de Design): API em
  baixo mostra `SourceUnavailable`; ausência de dados esconde a linha.
- **Valores editoriais fixados pelo David a 2026-08-27:** base `Lisboa, Portugal`;
  disponibilidade `Aberto a conversas e propostas`; línguas `Português nativo · Inglês C1`.
- **O email não aparece em texto na página**, em nenhuma forma.
- O front-end não tem testes automáticos. A verificação é `npx tsc --noEmit`, `npm run build`
  e o browser — sempre nas duas línguas.

## Ficheiros

| Ficheiro | Responsabilidade |
|---|---|
| `frontend/public/david-cardoso.jpg` | retrato recortado a 4:5, servido pelo `next/image` |
| `frontend/src/components/about/Portrait.tsx` | imagem, moldura e legenda |
| `frontend/src/components/about/QuickFacts.tsx` | ficha: rail, linhas editoriais e linhas da base de dados |
| `frontend/src/components/about/AboutDetail.tsx` | monta o bloco de duas colunas |
| `frontend/src/app/(site)/[locale]/sobre/page.tsx` | pede stack e experiência à API |
| `frontend/src/lib/i18n/dictionary.ts` | chaves `about.facts.*` nas duas línguas |
| `frontend/src/components/seo/StructuredData.tsx` | `image` no `Person` |

---

### Tarefa 1: Recorte da fotografia

**Ficheiros:**
- Criar: `frontend/public/david-cardoso.jpg`
- Apagar: `foto.jpeg` (raiz do repositório)

**Interfaces:**
- Produz: `frontend/public/david-cardoso.jpg`, 880×1100 (4:5), importado estaticamente na Tarefa 3.

- [ ] **Passo 1: Guardar o original fora do repositório**

O recorte é irreversível. A cópia fica um nível acima, fora da árvore do git:

```bash
cp foto.jpeg ../foto-original-2048.jpeg && ls -la ../foto-original-2048.jpeg
```

- [ ] **Passo 2: Recortar com o `sharp`**

O `sharp` só resolve a partir de `frontend/node_modules`, por isso o comando corre com o
`frontend` como diretório de trabalho. A janela `left:340, top:340, 880×1100` apanha do
peito para cima e centra o tronco:

```bash
cd frontend && node -e "require('sharp')('../foto.jpeg').extract({left:340,top:340,width:880,height:1100}).jpeg({quality:82,mozjpeg:true}).toFile('public/david-cardoso.jpg').then(i=>console.log(i.width+'x'+i.height, i.size+' bytes'))"
```

Esperado: `880x1100` e um ficheiro na ordem das dezenas de KB.

- [ ] **Passo 3: Confirmar o enquadramento a olho**

Abrir `frontend/public/david-cardoso.jpg` e verificar três coisas: a cabeça não está cortada
em cima, o rosto está acima do centro, e as mãos ou o colo fecham a imagem em baixo. Se o
enquadramento estiver mau, repetir o Passo 2 com outro `top`/`left` — não seguir em frente
com um recorte que corta a testa.

- [ ] **Passo 4: Apagar o original da raiz**

```bash
rm foto.jpeg && git status --short
```

O `foto.jpeg` nunca esteve no git (estava como `??`), portanto não há nada a remover do
índice. A cópia de segurança continua em `../foto-original-2048.jpeg`.

- [ ] **Passo 5: Commit**

```bash
git add frontend/public/david-cardoso.jpg
git commit -m "feat: retrato recortado a 4:5 para a pagina /sobre"
```

---

### Tarefa 2: Chaves i18n e componente `QuickFacts`

**Ficheiros:**
- Modificar: `frontend/src/lib/i18n/dictionary.ts` (blocos `pt.about` e `en.about`)
- Criar: `frontend/src/components/about/QuickFacts.tsx`

**Interfaces:**
- Consome: `Experience` de `@/lib/api/types`, `SourceRail`, `SourceUnavailable`, `useLocale`.
- Produz: `<QuickFacts experience={Experience[]} unavailable?={boolean} />`, usado na Tarefa 3.
- Produz: `t.about.facts.{rail,caption,alt,base,baseValue,availability,availabilityValue,languages,languagesValue,now,education}`.

- [ ] **Passo 1: Acrescentar as chaves em português**

Dentro de `DICTIONARY.pt.about`, a seguir a `p3`:

```ts
      facts: {
        rail: "fonte · editorial + base de dados",
        caption: "david cardoso · lisboa",
        alt: "Retrato de David Cardoso",
        base: "base",
        baseValue: "Lisboa, Portugal",
        availability: "disponibilidade",
        availabilityValue: "Aberto a conversas e propostas",
        languages: "línguas",
        languagesValue: "Português nativo · Inglês C1",
        now: "agora",
        education: "formação",
      },
```

- [ ] **Passo 2: Acrescentar as chaves em inglês**

Dentro de `DICTIONARY.en.about`, a seguir a `p3`:

```ts
      facts: {
        rail: "source · editorial + database",
        caption: "david cardoso · lisbon",
        alt: "Portrait of David Cardoso",
        base: "based in",
        baseValue: "Lisbon, Portugal",
        availability: "availability",
        availabilityValue: "Open to conversations and offers",
        languages: "languages",
        languagesValue: "Portuguese native · English C1",
        now: "now",
        education: "education",
      },
```

Nota: os valores de "agora" e "formação" vêm da base de dados e só existem em português —
como já acontece na secção de experiência. Traduzir cargos na interface seria inventar.

- [ ] **Passo 3: Escrever o `QuickFacts`**

Criar `frontend/src/components/about/QuickFacts.tsx`:

```tsx
"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { SourceRail } from "@/components/layout/SourceRail";
import { SourceUnavailable } from "@/components/layout/SourceUnavailable";
import type { Experience } from "@/lib/api/types";

/**
 * Ficha de factos da página "Sobre". As três primeiras linhas são editoriais e vivem no
 * dicionário; as duas últimas vêm da base de dados, para que mudar de emprego não obrigue
 * a editar o site.
 */

/** A entrada atual mais recente que passa no filtro. null quando não há nenhuma. */
function atual(lista: Experience[], filtro: (e: Experience) => boolean): Experience | null {
  const candidatas = lista.filter((e) => e.current && filtro(e));
  if (candidatas.length === 0) return null;
  return candidatas.reduce((a, b) => (a.startDate >= b.startDate ? a : b));
}

function Linha({ label, valor }: { label: string; valor: string }) {
  return (
    <div className="flex flex-col gap-1 border-t border-hairline py-3.5 sm:flex-row sm:items-baseline sm:gap-6">
      <dt className="font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint sm:w-[128px] sm:shrink-0">
        {label}
      </dt>
      <dd className="font-body text-[15px] text-ink">{valor}</dd>
    </div>
  );
}

export function QuickFacts({
  experience,
  unavailable = false,
}: {
  experience: Experience[];
  unavailable?: boolean;
}) {
  const { t } = useLocale();
  const trabalho = atual(experience, (e) => e.professional);
  const formacao = atual(experience, (e) => e.kind === "EDUCATION");

  const editoriais: ReadonlyArray<readonly [string, string]> = [
    [t.about.facts.base, t.about.facts.baseValue],
    [t.about.facts.availability, t.about.facts.availabilityValue],
    [t.about.facts.languages, t.about.facts.languagesValue],
  ];

  return (
    <div>
      <SourceRail label={t.about.facts.rail} />

      <dl className="mt-5 flex flex-col">
        {editoriais.map(([label, valor]) => (
          <Linha key={label} label={label} valor={valor} />
        ))}

        {/* A API em baixo não pode apagar as linhas editoriais: essas são verdade sem
            back-end nenhum. Só as duas linhas que vêm da base de dados é que cedem o
            lugar ao aviso. */}
        {unavailable ? (
          <div className="border-t border-hairline py-3.5">
            <SourceUnavailable source="api" />
          </div>
        ) : (
          <>
            {trabalho && (
              <Linha label={t.about.facts.now} valor={`${trabalho.role} — ${trabalho.organization}`} />
            )}
            {formacao && (
              <Linha label={t.about.facts.education} valor={`${formacao.role} — ${formacao.organization}`} />
            )}
          </>
        )}
      </dl>
    </div>
  );
}
```

- [ ] **Passo 4: Verificar os tipos**

```bash
cd frontend && npx tsc --noEmit
```

Esperado: sem saída. O `QuickFacts` ainda não tem consumidor — nesta fase basta compilar.

- [ ] **Passo 5: Commit**

```bash
git add frontend/src/lib/i18n/dictionary.ts frontend/src/components/about/QuickFacts.tsx
git commit -m "feat: ficha de factos da pagina /sobre, com as linhas atuais lidas da base de dados"
```

---

### Tarefa 3: `Portrait` e montagem na página

**Ficheiros:**
- Criar: `frontend/src/components/about/Portrait.tsx`
- Modificar: `frontend/src/components/about/AboutDetail.tsx`
- Modificar: `frontend/src/app/(site)/[locale]/sobre/page.tsx`

**Interfaces:**
- Consome: `frontend/public/david-cardoso.jpg` (Tarefa 1), `QuickFacts` (Tarefa 2).
- Produz: `<Portrait />`; `AboutDetail` passa a aceitar `experience: Experience[]` e
  `experienceUnavailable?: boolean`.

- [ ] **Passo 1: Escrever o `Portrait`**

Criar `frontend/src/components/about/Portrait.tsx`:

```tsx
"use client";

import Image from "next/image";
import retrato from "../../../public/david-cardoso.jpg";
import { useLocale } from "@/lib/i18n/LocaleProvider";

/**
 * Import estático de propósito: o Next passa a saber as dimensões reais e gera o desfoque
 * de carregamento, portanto o espaço fica reservado e a página não salta.
 */
export function Portrait() {
  const { t } = useLocale();

  return (
    <figure className="m-0">
      <Image
        src={retrato}
        alt={t.about.facts.alt}
        sizes="(min-width: 900px) 360px, 100vw"
        placeholder="blur"
        // Está acima da dobra e é o maior elemento da página — em `lazy` o retrato só
        // começava a carregar depois de o browser o descobrir no corpo.
        loading="eager"
        className="w-full rounded-card border border-hairline object-cover"
      />
      <figcaption className="mt-3 font-mono text-mono-label uppercase tracking-[0.13em] text-ink-faint">
        {t.about.facts.caption}
      </figcaption>
    </figure>
  );
}
```

- [ ] **Passo 2: Montar o bloco no `AboutDetail`**

Em `frontend/src/components/about/AboutDetail.tsx`, acrescentar aos imports:

```tsx
import { Portrait } from "@/components/about/Portrait";
import { QuickFacts } from "@/components/about/QuickFacts";
import type { Experience, TechStack } from "@/lib/api/types";
```

(a linha `import type { TechStack }` existente é substituída por esta.)

Alargar as props:

```tsx
export function AboutDetail({
  stack,
  unavailable = false,
  experience,
  experienceUnavailable = false,
}: {
  stack: TechStack[];
  unavailable?: boolean;
  experience: Experience[];
  experienceUnavailable?: boolean;
}) {
```

E inserir o bloco logo a seguir ao `<PageHeader ... />`, antes da `div` dos parágrafos:

```tsx
      <div className="mb-12 grid items-start gap-9 min-[900px]:grid-cols-[360px_1fr]">
        <div className="max-w-[320px] min-[900px]:max-w-none">
          <Portrait />
        </div>
        <QuickFacts experience={experience} unavailable={experienceUnavailable} />
      </div>
```

- [ ] **Passo 3: Pedir a experiência na página**

Substituir o corpo de `frontend/src/app/(site)/[locale]/sobre/page.tsx`:

```tsx
import { getExperience, getStack, isUnreachable } from "@/lib/api/client";
import { AboutDetail } from "@/components/about/AboutDetail";

export const metadata = { title: "Sobre — David Cardoso" };

export default async function AboutPage() {
  // Em paralelo: são duas leituras independentes e não vale a pena somar latências.
  const [stackResult, experienceResult] = await Promise.all([getStack(), getExperience()]);

  return (
    <AboutDetail
      stack={stackResult.ok ? stackResult.data : []}
      unavailable={isUnreachable(stackResult)}
      experience={experienceResult.ok ? experienceResult.data : []}
      experienceUnavailable={isUnreachable(experienceResult)}
    />
  );
}
```

- [ ] **Passo 4: Tipos e build**

```bash
cd frontend && npx tsc --noEmit && npm run build
```

Esperado: `tsc` sem saída; o build termina com `/pt/sobre` e `/en/sobre` na lista de rotas
pré-renderizadas.

- [ ] **Passo 5: Ver no browser, nas duas línguas**

Com o back-end de pé (`docker compose up -d backend`) e o `npm run dev --prefix frontend` a
correr, abrir `http://localhost:3000/pt/sobre` e `http://localhost:3000/en/sobre`.

Confirmar: o retrato aparece com moldura e legenda; a ficha tem cinco linhas; as linhas
"agora" e "formação" batem certo com o que está na base de dados (`Haitong Bank` e
`Universidade Atlântica`); a consola não tem erros.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/components/about frontend/src/app/"(site)"/"[locale]"/sobre/page.tsx
git commit -m "feat: bloco de identidade na pagina /sobre"
```

---

### Tarefa 4: Retrato no JSON-LD e verificação final

**Ficheiros:**
- Modificar: `frontend/src/components/seo/StructuredData.tsx`
- Modificar: `docs/ESTADO.md`, `docs/PENDENTES.md`

**Interfaces:**
- Consome: `frontend/public/david-cardoso.jpg` (Tarefa 1), servido em `${SITE_URL}/david-cardoso.jpg`.

- [ ] **Passo 1: Acrescentar o `image` ao `Person`**

Em `frontend/src/components/seo/StructuredData.tsx`, dentro do objeto `dados`, a seguir a `url`:

```ts
    image: `${SITE_URL}/david-cardoso.jpg`,
```

- [ ] **Passo 2: Verificar o estado degradado**

O Next 16 guarda os dados em `.next/dev/cache`; sem apagar essa pasta o site continua a
servir o que leu antes e a verificação não prova nada.

```bash
docker compose stop backend
rm -rf frontend/.next/dev/cache
```

**Apagar a pasta não chega com o servidor de desenvolvimento já a correr** — apurado a
2026-08-27: o processo mantém a cache em memória e continua a servir as linhas antigas. Ou
se reinicia o `npm run dev`, ou se força a invalidação pela rota que o projeto já tem:

```bash
SEC=$(grep '^REVALIDATE_SECRET=' frontend/.env.local | cut -d= -f2-)
curl -s -X POST -H "x-revalidate-secret: $SEC" http://localhost:3000/api/revalidate
```

Recarregar `http://localhost:3000/pt/sobre`. Esperado: o retrato e as três linhas editoriais
continuam; as linhas "agora" e "formação" dão lugar a `○ api indisponível · o site não
conseguiu ler esta secção`.

Voltar a ligar e confirmar que as cinco linhas regressam:

```bash
docker compose start backend
```

- [ ] **Passo 3: Verificar a largura de 375px**

Com o browser em 375×812, confirmar que o bloco empilha (retrato em cima, ficha em baixo),
que o retrato não passa de 320px de largura, e que a página não desliza na horizontal.

- [ ] **Passo 4: Lint e build finais**

```bash
cd frontend && npm run lint; npx tsc --noEmit && npm run build
```

Esperado: os **três** erros de `react-hooks/set-state-in-effect` em `AdminPanel.tsx` e
`MessagesPanel.tsx` que já existiam, e mais nenhum. `tsc` e o build limpos.

- [ ] **Passo 5: Atualizar a documentação**

Em `docs/ESTADO.md`, na tabela "O que está feito", acrescentar a linha:

```markdown
| Página `/sobre` | Retrato e ficha de factos; "agora" e "formação" lidos da base de dados |
```

Em `docs/PENDENTES.md`, na Parte 2, registar que a fotografia prevista no §6.4 do Documento
de Design deixou de estar em falta, e que percurso e Timeline continuam de fora dessa página
por decisão de 2026-08-27.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/components/seo/StructuredData.tsx docs/ESTADO.md docs/PENDENTES.md
git commit -m "feat: retrato no JSON-LD e registo do estado da pagina /sobre"
```

---

## Desvios ao Documento Técnico e ao Documento de Design

- **§6.4 pede `Timeline` completa nesta página.** Não entra: o percurso já tem página
  própria (`/experiencia`) e repetir a Timeline seria a mesma falha que este trabalho vem
  corrigir. Decisão do David a 2026-08-27.
- **§6.5 tem o email como alternativa de contacto.** Na `/sobre` não aparece email nenhum:
  em texto simples é recolhido por robôs de spam. Quem quiser falar usa o formulário.
- **Sem testes automáticos.** O front-end não tem nenhum, e montar essa stack por causa de
  dois componentes de apresentação seria trabalho maior do que a funcionalidade. A
  verificação é a dos passos acima: tipos, build, browser nas duas línguas, estado degradado
  e 375px.
