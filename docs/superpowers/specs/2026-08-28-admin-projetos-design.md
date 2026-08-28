# Painel de administração — Projetos

Especificação escrita a **2026-08-28**. Primeiro de três: `Projetos`, depois `Sobre + Stack`,
depois `Experiência + Certificações`. Cada um tem especificação e plano próprios.

## Porquê

O painel sabe fazer uma coisa aos projetos: destacar. Tudo o resto que o site mostra é
inalterável sem um deploy — e três dessas coisas estão mal:

1. **A coluna `is_hidden` existe, o site respeita-a, e nada no painel a consegue mudar.**
   Pior: o `AdminPortfolioController.edit` procura o projeto com `findBySlugAndHiddenFalse`.
   Se um projeto fosse escondido por SQL, **deixava de poder ser editado**, incluindo para o
   voltar a mostrar. É um defeito, não uma funcionalidade em falta.
2. **O estado do projeto não é dado nenhum.** "Feito" e "A explorar" vêm de
   `frontend/src/lib/data/projectEditorial.ts`, ficheiro estático com **uma entrada**
   (`cardosos`). Os outros três projetos não têm estado nem painel de código.
3. **As colunas `description_pt` e `description_en` existem e nenhum ecrã as escreve.** O
   `applyEditorial` aceita `descriptionPt`; o painel nunca o envia.

## O que se constrói

### Estados

Quatro, decididos pelo David: `DONE` (terminado), `IN_PROGRESS` (em progresso), `STARTING`
(em início), `PENDING` (pendente).

**O estado é nulo por omissão.** Um projeto que nunca foi marcado não mostra selo — em vez
de o site afirmar que o `champeons` está terminado porque alguém escolheu um valor por
defeito. A migração marca **só** o `cardosos`, como `IN_PROGRESS`, porque isso já estava
escrito no `projectEditorial.ts`; os outros esperam pelo painel.

### Base de dados — migração `V16`

```sql
alter table portfolio_project
    add column status       varchar(16),
    add column code_file    varchar(200),
    add column code_snippet text;
```

A mesma migração transporta o conteúdo do `projectEditorial.ts` para a base de dados —
estado, ficheiro e excerto do `cardosos` — para que apagar o ficheiro não perca nada.

`status` fica `varchar` e não tipo enumerado do Postgres: acrescentar um valor a um enum do
Postgres é uma migração; aqui é uma constante em Java. A validação faz-se na API.

### Domínio

- `ProjectStatus` — enumerado em `portfolio.domain` com os quatro valores.
- `ProjectEditorial` — registo de domínio com os oito campos editoriais (`featured`,
  `hidden`, `sortOrder`, `status`, `descriptionPt`, `descriptionEn`, `codeFile`,
  `codeSnippet`). **Campo a `null` fica por alterar** — mantém a semântica de PATCH que o
  `applyEditorial` já tinha.
- `Project.applyEditorial(ProjectEditorial)` substitui a assinatura de três argumentos
  soltos. Oito parâmetros posicionais seriam um convite a trocar dois por engano.

**Nada disto é tocado pela sincronização.** O `applySyncSnapshot` continua a escrever só o
que vem do GitHub. O teste `preservesEditorialFieldsOnUpdate` passa a cobrir também o
estado, as descrições e o excerto de código.

### API de administração

| Verbo | Rota | Muda |
|---|---|---|
| `GET` | `/api/v1/admin/projects` | devolve também `hidden`, `status`, `descriptionPt`, `descriptionEn`, `codeFile`, `codeSnippet` |
| `PATCH` | `/api/v1/admin/projects/{slug}` | aceita os oito campos editoriais; **procura por `findBySlug`**, escondidos incluídos |

Um `status` que não seja um dos quatro valores responde `400`, não `500`.

O `POST /api/v1/admin/sync/{source}` já existe e nada no site o chamava — passa a ter botão.

### API pública

`ProjectSummaryDto` e `ProjectDetailDto` ganham `status`, `codeFile` e `codeSnippet`.

A descrição passa a depender do idioma. Hoje o `from()` escolhe sempre `descriptionPt`, o
que ignora o `/en`. `GET /api/v1/projects` e `/api/v1/projects/{slug}` ganham o parâmetro
`locale` (`pt` ou `en`), e a escolha é: descrição no idioma pedido → descrição em português →
descrição do GitHub. Nunca uma cadeia vazia.

**Atenção ao nome:** o parâmetro `lang` que já existe filtra por **linguagem de
programação**. O novo chama-se `locale` de propósito, para os dois não se confundirem.

Os projetos escondidos continuam fora de tudo o que é público — as consultas já filtram por
`hidden`, e o detalhe de um projeto escondido responde `404`.

