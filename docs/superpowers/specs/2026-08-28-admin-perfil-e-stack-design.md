# Painel de administração — Perfil e Stack

Especificação escrita a **2026-08-28**. Segundo de três, depois de `Projetos`
(`2026-08-28-admin-projetos-design.md`) e antes de `Experiência + Certificações`.

## Porquê

Tudo o que o site diz sobre o David em texto está **dentro do código**, no dicionário i18n:
o cargo e a linha do hero, os três parágrafos da biografia, a base, a disponibilidade, as
línguas, a legenda da fotografia. Mudar "Aberto a conversas e propostas" para "Indisponível
até janeiro" exige editar `dictionary.ts`, fazer commit, construir e publicar.

Para um site cujo argumento é ler-se a si próprio, é a parte mais estática que existe — e é
também a que muda mais depressa na vida real.

A stack tem o problema inverso: **está na base de dados e não há como lhe tocar**. Editar a
lista de tecnologias exige escrever uma migração SQL nova à mão.

## O que se constrói

Uma tabela de perfil com uma linha só, e CRUD da stack. Ambos geridos no painel, ambos
servidos pela API pública, ambos com PT e EN.

### Tabela `portfolio_profile` — migração `V17`

Linha única, garantida pela base de dados e não por convenção:

```sql
create table portfolio_profile (
    id smallint primary key default 1 check (id = 1),
    ...
);
```

Campos, todos em par PT/EN:

| Campo | O que é hoje |
|---|---|
| `role` | `t.hero.role` — "Application Support & Development" |
| `hero_line` | `t.hero.line` — a frase por baixo do cargo |
| `bio` | `t.about.p1..p3` juntos num texto só, parágrafos separados por linha em branco |
| `about_lead` | `t.pages.aboutLead` — a linha do cabeçalho de `/sobre` |
| `base` | `Lisboa, Portugal` |
| `availability` | `Aberto a conversas e propostas` |
| `languages` | `Português nativo · Inglês C1` |
| `photo_caption` | `david cardoso · lisboa` |
| `photo_alt` | `Retrato de David Cardoso` |

Mais dois campos sem idioma: `github_url` e `linkedin_url`, hoje constantes em
`lib/data/socials.ts`.

**A migração semeia exatamente o que está hoje no dicionário.** Nem uma palavra nova: o
texto que o site mostra depois da migração tem de ser indistinguível do de antes.

**A biografia passa a ser um texto só**, não três campos. Os parágrafos saem de linhas em
branco. Três campos fixos obrigavam a inventar `p4` no dia em que quisesses um quarto
parágrafo, e a deixar `p3` vazio no dia em que quisesses dois.

### O que *não* entra no perfil

**"Trabalho atual" e "formação atual" continuam a vir da tabela de experiência.** São as
entradas com `current = true`, como a ficha de `/sobre` já faz desde 2026-08-27. Duplicá-las
no perfil criava duas verdades: mudavas de emprego, atualizavas uma, e o site passava a
dizer duas coisas diferentes na mesma página.

Ficam editáveis no **terceiro projeto** (CRUD da experiência), que é onde essa tabela passa
a ser gerível. Até lá continuam a mudar por migração — como hoje.

**A fotografia continua a ser um ficheiro do repositório.** Substituí-la pelo painel exige
armazenamento de ficheiros, que o site não tem. O que passa a ser editável é a legenda e o
texto alternativo.

### API

| Verbo | Rota | Para quê |
|---|---|---|
| `GET` | `/api/v1/profile?locale=pt` | o site lê o perfil já resolvido no idioma pedido |
| `GET` | `/api/v1/admin/profile` | o painel lê os dois idiomas de uma vez |
| `PATCH` | `/api/v1/admin/profile` | grava; `null` não mexe, cadeia vazia limpa |
| `GET` | `/api/v1/admin/stack` | inclui os invisíveis, ao contrário do público |
| `POST` | `/api/v1/admin/stack` | acrescenta uma tecnologia |
| `PATCH` | `/api/v1/admin/stack/{id}` | nome, categoria, ordem, visibilidade |
| `DELETE` | `/api/v1/admin/stack/{id}` | remove |

