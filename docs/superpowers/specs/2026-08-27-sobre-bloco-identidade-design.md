# `/sobre` — bloco de identidade (retrato + ficha rápida)

Especificação escrita a **2026-08-27**. Alvo: a página `/[locale]/sobre`. Não toca na
secção "Sobre" da capa.

## Porquê

A página `/sobre` tem hoje três coisas: o cabeçalho, três parágrafos e a grelha de stack.
Os três parágrafos são as mesmas chaves `t.about.p1..p3` que a capa já renderiza
(`AboutSection.tsx:17-19` e `AboutDetail.tsx:26-28`), portanto quem clica em "Ver mais
sobre mim" recebe texto que já leu. A página não acrescenta nada — falta-lhe o que só ela
pode ter.

O §6.4 do Documento de Design já previa fotografia nesta página. Nunca foi feita, e não
ficou registada como dívida.

**Fora de âmbito, por decisão do David (2026-08-27):** percurso e Timeline não entram — já
vivem em `/experiencia`. O email não aparece em texto na página: robôs de spam recolhem-no.
Quem quiser falar usa o formulário.

## O que se constrói

Um bloco novo entre o `PageHeader` e os parágrafos, com duas metades: um retrato e uma
ficha de factos.

### Layout

Acima de 900px de largura, duas colunas: retrato à esquerda com ~360px, ficha à direita a
ocupar o resto. Abaixo de 900px empilha — retrato primeiro, limitado a 320px de largura,
ficha por baixo.

A ordem no DOM é a mesma nos dois casos (retrato, depois ficha), portanto não há divergência
entre ordem visual e ordem de leitura por teclado ou leitor de ecrã.

### Retrato

O ficheiro de origem é `foto.jpeg`, hoje na raiz do repositório e fora do git: 2048×2048,
369 KB, corpo inteiro num miradouro sobre a costa. O rosto ocupa cerca de um oitavo da
altura — servido inteiro num cartão de 360px, o rosto fica com ~45px e não se reconhece
ninguém.

**Recorte 4:5 do peito para cima**, aproximadamente 930×1160 do original, gravado em
`frontend/public/david-cardoso.jpg` com qualidade 82. O rosto passa a ter ~150px no cartão,
nítido em ecrãs de densidade dupla. O `foto.jpeg` da raiz é apagado depois do recorte —
nunca chega a ser commitado.

Renderizado com `next/image` a partir de **import estático** do ficheiro em `public/`: o
import dá as dimensões reais e o `placeholder="blur"` automático, o que reserva o espaço e
evita salto de layout enquanto carrega. `sizes="(min-width: 900px) 360px, 100vw"`.

O `alt` descreve a pessoa, não a decoração: `"David Cardoso"` em PT e EN — o nome é a
informação, e o resto da imagem é ambiente.

Moldura com o mesmo `border-hairline` e o mesmo raio dos outros cartões do site. Por baixo,
legenda em `font-mono`, minúsculas, na cor `ink-faint`: `david cardoso · lisboa`.

### Ficha rápida

Componente novo, `QuickFacts`. Lista de pares rótulo/valor: rótulo em `font-mono`,
maiúsculas, `tracking` largo, `ink-faint`; valor em `font-body`, `ink`.

| Rótulo (PT) | Rótulo (EN) | Valor | Fonte |
|---|---|---|---|
| base | based in | Lisboa, Portugal | editorial (dicionário) |
| disponibilidade | availability | Aberto a conversas e propostas / Open to conversations and offers | editorial |
| línguas | languages | Português nativo · Inglês C1 / Portuguese native · English C1 | editorial |
| agora | now | `role` — `organization` da experiência profissional atual | base de dados |
| formação | education | `role` — `organization` da formação atual | base de dados |

As duas últimas linhas derivam de `getExperience()`:

- **agora** — a entrada com `current: true` e `professional: true`. Se houver mais do que
  uma, ganha a de `startDate` mais recente.
- **formação** — a entrada com `current: true` e `kind === "EDUCATION"`. Mesma regra de
  desempate.

Assim o David muda de emprego, atualiza a base de dados, e a página muda sozinha — que é a
promessa do site inteiro.

