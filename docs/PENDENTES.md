# CardosOS — Apagar, fazer e corrigir

Estado em **2026-08-25**. **As oito semanas estão feitas** (tag `v0.8.0`); o que veio depois está em `Developing`. Mapa geral em `docs/ESTADO.md`. O que falta para publicar está na Parte 4.

Levantamento feito com ferramentas sobre o código, não de memória. Cada entrada diz o que foi verificado e como.

---

# PARTE 1 — O QUE SE PODE APAGAR

## 1.1 Stack do shadcn/ui — ✅ REMOVIDA em 2026-08-16

**Feito.** Fica o registo do que era e porquê, para não voltar a entrar por engano.

O redesenho de 2026-08-13 substituiu todos os botões por Tailwind direto e ninguém reparou que a biblioteca ficou órfã.

**Verificado:** `grep` por importações de `@/components/ui` em todo o `src/` devolve zero resultados fora do próprio ficheiro.

Cadeia completa, em que só o `button.tsx` sustenta tudo o resto:

```
button.tsx  (0 consumidores)
  ├── @base-ui/react            18 MB
  ├── class-variance-authority
  └── lib/utils.ts  (cn)        (0 consumidores fora do button)
        ├── clsx
        └── tailwind-merge
```

**Apagar:**

| O quê | Onde |
|---|---|
| `button.tsx` | `frontend/src/components/ui/button.tsx` |
| `utils.ts` (helper `cn`) | `frontend/src/lib/utils.ts` |
| configuração do shadcn | `frontend/components.json` |

**Desinstalar:** `@base-ui/react`, `class-variance-authority`, `clsx`, `tailwind-merge`, `shadcn`, `lucide-react`, `tw-animate-css`

> `lucide-react` (38 MB) e `tw-animate-css` nunca foram usados em lado nenhum — o `tw-animate-css` nem sequer é importado no `globals.css`. Só de `node_modules`, isto são **~62 MB**.

**Nota adicional:** o `button.tsx` não estava apenas sem uso — estava **partido**. Referia tokens (`ring`, `destructive`, `muted`, `foreground`) que o redesenho apagou do `globals.css`. Se alguém o importasse, renderizava sem estilos.

**Resultado real da remoção:** `node_modules` de **563 MB para 451 MB** (−112 MB, mais do que os 62 MB estimados, porque as dependências transitivas também saíram). `dependencies` de 10 para 5. Verificado com `tsc`, build de produção sem back-end e as sete rotas no browser, sem erros de consola nem alterações visuais.

## 1.2 Componentes órfãos do heatmap

| Ficheiro | Situação |
|---|---|
| `components/stats/ContributionHeatmap.tsx` | Sem consumidores |
| `components/stats/StatCard.tsx` | Sem consumidores |

**Atenção:** isto liga-se ao **RF-03, que é um requisito "Must"** — ver a Parte 2. Não apagar sem ler essa secção primeiro: a decisão certa pode ser reintegrá-los, não removê-los.

## 1.3 Camada de API sem consumidor

| O quê | Situação |
|---|---|
| `lib/api/client.ts` → `getGithubStats()` | Zero chamadas no front-end |
| `app/api/proxy/system-status/route.ts` | Em uso desde a Semana 8 — o cartão AGORA consome-a |

Ambos ligados a requisitos por cumprir (RF-03 e RF-10). Mesma advertência da 1.2.

## 1.4 Código morto no back-end

| O quê | Onde | Verificação |
|---|---|---|
| `findTop50ByOrderBySubmittedAtDesc()` | `ContactMessageRepository` | 0 chamadas. Escrito a pensar num endpoint de listagem de mensagens que nunca foi feito |
| `markNotified()` | `ContactMessage.java:58` | 0 chamadas → coluna `notified_at` sempre `NULL` |
| `AuthApi` (interface vazia) | `auth/AuthApi.java` | Sem implementações e sem uso. Era um marcador de fronteira do Modulith; a validação do token é feita pelo filtro do Spring Security |

O `markNotified()` só ganha sentido quando houver retentativas de notificação — **Semana 6**. Manter, mas saber que está inerte.

## 1.4b Texto do site fora do código — ✅ RESOLVIDO a 2026-08-28