A categoria da stack é validada contra as cinco que o site sabe mostrar (`LANGUAGE`,
`FRAMEWORK`, `DATABASE`, `TOOL`, `CLOUD`) — uma categoria inventada responde `400` em vez de
aparecer no site como um cabeçalho em maiúsculas sem tradução.

O nome da tecnologia é único na base de dados. Tentar acrescentar um repetido responde
`409`, não `500`.

### Site público

A `Hero`, a `AboutSection`, a `AboutDetail` e a `QuickFacts` passam a receber o perfil por
props, como já acontece com os projetos e a stack. As páginas fazem a chamada.

**Os rótulos continuam no dicionário; os valores passam a vir da API.** "base",
"disponibilidade", "línguas" são interface — não mudam quando o David muda de cidade. O que
muda é o valor ao lado.

Quando a API não responde, o **nome no hero mantém-se** (é a única coisa que nunca depende
de dados) e o cargo, a linha e a biografia dão lugar ao aviso de fonte indisponível, na
mesma regra do resto do site: não afirmar o que não se conseguiu ler.

As chaves de conteúdo saem do dicionário: `hero.role`, `hero.line`, `about.p1..p3`,
`pages.aboutLead`, e os valores de `about.facts` (`baseValue`, `availabilityValue`,
`languagesValue`, `caption`, `alt`). Ficam os rótulos.

### Painel

Separador novo, **Perfil**, com dois blocos:

1. **Perfil** — um formulário com os campos acima, cada um com caixa PT e caixa EN lado a
   lado. A biografia é uma área de texto grande, com nota a dizer que linha em branco separa
   parágrafos.
2. **Stack** — lista com nome, categoria, visibilidade e setas de ordem; um botão para
   acrescentar e outro para remover cada linha.

Guardar revalida o site no mesmo pedido, pelo mecanismo que o proxy já tem desde o primeiro
projeto.

## Verificação

**Testes automáticos:**

1. `ProfileControllerTest` — `locale=en` devolve os campos ingleses; sem `locale`, os
   portugueses; um campo inglês vazio cai para o português em vez de devolver nada.
2. `AdminProfileControllerTest` — `PATCH` sem token dá `401`, com papel errado dá `403`
   (com `@Import(SecurityConfig.class)`, senão o teste passa sem testar).
3. `AdminProfileControllerTest` — `null` não mexe no campo; cadeia vazia limpa.
4. `AdminStackControllerTest` — criar, editar, apagar; categoria inválida dá `400`; nome
   repetido dá `409`.
5. `ProfileRepositoryTest` — a linha é mesmo única: tentar inserir uma segunda falha.

**À mão, no sistema a correr:**

6. **Antes de tocar em nada, depois da migração:** `/pt` e `/en` mostram exatamente o mesmo
   texto de antes. Se alguma frase mudou, a semente está errada.
7. Editar a disponibilidade no painel e vê-la mudar no site sem esperar.
8. Editar a biografia com três parágrafos e confirmar que aparecem três.
9. Acrescentar uma tecnologia, escondê-la, reordená-la e apagá-la, vendo o site a acompanhar.
10. Com o back-end parado: o nome no hero fica, o resto mostra fonte indisponível, e a página
    não fica em branco.

## Riscos

- **A semente é a parte perigosa.** Se o texto for transcrito com uma vírgula fora do sítio,
  o site passa a mostrar uma versão ligeiramente diferente da que o David escreveu, e
  ninguém dá por isso. A migração copia do `dictionary.ts` e o passo 6 compara.
- **Uma linha única pode não existir.** Se alguém apagar a linha, a API tem de responder com
  fonte indisponível, não com página em branco nem com texto inventado por omissão.
- **O `getProfile` entra no caminho crítico da capa.** É mais uma chamada antes de a página
  renderizar; corre em paralelo com as outras, como já acontece.