Por cima da ficha, um `SourceRail` com `fonte · editorial + base de dados`, no mesmo padrão
das outras secções.

### Quando a API não responde

O `getExperience()` já devolve `ApiResult`, que distingue "não há nada" de "não deu para
saber" (correção 3.1 do `PENDENTES.md`). O bloco respeita essa distinção:

- **`unreachable`** — as linhas "agora" e "formação" são substituídas por um
  `SourceUnavailable`. As três linhas editoriais continuam a aparecer: são verdade
  independentemente do back-end.
- **`missing` ou lista sem entradas atuais** — as duas linhas simplesmente não se
  renderizam. Não se mostra rótulo com valor vazio, e não se afirma "sem experiência".

O retrato e as três linhas editoriais nunca dependem da API.

### Internacionalização

Chaves novas em `DICTIONARY.pt.about.facts` e `DICTIONARY.en.about.facts`: `rail`,
`caption`, `alt`, e os cinco pares `label`/valor editorial. Nada de texto literal nos
componentes — o site tem `/pt` e `/en` com URL próprio desde a Semana 8.

### SEO

O `StructuredData` ganha `image: ${SITE_URL}/david-cardoso.jpg` no objeto `Person`. Uma
linha, e passa a haver retrato associado à pessoa nos resultados de pesquisa.

## Ficheiros

| Ficheiro | O que acontece |
|---|---|
| `frontend/public/david-cardoso.jpg` | novo — recorte 4:5 |
| `foto.jpeg` (raiz) | apagado depois do recorte |
| `frontend/src/components/about/Portrait.tsx` | novo — retrato e legenda |
| `frontend/src/components/about/QuickFacts.tsx` | novo — ficha, incluindo a leitura das entradas atuais |
| `frontend/src/components/about/AboutDetail.tsx` | recebe `experience` e `experienceUnavailable`, renderiza o bloco novo |
| `frontend/src/app/(site)/[locale]/sobre/page.tsx` | passa a pedir também `getExperience()` |
| `frontend/src/lib/i18n/dictionary.ts` | chaves `about.facts.*` nas duas línguas |
| `frontend/src/components/seo/StructuredData.tsx` | `image` no `Person` |

O `QuickFacts` recebe a lista de experiências já resolvida por props e devolve as linhas —
não vai ele próprio à API. Quem faz a chamada é a página, como já acontece com a stack.

## Verificação

O front-end não tem um único teste automático (verificado: zero ficheiros `*.test.*` em
`frontend/`). Esta alteração não é a altura de montar essa stack — seria trabalho maior do
que a funcionalidade. A verificação é manual e explícita:

1. `npx tsc --noEmit` limpo.
2. `npm run lint` sem erros **novos**. Nota: já existem três erros de
   `react-hooks/set-state-in-effect` em `AdminPanel.tsx` e `MessagesPanel.tsx`, alheios a
   este trabalho.
3. `npm run build` passa e `/pt/sobre` e `/en/sobre` continuam pré-renderizadas.
4. No browser, com o back-end ligado: `/pt/sobre` e `/en/sobre` mostram retrato, legenda e
   as cinco linhas, com "agora" e "formação" a baterem certo com a base de dados.
5. Com o back-end parado (`docker compose stop backend`) e `.next/dev/cache` apagado — sem
   isso o Next serve os dados antigos e a verificação não prova nada: as duas linhas da base
   de dados dão lugar ao `SourceUnavailable` e as três editoriais mantêm-se.
6. Largura de 375px: o bloco empilha, a foto não passa de 320px, e nada obriga a página a
   deslizar na horizontal.
7. Contraste da legenda em `ink-faint` sobre `panel` — o Documento de Design mede 4.6:1,
   acima de AA. Confirmar que a legenda não usa um tom mais claro do que esse.

## Riscos

- **O recorte é irreversível se o original desaparecer.** O recorte faz-se a partir do
  `foto.jpeg` e o original é apagado a seguir. Guardar uma cópia do original fora do
  repositório antes de correr o recorte.
- **A foto passa a ser conteúdo público do repositório.** É privado hoje, mas o site é para
  publicar: a fotografia vai para a internet aberta e não há como a retirar de caches de
  terceiros depois. É uma escolha consciente, não um efeito lateral.