O cargo, a linha do hero, a biografia, a base, a disponibilidade, as línguas e as legendas
da fotografia viviam no `dictionary.ts`: mudar a disponibilidade exigia commit, build e
deploy. Passaram para `portfolio_profile` (migração `V17`), com par PT/EN, servidos por
`GET /api/v1/profile?locale=`. No dicionário ficaram os rótulos, que são interface.

A stack, que estava na base de dados e só se editava por migração escrita à mão, ganhou
CRUD em `/api/v1/admin/stack`, com a categoria validada contra as cinco que o site traduz.

**Fora de âmbito, por decisão:** "trabalho atual" e "formação atual" continuam a vir da
tabela de experiência — duplicá-las no perfil criava duas verdades na mesma página.

## 1.5 Chave de tradução sem uso

`t.nav.colophon` ("Este site" / "This site") está definido nos dois idiomas mas nunca é renderizado. Vinha do mockup, que tinha um link "Este site ↗" no nav.

**Decidir:** implementar a página `/este-site` (o mockup previa-a) ou apagar a chave.

---

# PARTE 2 — O QUE FALTA

Cruzamento com a tabela de requisitos do Documento Técnico (§2.1).

| ID | Requisito | Prio | Estado |
|---|---|---|---|
| RF-01 | Listar projetos do GitHub | Must | ✅ |
| RF-02 | Destacar **e ordenar** via admin | Must | ✅ (setas no painel, 2026-08-28) |
| RF-03 | Estatísticas de código (heatmap + WakaTime) | Must | ❌ **regressão** |
| RF-04 | Formulário de contacto | Must | ✅ |
| RF-05 | Notificação em tempo real | Should | ❌ bloqueado |
| RF-06 | Chatbot | Must | ✅ **feito na Semana 5** |
| RF-07 | Painel admin com JWT | Must | ✅ |
| RF-08 | Página de experiência gerida | Must | ✅ (CRUD no painel, 2026-08-28) |
| RF-09 | Widget Spotify/Strava | Should | ❌ fachada |
| RF-10 | Endpoint de estado do sistema | Should | ⚠️ **sem UI** |
| RF-11 | Suporte PT/EN | Should | ✅ (rotas por locale na Semana 8) |
| RF-12 | Dark mode com persistência | Should | ❌ **regressão** |
| RF-13 | Webhook do GitHub | Could | ❌ Semana 7 |

## 2.1 Duas regressões que o redesenho causou sem ficarem registadas

Isto é o mais importante desta secção. O redesenho de 2026-08-13 **removeu funcionalidade já construída e testada**, e isso nunca foi anotado como perda.

### RF-03 — Estatísticas de código (Must)

O `ContributionHeatmap` e os `StatCard` foram construídos e verificados na Semana 3 (Tarefa 9). O mockup do redesenho não tinha secção "Atividade", e na altura foi decidido "remover por agora". Os componentes ficaram órfãos.

**Um requisito "Must" deixou de estar cumprido.** A parte do WakaTime nunca existiu (Semana 7).

**Decidido a 2026-08-23 (David):** o RF-03 **não** é reintegrado na Fase 1. Fica por cumprir,
por escrito e com a razão: a secção "Atividade" seria desenho novo — não bastava recuperar o
componente — e a Semana 8 tinha de fechar primeiro o que sustenta o argumento do site (o RF-10),
a i18n com URLs próprios e o SEO. Os dados existem na base de dados (contribuições do GitHub e
métricas da WakaTime), portanto a secção é acrescentável sem tocar no back-end.

### RF-12 — Dark mode (Should)

Removido de propósito no redesenho — o mockup tinha um único tema, e a decisão foi "sistema todo". O `ThemeToggle`, os tokens `data-theme` e as media queries `prefers-color-scheme` foram todos apagados.

**Verificado:** zero ocorrências de `data-theme`, `prefers-color-scheme` ou `ThemeToggle` no `src/`.

**Decidido a 2026-08-23 (David): o documento muda.** O site tem um tema único, por decisão de
desenho, e o RF-12 ("Should") sai do âmbito da Fase 1. Não é esquecimento nem dívida — é uma
escolha registada. Se algum dia voltar, volta como funcionalidade nova, não como reposição.

