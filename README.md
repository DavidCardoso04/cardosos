# CardosOS

Portfólio pessoal auto-alimentado. Ver `CardosOs/CardosOS-Documento-Tecnico.md` e
`CardosOs/CardosOS-Design-Frontend.md` para a especificação completa.

## Estado

- [x] Semana 1 — Fundações (local — deploy em produção é manual, ver `docs/superpowers/plans/2026-08-04-semana-1-fundacoes.md` §Tarefa 8)
- [x] Semana 2 — GitHub (sincronização verificada contra a API real — ver `docs/superpowers/plans/2026-08-06-semana-2-github.md` §Tarefa 11)
- [x] Semana 3 — Front-end de conteúdo (landing, /projetos, /projetos/[slug] — Lighthouse ≥ 90 confirmado)
- [x] Semana 4 — Auth + contactos (JWT com rotação de refresh, painel admin, formulário com honeypot e limite de 3/hora, email via Resend — Lighthouse Accessibility 100 nas seis páginas)
- [x] Semana 5 — Chatbot (assistente ligado ao DeepSeek, com percurso e stack reais na base de dados — Lighthouse Accessibility 100 nas seis páginas)
- [x] Semana 6 — Robustez (circuit breaker no GitHub, ETags, health check com estado da sincronização, backups com restauro testado, e o site a dizer quando não consegue ler uma fonte — Lighthouse Accessibility 100 nas seis páginas)
- [x] Semana 7 — CI/CD + integrações extra (webhook do GitHub com assinatura validada, revalidação ISR, rate limiter partilhado na base de dados, GitHub Actions com testes e imagens no GHCR, WakaTime — Lighthouse Accessibility 100 nas seis páginas)
- [x] Semana 8 — Acabamento (rotas por língua `/pt` e `/en`, SEO com sitemap/robots/OG/JSON-LD, StatusStrip de volta, ADRs publicados, README com diagramas — Lighthouse ≥ 90 nas quatro categorias e Accessibility 100)

O front-end foi redesenhado em 2026-08-13 a partir de um mockup fornecido pelo David
(`docs/superpowers/plans/2026-08-13-redesign-frontend.md`). O site tem um único tema
(o modo escuro da Semana 3 foi removido) e um seletor PT/EN que troca texto no cliente —
a i18n completa com rotas por locale continua agendada para a Semana 8. Lighthouse do
desenho novo: Performance 95, Accessibility 100.

O percurso profissional, a stack e a bio passaram a ser **reais** na Semana 5 — os dados
fictícios que vieram do mockup foram substituídos pelos verdadeiros, agora na base de dados.
O chat responde a partir deles e recusa inventar o que não sabe.

Uma secção continua com **dados de exemplo**, assinalada na própria interface: o cartão
"AGORA" (Spotify/WakaTime/Strava), que só liga às APIs reais na Semana 7.

## Como está feito

Um Spring Boot único, dividido em módulos com fronteiras **verificadas em tempo de teste**
pelo Spring Modulith — se um módulo importar de dentro de outro, o build falha. As setas a
cheio são chamadas por interface; as tracejadas são eventos de domínio, que é como os
módulos se falam sem se conhecerem.

```mermaid
graph TD
    portfolio --> shared
    integrations --> shared
    chat --> shared
    chat --> portfolio
    contact --> shared
    auth --> shared
    notification --> shared
    integrations -. RepoSyncedEvent .-> portfolio
    contact -. ContactSubmittedEvent .-> notification
```

| Módulo | Responsabilidade |
|---|---|
| `integrations` | Falar com o GitHub e a WakaTime, guardar snapshots e registar cada sincronização |
| `portfolio` | Projetos, percurso e stack — o que o site mostra |
| `chat` | Assistente ligado ao DeepSeek, com o contexto construído a partir da base de dados |
| `contact` | Formulário, *honeypot* e limite por IP |
| `notification` | Envio de email (Resend) a partir de eventos |
| `auth` | Login do administrador, JWT e refresh tokens |
| `shared` | Envelope de API e rate limiter partilhado |

### O caminho de um push até à página atualizada

```mermaid
sequenceDiagram
    participant GH as GitHub
    participant BE as Back-end
    participant DB as PostgreSQL
    participant FE as Next.js
    participant V as Visitante

    GH->>BE: POST /webhooks/github (assinatura HMAC)
    BE-->>GH: 202 imediato
    BE->>GH: lê repositórios e linguagens
    BE->>DB: snapshot + eventos por repositório
    DB-->>BE: projeção de projetos atualizada
    BE->>FE: POST /api/revalidate (segredo partilhado)
    V->>FE: abre a página
    FE->>BE: GET /api/v1/projects
    FE-->>V: HTML já com os dados novos
```

