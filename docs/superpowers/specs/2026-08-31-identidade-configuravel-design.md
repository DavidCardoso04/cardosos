# Identidade configurável — tirar o "David Cardoso" do código

Especificação escrita a **2026-08-31**.

## Porquê

O sistema já é adaptável na parte difícil: projetos, percurso, stack, biografia e a ficha da
página "Sobre" saem todos da base de dados e editam-se no painel. Mas quem clonasse isto hoje
ficaria com **o nome de outra pessoa espalhado por catorze ficheiros** e teria de os caçar um
a um.

Levantamento feito com `grep`, não de memória:

| Onde | O que está preso |
|---|---|
| `Hero.tsx` | `DAVID CARDOSO` escrito no meio do JSX, partido em dois `span` para o efeito de contorno |
| `Nav.tsx` | `CardosOS` como nome do site |
| Cinco páginas (`sobre`, `projetos`, `experiencia`, `contacto`, `admin`) | `title: "… — David Cardoso"` em `metadata` estático |
| `projetos/[slug]/page.tsx` | O nome no título, no OpenGraph e na descrição alternativa, nas duas línguas |
| `opengraph-image.tsx` | O nome e o cargo desenhados na imagem de partilha |
| `StructuredData.tsx` | `name: "David Cardoso"` no JSON-LD |
| `dictionary.ts` | O título e a descrição do site, nas duas línguas |
| `metadata.ts` | `https://cardosos.dev` como domínio por omissão |
| `MessagesPanel.tsx` | `Re: mensagem no cardosos.dev` no assunto da resposta |
| `PromptBuilder.java` | O nome dentro do prompt do assistente, três vezes |

## O que se constrói

O perfil passa a ter a identidade, e tudo o resto lê-a de lá.

### Campos novos em `portfolio_profile` — migração `V19`

| Campo | Exemplo | Onde aparece |
|---|---|---|
| `owner_name` | `David Cardoso` | Hero, títulos, JSON-LD, imagem de partilha, prompt do assistente |
| `site_name` | `CardosOS` | Nav, e o nome curto do site |
| `site_url` | `https://cardosos.dev` | Canónicos, sitemap, JSON-LD, imagem de partilha |
| `meta_title_pt` / `_en` | `David Cardoso — Suporte e Desenvolvimento Aplicacional` | `<title>` da capa e OpenGraph |
| `meta_description_pt` / `_en` | (a descrição atual) | `<meta name="description">` |

**`owner_name` é o único campo obrigatório sem alternativa razoável.** Os outros, quando
vazios, caem para valores derivados: sem `site_name` usa-se o `owner_name`; sem
`meta_title` compõe-se `owner_name — role`.

O hero parte o nome em dois: a primeira palavra com contorno, o resto cheio. Isso passa a ser
calculado a partir do `owner_name` — primeira palavra e resto — em vez de estar escrito no
JSX. Um nome de uma palavra só renderiza sem contorno, que é o comportamento certo.

### Títulos das páginas

As cinco páginas usam `export const metadata`, que é estático e não pode ler a base de dados.
Passam a `generateMetadata`, que é assíncrono e pode. O texto do título vem de uma função
única, `tituloDaPagina(secao, perfil, locale)`, para não haver cinco sítios a formatar o
mesmo travessão de maneiras diferentes.

**Custo assumido:** cada uma destas páginas passa a fazer uma chamada ao perfil para o
título. Com o `revalidate` de 300 segundos que já existe, isso é uma chamada por página por
cinco minutos — não por visita.

### Imagens

Ficam ficheiros no repositório, com **nomes fixos e documentados**:

| Ficheiro | Para quê |
|---|---|
| `frontend/public/retrato.jpg` | A fotografia da página "Sobre" (hoje `david-cardoso.jpg`) |
| `frontend/public/logotipo.svg` | Opcional. Se existir, o Nav mostra-o em vez do nome escrito |
| `frontend/src/app/icon.png` | O favicon, pela convenção do Next |

Renomear a fotografia é a única alteração destrutiva: o `Portrait.tsx` importa-a pelo nome.

O logotipo é **opcional por decisão**: um site sem logotipo mostra o nome, que é o que
acontece hoje e funciona bem. Obrigar a um ficheiro de imagem era pior do que não ter.

### Assistente

O `PromptBuilder` recebe o nome do perfil em vez de o ter escrito. As três frases passam a
ser interpoladas. **O prompt continua em português** — traduzir as regras do assistente é
outro trabalho, e mal feito faz o modelo desobedecer.

### Documentação

Um `docs/ADOTAR.md` com a lista fechada do que é preciso mudar para o site ser de outra
pessoa: os campos do painel, os três ficheiros de imagem, as variáveis de ambiente e o que
**não** é configurável (as duas línguas, o desenho, as categorias da stack).

## Fora de âmbito

- **Cores e tipografia.** Decisão de 2026-08-31: o contraste está medido e a acessibilidade
  em 100; uma cor de destaque configurável parte as duas coisas sem ninguém dar por isso.
- **Carregar imagens pelo painel.** Exige armazenamento persistente que o sistema não tem.
- **Línguas configuráveis.** O site é PT/EN; acrescentar uma terceira é trabalho de i18n, não
  de configuração.
- **O nome do módulo Java e o do container.** `com.cardosos` e `cardosos-backend` são nomes
  de código, não de produto. Mudá-los é um `find`/`replace` que não serve o objetivo.

## Verificação

1. `ProfileRepositoryTest` — a migração semeia `owner_name`, `site_name` e `site_url` com os
   valores atuais, e o site continua a mostrar exatamente o mesmo texto.
2. `ProfileControllerTest` — sem `site_name`, a API devolve o `owner_name` no lugar dele.
3. Teste de front-end ao hero: `"David Cardoso"` parte em `DAVID` + `CARDOSO`; um nome de
   uma palavra renderiza sem contorno e sem espaço a mais.
4. **A prova real:** mudar `owner_name` e `site_name` no painel para outro nome e confirmar
   que a capa, o nav, os títulos das cinco páginas, o JSON-LD e a resposta do assistente
   mudam todos — e que sobra zero ocorrência do nome antigo no `grep`.
5. Repor os valores no fim.

## Riscos

- **O `grep` é a única prova de que não ficou nada para trás.** Fica no plano como passo
  explícito, com o resultado esperado a zero.
- **Renomear a fotografia parte a página "Sobre"** se o import não for atualizado no mesmo
  commit. O `tsc` apanha, mas só se alguém o correr.
- **A imagem de partilha é gerada em build.** Depois de mudar o nome no painel, a imagem
  antiga fica em cache até à revalidação — é a única parte que não muda instantaneamente.