### RF-10 — Estado do sistema sem interface — ✅ RESOLVIDO na Semana 8 (2026-08-23)

O endpoint `/api/v1/system/status` funciona e devolve dados reais (`live`/`stale`/`fault` calculados a partir do `integration_sync_log`). Mas o `StatusStrip` que o mostrava foi apagado no redesenho.

O Documento de Design chamava-lhe **"elemento assinatura"** do site (§4.1) — *"o site diz-te, em tempo real, quando é que se atualizou sozinho pela última vez... é a coisa que se recorda"*.

**Resolvido** no cartão "AGORA" (commits `c27e6b0` e `676ca7d`): a linha `repositórios · github`
mostra o estado (`live`/`stale`) e a hora relativa da última sincronização, nas duas línguas, e o
cabeçalho do cartão segue a mesma hora. Chegou a existir uma tira separada acima do rodapé; foi
removida a pedido do David — duas zonas a dizer o mesmo estado é uma a mais, e o cartão é onde o
visitante procura o que está vivo. Sem resposta da API a linha mostra fonte indisponível, em vez de
afirmar um estado que ninguém conseguiu confirmar.

### Fotografia da `/sobre` — ✅ FEITA a 2026-08-27

O §6.4 do Documento de Design pedia fotografia nesta página desde o princípio, e nunca
tinha sido feita nem registada como dívida. A página passou a ter um bloco de identidade:
retrato recortado a 4:5 (`frontend/public/david-cardoso.jpg`) e uma ficha de factos com
base, disponibilidade e línguas em conteúdo editorial, mais "agora" e "formação" derivados
das entradas `current` da tabela `portfolio_experience`.

**Fica de fora, por decisão do David nessa data:** a `Timeline` completa que o mesmo §6.4
previa — o percurso já tem página própria em `/experiencia`, e repeti-lo aqui era o defeito
que este trabalho veio corrigir. O email também não aparece na página, em nenhuma forma:
em texto simples é recolhido por robôs de spam.

Especificação e plano: `docs/superpowers/specs/2026-08-27-sobre-bloco-identidade-design.md`
e `docs/superpowers/plans/2026-08-27-sobre-bloco-identidade.md`.

## 2.2 Requisitos parcialmente cumpridos

### RF-02 — ✅ CUMPRIDO a 2026-08-28

As setas de subir e descer existem no painel e enviam `sortOrder` no `PATCH`. Com elas veio
o resto da gestão de projetos: estado (quatro valores), privado/público, descrições em PT e
EN, e o excerto de código.

**Defeito corrigido pelo caminho:** o endpoint de edição procurava com
`findBySlugAndHiddenFalse`, portanto esconder um projeto era uma viagem só de ida — o painel
deixava de o encontrar para o voltar a mostrar. Há teste de regressão
(`editsAHiddenProject`), e foi testado o teste: com a consulta antiga de volta, falha com
`404`.

**`projectEditorial.ts` foi apagado.** O estado e o painel de código do `cardosos` passaram
para a base de dados na migração `V16`.

### RF-08 — ✅ CUMPRIDO a 2026-08-28

O separador **Percurso** cria, edita, ordena e apaga entradas, com os dois idiomas. Editar o
percurso deixou de exigir uma migração.

A página pública passou a ter três blocos — profissional, formação e certificações — e um
bloco sem entradas não se renderiza.

**Defeito corrigido pelo caminho:** `isCurrent()` era `endDate == null`, portanto uma
certificação sem validade entrava no site com selo "Agora" e duração a contar desde a
emissão. A validade passou a ter coluna própria (`expires_at`), e `isCurrent()` exclui
`CERTIFICATION`. Há teste (`ExperienceKindTest`).

## 2.3 Semanas seguintes, por ordem

| Semana | Foco | Notas |
|---|---|---|
| ~~**5**~~ | ~~Chatbot~~ | ✅ feito — DeepSeek ligado, contexto real da base de dados |
| **6** | Robustez | ✅ feita — Resilience4j, ETags, backups (`docs/RESTAURO.md`), health checks e o estado degradado honesto (3.1) |
| **7** | CI/CD + integrações | ✅ feita — Actions (testes + GHCR), webhook com assinatura validada, revalidação ISR, rate limiter partilhado (3.4), WakaTime. Spotify e Strava adiados |
| **8** | Acabamento | i18n com rotas por locale, SEO, README com diagramas |