A leitura pública **nunca** chama o GitHub em tempo real: lê sempre da base de dados. É por
isso que o site continua a servir quando a API externa está em baixo — e há um teste que o
prova apagando a resposta do GitHub e verificando que nada desaparece.

### Porquê assim

As decisões estão escritas uma a uma em [`docs/adr/`](docs/adr/README.md):

- **Monólito modular e não microserviços** — a modularidade que o requisito pede é verificada pelo Modulith, e cinco JVMs não cabiam no orçamento de RAM nem no de horas ([ADR-001](docs/adr/ADR-001-monolito-modular.md)).
- **JWT próprio e não Keycloak** — há exatamente um utilizador administrador ([ADR-003](docs/adr/ADR-003-jwt-proprio.md)).
- **Contexto do chatbot no prompt e não RAG** — o corpus cabe em 5k tokens; RAG só acrescentaria pipeline e latência ([ADR-004](docs/adr/ADR-004-contexto-no-prompt.md)).
- **Degradação honesta** — com o back-end em baixo o site diz que não conseguiu ler, em vez de dizer que não há nada ([ADR-006](docs/adr/ADR-006-degradacao-honesta.md)).
- **Watchtower e não deploy por SSH** — para não guardar uma chave de produção nos segredos do GitHub ([ADR-007](docs/adr/ADR-007-watchtower-sem-ssh.md)).
- **Rate limiting na base de dados e não Redis** — dois contadores não justificam mais um container ([ADR-008](docs/adr/ADR-008-rate-limit-na-base-de-dados.md)).

## Correr localmente

Pré-requisitos: Java 21, Maven, Node 20+, Docker Desktop a correr.

### Back-end

```bash
cd backend
./mvnw spring-boot:run
```

API em `http://localhost:8080`. Estado do sistema em `http://localhost:8080/api/v1/system/status`.

### Front-end

```bash
cd frontend
npm run dev
```

Site em `http://localhost:3000`.

### Stack completa (Docker Compose)

```bash
docker compose up --build
```

Sobe Postgres + back-end. Ver `docker-compose.yml`.

## Notas de ambiente