### Painel

Cada projeto passa de linha com um botão a linha que abre num formulário:

| Campo | Controlo |
|---|---|
| Estado | lista com os quatro valores e "sem estado" |
| Privado | interruptor — quando ligado, o projeto sai do site |
| Destaque | interruptor, como hoje |
| Ordem | setas de subir e descer (é o RF-02, que continua por cumprir) |
| Descrição PT / EN | duas áreas de texto, 2000 caracteres cada |
| Ficheiro e excerto de código | campo de texto e área de texto |

Um botão por projeto guarda tudo de uma vez. No topo, um botão "sincronizar agora".

O formulário fechado mostra o essencial: nome, estado, e se está privado. Só se abre o que
se vai editar — com quatro projetos a lista cabe no ecrã, e com quarenta continuaria a caber.

### Revalidação ao guardar

O site é ISR com cinco minutos de cache. Sem isto, guardar no painel e ir ver ao site mostra
o conteúdo antigo — e quem está a testar conclui que a gravação falhou.

Quando o `PATCH` responde com sucesso, **a rota do proxy do Next chama `revalidatePath`**
para as páginas afetadas. É a rota do servidor que revalida, não o painel: o
`REVALIDATE_SECRET` nunca chega ao browser. A lista de caminhos passa a viver num módulo
partilhado, usado tanto pelo `/api/revalidate` (que o back-end chama depois de sincronizar)
como pelo proxy de administração.

### Site público

- O cartão do projeto lê o painel de código de `codeFile`/`codeSnippet` em vez do ficheiro
  estático, e o selo de `status`.
- **Um projeto com estado mas sem excerto de código passa a mostrar o selo no corpo do
  cartão.** Hoje o selo vive dentro do painel escuro, portanto sem painel não haveria onde o
  pôr — e o estado é a informação, o painel é a decoração.
- Os filtros de `/projetos` e da capa passam a ser os cinco: todos, e os quatro estados.
- `frontend/src/lib/data/projectEditorial.ts` é apagado.
- Chaves novas no dicionário para os quatro estados, em PT e EN.

## Fora de âmbito

- CRUD de experiência, certificações, stack e perfil — são os projetos 2 e 3.
- Carregar imagens pelo painel. Exige armazenamento de ficheiros e o site não tem nenhum.
- Histórico de alterações. Vale a pena quando houver mais do que uma pessoa a editar.
- Realce de sintaxe do excerto. O cartão mostra texto simples, como hoje.

## Verificação

**Testes automáticos** (o back-end tem 97, e este trabalho acrescenta):

1. `AdminPortfolioControllerTest` — **um projeto escondido continua editável**. É a regressão
   que motivou metade desta especificação: escreve-se antes da correção e vê-se falhar.
2. `AdminPortfolioControllerTest` — `status` inválido responde `400`.
3. `AdminPortfolioControllerTest` — o `PATCH` continua a exigir autenticação de administrador
   (com `@Import(SecurityConfig.class)`: sem ele o teste passa sem testar nada).
4. `ProjectEditorialTest` — `null` em cada campo deixa o valor anterior intacto.
5. `ProjectProjectionUpdaterTest` — uma sincronização não apaga estado, descrições nem
   excerto de código.
6. `ProjectControllerTest` — `locale=en` devolve a descrição inglesa; sem ela, cai para a
   portuguesa; um projeto escondido dá `404`.

**À mão, no sistema a correr:**

7. Marcar um projeto como privado no painel e confirmar que **desaparece do site sem
   esperar** — prova a revalidação e o campo ao mesmo tempo.
8. Voltar a torná-lo público pelo painel — é o passo que hoje seria impossível.
9. Marcar os quatro estados e ver os selos e os filtros a condizer, em `/pt` e `/en`.
10. Escrever descrição em PT e EN e confirmar que cada língua mostra a sua.
11. Carregar em "sincronizar agora" e ver o registo de sincronização a crescer, sem perder
    nada do que foi editado.

## Riscos

- **Apagar o `projectEditorial.ts` perde o excerto do `cardosos`** se a migração não o
  transportar primeiro. A ordem importa: migração, depois o ficheiro.
- **A revalidação pode mascarar erros.** Se o `revalidatePath` falhar, a gravação continua
  boa e o site fica desatualizado — sem aviso. O proxy regista o erro e o painel avisa que
  guardou mas não conseguiu atualizar o site.
- **Oito campos num `PATCH` com semântica de `null` significa "não mexer"** — não há como
  limpar um campo enviando `null`. Para limpar, envia-se cadeia vazia, que o domínio
  converte em `null`. É o comportamento que o `applyEditorial` já tem para a descrição.
