# CardosOS

Portfólio pessoal auto-alimentado. Ver `CardosOs/CardosOS-Documento-Tecnico.md` e
`CardosOs/CardosOS-Design-Frontend.md` para a especificação completa.

## Estado

- [x] Semana 1 — Fundações (local — deploy em produção é manual, ver `docs/superpowers/plans/2026-08-04-semana-1-fundacoes.md` §Tarefa 8)
- [x] Semana 2 — GitHub (sincronização verificada contra a API real — ver `docs/superpowers/plans/2026-08-06-semana-2-github.md` §Tarefa 11)
- [x] Semana 3 — Front-end de conteúdo (landing, /projetos, /projetos/[slug] — Lighthouse ≥ 90 confirmado)
- [ ] Semana 4 — Auth + contactos
- [ ] Semana 5 — Chatbot
- [ ] Semana 6 — Robustez
- [ ] Semana 7 — CI/CD + integrações extra
- [ ] Semana 8 — Acabamento

O front-end foi redesenhado em 2026-08-13 a partir de um mockup fornecido pelo David
(`docs/superpowers/plans/2026-08-13-redesign-frontend.md`). O site tem um único tema
(o modo escuro da Semana 3 foi removido) e um seletor PT/EN que troca texto no cliente —
a i18n completa com rotas por locale continua agendada para a Semana 8. Lighthouse do
desenho novo: Performance 95, Accessibility 100.

Duas secções mostram **dados de exemplo** até as integrações existirem, ambas assinaladas
na própria interface: o cartão "AGORA" (Spotify/WakaTime/Strava, Semana 5+) e o chat, que
aceita perguntas mas responde sempre que o modelo ainda não está ligado (Semana 5). As
entradas de `frontend/src/lib/data/experience.ts` vieram do mockup e são fictícias —
substituir pelo percurso real antes de publicar.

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
- `rehype-shiki` (realce de sintaxe no README dos projetos) não está instalado — traz `vscode-textmate` como dependência git, bloqueada pela política `allow-git` do npm nesta máquina. README aparece sem realce de código até isso ser resolvido (ver plano da Semana 3, Tarefa 10).