- Se `npm install` falhar com `EALLOWSCRIPTS`, é a política `allow-scripts` do npm nesta máquina — corre `npm install` diretamente em vez do fluxo automático de `create-next-app`/`shadcn` (ver plano da Semana 1, Tarefa 6).
- `backend/mvnw` tem de ter fim de linha LF (`.gitattributes` já força isto) — CRLF parte o shebang dentro da imagem Docker Alpine.
- Para sincronização real do GitHub, define `GITHUB_TOKEN` (fine-grained PAT, scopes `Contents: read` + `Metadata: read`) e `GITHUB_USERNAME` no `.env` da raiz (nunca commitado). Sem token, os endpoints respondem vazios mas sem erro (RNF-05).
- A sincronização automática corre por cron (`0 0 */6 * * *` — de 6 em 6h), não no arranque da aplicação. Para testar já, corre `GithubLiveSyncSmokeTest` com `GITHUB_TOKEN` definido no ambiente.
- Variáveis novas na Semana 4: `JWT_SECRET` (gerar com `openssl rand -base64 32` — **a aplicação não arranca sem ele**), `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `RESEND_API_KEY`, `CONTACT_FROM_EMAIL`, `CONTACT_TO_EMAIL`. Sem as três últimas a aplicação arranca à mesma, mas o email de notificação não sai — a mensagem fica guardada e o log avisa.
- O administrador é criado (ou tem a password reposta) a cada arranque a partir de `ADMIN_EMAIL`/`ADMIN_PASSWORD`. É assim que se recupera o acesso sem mexer na base de dados.
- **SPF/DKIM/DMARC por configurar:** precisam do domínio `cardosos.dev` registado, que continua pendente desde a Semana 1. Sem domínio verificado, o Resend só envia de `onboarding@resend.dev` para o email da própria conta — chega para desenvolvimento, mas os emails podem cair no spam.
- **Sem segundo canal de notificação.** O RF-05 prevê Telegram/Discord (requisito "Should"); ficou por fazer. O WhatsApp foi tentado primeiro, mas a conta Meta necessária está restringida do lado deles. O `NotificationListeners` aceita notificadores independentes, por isso acrescentar um canal é escrever uma classe.
- Variáveis novas na Semana 5: `LLM_API_KEY`, `LLM_BASE_URL`, `LLM_MODEL` (DeepSeek). Sem chave, o chat responde que está indisponível em vez de rebentar.
- **O percurso profissional e a stack passaram a vir da base de dados** (`portfolio_experience`, `portfolio_tech_stack`), semeados na migração V9. Os dados fictícios que vinham do mockup de desenho foram removidos. Editar por agora é escrever uma migração nova — o CRUD no painel admin continua por fazer (RF-08 parcial).
- O contador de experiência no nav conta **só** `WORK` e `INTERNSHIP`. Somar também a formação daria 8a 8m em vez de 1a 9m, o que leria como experiência profissional.
- Limites de custo do chat: 200 perguntas/dia globais (contadas na base de dados, sobrevivem a reinícios) e 20/hora por IP.
- **Webhook do GitHub:** `POST /webhooks/github` valida `X-Hub-Signature-256` (HMAC-SHA256 do corpo) e responde `202` antes de sincronizar — o GitHub desiste ao fim de 10s. Precisa de `GITHUB_WEBHOOK_SECRET` no `.env`; sem ele o endpoint rejeita tudo. Configuração no GitHub em `docs/DEPLOY.md`.
- **Revalidação ISR:** terminada a sincronização, o back-end chama `POST /api/revalidate` no Next com `REVALIDATE_SECRET` (o mesmo valor no `.env` da raiz e em `frontend/.env.local`) e as páginas atualizam-se sem deploy. Em local, o container chega ao Next por `host.docker.internal` — daí o `FRONTEND_REVALIDATE_URL`.
- **Rate limiting** é contado na tabela `rate_limit_hit` desde a Semana 7, não em memória: com duas instâncias, o contador em memória dava o dobro do limite.
- **WakaTime:** sem `WAKATIME_API_KEY` a sincronização não corre e o cartão "AGORA" mostra a fonte como *por ligar*. A conta precisa de fuso horário definido no perfil, senão a API responde `422`. **Spotify e Strava foram removidos a 2026-08-24:** ambas as APIs passaram a exigir subscrição paga (o Spotify devolve `403` mesmo no `/me`).
- **CI/CD:** `.github/workflows/ci.yml` corre testes em cada push; `publish.yml` publica as imagens no GHCR a partir de `main`. O deploy em si continua por fazer — ver `docs/DEPLOY.md`.

- **Duas línguas com URL próprio:** `/pt` e `/en`. `/` redireciona para `/pt` com 308. Cada página tem canónico e `hreflang`, e o sitemap lista as duas versões — a inglesa deixou de ser um estado do browser e passou a ser indexável.
- **Estado do sistema visível:** o cartão "AGORA" diz quando o GitHub foi lido pela última vez (RF-10). Se a API não responder, a linha assume que não conseguiu ler, em vez de inventar um estado.
- **Decisões:** [`docs/adr/`](docs/adr/README.md), oito ADRs. O README explica o essencial em "Porquê assim".

- **Degradação visível (RNF-05).** Com o back-end em baixo, o site não diz "ainda não há projetos": cada secção diz que não conseguiu ler a fonte. Se precisares de reproduzir isto em desenvolvimento, apaga `frontend/.next/dev/cache` primeiro — a cache de dados do Next 16 continua a servir os valores antigos e a verificação não prova nada.
- **Backups:** `bash scripts/backup.sh` e `bash scripts/restore.sh <dump>`. O restauro apaga dados e pede confirmação. Procedimento e o que falta para produção (cron, cifra, Cloudflare R2) em `docs/RESTAURO.md`. `backups/` está no `.gitignore`.
- **Health check:** `/actuator/health` continua público para o Docker, mas os detalhes (última sincronização, estado do disjuntor do GitHub) só aparecem com token de admin. Dados velhos **nunca** põem a aplicação a `DOWN` — isso poria o Docker a reiniciar um serviço que está capaz de servir.

- `rehype-shiki` (realce de sintaxe no README dos projetos) não está instalado — traz `vscode-textmate` como dependência git, bloqueada pela política `allow-git` do npm nesta máquina. README aparece sem realce de código até isso ser resolvido (ver plano da Semana 3, Tarefa 10).