---

# PARTE 3 — ERROS A CORRIGIR

## 3.1 O site mente quando o back-end está em baixo
**Gravidade: alta** — contradiz o argumento central do projeto.

Com a API inacessível, a landing e o `/projetos` mostram **"Sem projetos visíveis ainda."**. É falso: projetos há, o que falhou foi a ligação.

O Documento de Design (§5, P2) pede `○ github indisponível · valores de 30 jul`, com o último valor conhecido esbatido.

**Causa:** o `apiFetch` em `lib/api/client.ts` devolve `null` tanto para 404 como para falha de rede. Quem consome não distingue.

**Correção aplicada** (commits `acbdb96` e `6187652`): `apiFetch` devolve
`{ ok: true, data, syncedAt } | { ok: false, reason: "missing" | "unreachable" }`, e cada
secção passou a distinguir os dois casos com o componente `SourceUnavailable` (ícone, cor
**e** texto). Os números do nav e o total do percurso desaparecem em vez de dizerem "0":
um zero ali afirmava "zero projetos" e "zero experiência".

**Verificado** com o back-end parado em `/`, `/projetos`, `/experiencia` e `/sobre`, e a
recuperar depois de religar. Nota para quem repetir: a cache de dados do Next 16 em
desenvolvimento vive em `.next/dev/cache` — sem a limpar, o site continua a mostrar os
dados antigos e a verificação não prova nada.

## 3.2 Quatro eventos por completar — investigado, é resíduo histórico

**Resolvido enquanto se investigava.** Fica o registo para não voltar a levantar suspeitas.

```sql
SELECT count(*) FROM event_publication WHERE completion_date IS NULL;  -- 4
```

Os quatro são `ProjectProjectionUpdater.on(RepoSyncedEvent)` da sincronização das **12:00 de 2026-08-16**, todos nesse intervalo de dois segundos.

**O que se testou:** forçou-se uma sincronização real (cron temporário de 30s, revertido a seguir) e observou-se o resultado. Todos os eventos das sincronizações novas (21:08, 21:09) **completam sem falha**. Só os das 12:00 ficaram para trás.

**Conclusão:** falha pontual, provavelmente da altura em que o `LazyInitializationException` ainda existia. **Não é bug ativo.** O Modulith também não os reenvia no arranque (`republish-outstanding-events-on-restart` está desligado por omissão), portanto ficam ali sem efeito.

**A fazer:** limpar as quatro linhas, ou deixá-las como registo histórico. Sem urgência.

## 3.3 `champeons` perder o destaque — a sincronização está ilibada

**Investigado a fundo, com reprodução.** Suspeitava-se que a sincronização apagasse o campo editorial, violando o §644.

**O teste feito:** marcou-se `champeons = true` na base de dados, forçou-se uma sincronização real do GitHub, e verificou-se o estado a seguir.

```
featured ANTES do sync:   champeons=true
featured DEPOIS do sync:  champeons=true   ✅
```

**A sincronização não toca em campos editoriais.** Confirma o teste automático `preservesEditorialFieldsOnUpdate`, que já cobria isto com Postgres real.

**Causa real:** por apurar, mas quase de certeza foi desmarcado à mão durante as muitas interações de teste no browser. **Não é defeito do produto.** Se voltar a acontecer sem ninguém lhe tocar, aí sim é bug.

## 3.4 Rate limiter não funciona com mais de uma instância — ✅ CORRIGIDO na Semana 7 (2026-08-22)
**Era bloqueante para o CI/CD.** Fica o registo do que era.

`contact/internal/RateLimiter.java` conta num `ConcurrentHashMap` em memória. Com duas instâncias, o limite efetivo duplica. Já está documentado dentro do próprio ficheiro.

**Corrigido:** a contagem passou para a tabela `rate_limit_hit` (migração V11), com
`insert ... on conflict do update ... returning hits` — atómico, sem leitura-e-escrita pelo
meio, que era onde duas instâncias se atropelavam. O mesmo `PersistentRateLimiter` serve o
formulário de contacto (3/hora) e o limite por IP do chat (20/hora).

**Verificado no container:** com a quota da hora gasta por uma escrita externa (a fazer de
segunda instância), o `POST /api/v1/contact` devolveu `429` e não guardou a mensagem.
Um pedido bloqueado não fica contado — o `429` é lançado dentro do `@Transactional` do
controlador e o incremento é desfeito. É o comportamento certo: o limite conta pedidos
aceites.

---

## 3.5 `notified_at` nunca era preenchido — ✅ CORRIGIDO a 2026-08-25

A coluna existia desde a Semana 4 e ninguém chamava o `markNotified()`. O log dizia
*"Email de contacto enviado"* e a base de dados dizia que não tinha saído. Passou duas
semanas despercebido porque nada lia a coluna.

**Como apareceu:** o separador "Mensagens" do painel (2026-08-25) começou a mostrar
"email por enviar" em mensagens cujo email tinha saído. A interface desmentiu o log.

**Correção:** `ContactNotifiedEvent` publicado pelo `notification` e consumido pelo
`contact`. O evento vive no módulo `contact` — pô-lo no `notification` criava um ciclo que
o `ModularityTests` apanhou de imediato. Ver [ADR-009](adr/ADR-009-eventos-pertencem-a-quem-tem-os-dados.md).

**Nota:** as mensagens antigas continuam sem `notified_at`. Ninguém registou, na altura,
que o email tinha saído — e inventar a data agora seria pior do que deixá-la vazia.

## 3.7 Repositorio apagado no GitHub ficava no site — ✅ CORRIGIDO a 2026-08-27

**Gravidade: alta** — o site afirmava um projeto que ja nao existia.

O `GithubSyncJob` publicava um `RepoSyncedEvent` por repositorio devolvido pela API e mais
nada. Nada comparava a base de dados com a listagem, portanto era so insercao e
atualizacao: um repositorio apagado, arquivado ou passado a privado ficava no site para
sempre.

**Como apareceu:** o David apagou o `Biblioteca-Online` do GitHub e o projeto continuou na
capa e em `/projetos`. O registo de sincronizacoes ja mostrava a diferenca — `items_synced`
passou de 4 para 3 a 2026-08-27 — mas a base de dados manteve as quatro linhas.

**Correcao:** `RepoSyncCompletedEvent` com os identificadores vistos na passagem; o modulo
`portfolio` apaga os projetos que nao estejam nesse conjunto. A comparacao e por conjunto e
nao por data da ultima sincronizacao, porque os eventos por repositorio sao assincronos e
podem chegar depois deste. Com uma listagem vazia nao se reconcilia nada — uma resposta
vazia da API e um dia mau, nao um portfolio vazio.

**Escolha registada:** apagar a linha em vez de a marcar como removida. Decisao do David a
2026-08-27, com o custo assumido: os campos editoriais (destaque, ordem, descricoes
proprias) vao com a linha e nao voltam se o repositorio reaparecer.

**Verificado no sistema a correr:** sincronizacao forcada com o container reconstruido, log
`Projeto biblioteca-online deixou de existir no GitHub — apagado`, base de dados com tres
linhas, `/api/v1/projects` com tres projetos e o `/pt/projetos` sem o Biblioteca-Online.

**Efeito lateral encontrado:** o `GithubLiveSyncSmokeTest` afirmava sobre a projecao
assincrona sem esperar por ela e passava por temporizacao. Passou a usar Awaitility.

## 3.6 Oito mensagens de teste na base de dados
**Gravidade: baixa, mas visível no painel.**

Sobraram das Semanas 4 e 6 (`@exemplo.pt`). Aparecem no separador "Mensagens" como se
fossem reais. Apagar antes de publicar:

```sql
DELETE FROM contact_message WHERE email LIKE '%@exemplo.pt';
```

# PARTE 4 — ANTES DE PUBLICAR

## 4.1 Experiência profissional é fictícia
**Crítico.**

`frontend/src/lib/data/experience.ts` — Sistemas Atlântico, Norvia IT Services e Datalis **vieram do mockup e são inventadas**. Aparecem na capa, em `/experiencia`, e alimentam o contador `4a8m` do nav.

Um portfólio profissional não pode ir para o ar com percurso falso.

## 4.2 Domínio `cardosos.dev` não registado

Trava o deploy, o HTTPS, o SPF/DKIM/DMARC e o webhook do GitHub. A Semana 1 dava isto como entregável e ficou por fazer; os comandos exatos estão no plano dessa semana, Tarefa 8.

Enquanto não existir, o Resend só envia de `onboarding@resend.dev` para o email da própria conta, e os emails podem cair no spam.

**Acrescentado na Semana 6 — o que também fica preso a isto:**

- **fail2ban.** Precisa da VPS. Sem servidor não há sequer logs de SSH para vigiar.
- **Backups: cifra, verificação e agendamento feitos a 2026-08-31.** O dump vai cifrado
  com chave pública (o servidor cifra, só a tua chave privada decifra), há
  `verificar-backup.sh` que restaura num container descartável e falha se vier vazio, e
  `cardosos-backup.cron` com as duas entradas prontas. **Por fazer:** correr isto num
  servidor — sem VPS o cron nunca foi instalado — e um destino verdadeiramente fora da
  máquina. Hoje a segunda cópia é uma pasta local, o que protege de apagar por engano mas
  não de perder o disco.

## 4.2b O PAT do GitHub não lê o estado do Actions
**Gravidade: nenhuma no que corre — é só visibilidade.** O CI em si está **verde desde 2026-08-23**,
confirmado pelo David na página do Actions.

O `GITHUB_TOKEN` do `.env` é um token *fine-grained* (`github_pat_…`) com `Contents: read` e
`Metadata: read`. Chega para a sincronização (é o que ela usa), mas devolve `403 Resource not
accessible by personal access token` em:

- `GET /repos/DavidCardoso04/cardosos/actions/runs` e `/actions/workflows`
- `GET /repos/.../commits/{sha}/check-runs` e `/status`
- `GET /user/packages?package_type=container` (imagens no GHCR)

**Não afeta o pipeline.** O `publish.yml` autentica-se no GHCR com o `secrets.GITHUB_TOKEN` que o
próprio Actions gera, não com este PAT. O que fica impedido é *ver por API* se os workflows
correram e se as imagens saíram.

**Primeiro run real (2026-08-23):** o job `backend` falhou com `exit code 126` — o `backend/mvnw` estava
commitado com modo `100644` e no runner Linux não é executável. Corrigido com `git update-index --chmod=+x`
(commit `a2caa99`), mais `.gitattributes` na raiz a forçar LF nos `*.sh` e as ações `checkout`/`setup-java`/
`setup-node` de v4 para v5 (o runner avisava que o Node 20 está depreciado). O job `frontend` só deu avisos.
**Verificado a 2026-08-22:** os dois ficheiros de workflow estão mesmo em `main` (lidos pela API de
conteúdos, `200`), `actionlint` não encontra problemas, e os comandos exatos dos dois jobs passam em
local (`./mvnw -B verify`, `npm ci` + `tsc` + `build`, `docker build` dos dois contextos).

**Como resolver, à escolha:**
1. Editar o token em `github.com/settings/personal-access-tokens`, e acrescentar em *Repository
   permissions* → **Actions: Read** (e *Checks: Read* para o estado por commit). Se o valor mudar,
   atualizar `GITHUB_TOKEN` no `.env`.
2. Ou criar um token clássico com `repo` + `read:packages` só para consulta — os *fine-grained* não
   listam pacotes do GHCR.
3. Ou simplesmente abrir `github.com/DavidCardoso04/cardosos/actions` no browser com sessão iniciada.

## 4.3 Segurança

| O quê | Estado |
|---|---|
| Rodar a chave do Resend | **A fazer** — foi partilhada em texto simples numa conversa |
| Password de administrador | **A fazer** — foi gerada automaticamente; muda no `.env` e reinicia |
| `.env` fora do git | ✅ nunca commitado, confirmado contra a API do GitHub (404) |
| Repositório privado | ✅ |
| BCrypt, refresh tokens em hash, IPs em hash com salt | ✅ |

## 4.4 Outros dados de exemplo

| O quê | Onde | Assinalado na UI? |
|---|---|---|
| Cartão "AGORA" | — | ✅ **resolvido a 2026-08-24**: GitHub e WakaTime ligados e a mostrar dados reais. Spotify e Strava removidos — ambas as APIs exigem subscrição paga |
| Chat sem modelo ligado | `ChatDock.tsx` | Sim, responde sempre que não está ligado |
| Só o `cardosos` tem painel de código | `projectEditorial.ts` | N/A — os outros aparecem sem painel, de propósito |

---

# PARTE 5 — ARMADILHAS JÁ ENCONTRADAS

Custaram tempo ou quase passaram despercebidas. Ficam para as Semanas 5 a 8.

### `@WebMvcTest` não carrega a segurança
Um teste de autorização ingénuo **devolve 200 onde devia dar 401** — sem `SecurityConfig`, não corre filtro nenhum e o teste fica verde sem testar nada.
**Regra:** todo o teste de "isto está protegido?" precisa de `@Import(SecurityConfig.class)`. Ver `AdminPortfolioControllerTest`.

### `env_file` do Compose ignora variáveis da shell
`RESEND_API_KEY="" docker compose up` **não** limpa nada: o `env_file: .env` carrega o ficheiro para dentro do container.
**Para testar degradação:** ficheiro de override do Compose com `environment:`, e confirmar dentro do container antes de concluir.

### Base de dados vazia esconde bugs
As Semanas 1 a 3 foram verificadas sem dados reais. Ao configurar o `GITHUB_TOKEN`, apareceram logo dois bugs que estavam lá há semanas: `/projects` a dar 500 e o `SystemStatusController` sempre em `fault`.
**Regra:** sincronizar dados reais pelo menos uma vez antes de dar uma semana como verificada.

### O Modulith exige `@NamedInterface` nos pacotes de eventos
Sem `package-info.java` anotado, outro módulo não pode importar o evento e o `ModularityTests` falha. Ver `contact/events/package-info.java`.

### `mx-auto` dentro de flex encolhe em vez de centrar
Ao pôr o layout em `flex flex-col` para encostar o rodapé, o nav encolheu ao tamanho do conteúdo. Margens automáticas comportam-se assim em flex — **precisa de `w-full` ao lado do `max-w`**.

### A Meta recusa templates terminados em variável
Se algum dia se retomar o WhatsApp: o corpo não pode acabar em `{{3}}`. Daí o `— CardosOS` no fim.

---

# RESUMO POR PRIORIDADE

**Feito:**
- ~~Apagar a stack do shadcn~~ ✅ 2026-08-16 (−112 MB)

**Decisões de âmbito, a tomar antes da Semana 5:**
1. RF-03 — reintegrar o heatmap ou mudar o requisito (2.1)
2. RF-12 — dark mode volta ou sai do documento (2.1)
3. RF-10 — o "elemento assinatura" volta à interface? (2.1)

**Antes de publicar seja o que for:**
4. Registar o domínio e fazer o deploy (4.2)
5. Rodar as chaves do Resend **e do DeepSeek**, e escolher password de admin (4.3)

**Semana 5:** chatbot (RF-06)
**Semana 6:** ✅ feita — estado degradado honesto (3.1), circuit breaker, ETags, health checks, backups. Ficou de fora: retentativas e `notified_at`, e o teste não negociável 3 (webhook), que vai com o webhook na Semana 7
**Semana 7:** ✅ feita — rate limiter partilhado (3.4), webhook (teste não negociável 3, os cinco estão cumpridos), revalidação ISR, CI/CD até ao GHCR, WakaTime no cartão "AGORA". **Por confirmar:** os runs do GitHub Actions — o PAT não tem `Actions: read` e não dá para ler o estado por API.
**Adiado para a Semana 8:** Spotify e Strava (OAuth manual, precisa de redirect URI público e das aplicações criadas nas contas do David). O cartão diz "por ligar" em vez de mostrar dados falsos.
**Quando der jeito:** ordenação no admin (2.2), segundo canal de notificação, realce de sintaxe
