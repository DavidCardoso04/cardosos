# CardosOS

Portfólio pessoal auto-alimentado. Ver `CardosOs/CardosOS-Documento-Tecnico.md` e
`CardosOs/CardosOS-Design-Frontend.md` para a especificação completa.

## Estado

- [x] Semana 1 — Fundações (local — deploy em produção é manual, ver `docs/superpowers/plans/2026-08-04-semana-1-fundacoes.md` §Tarefa 8)
- [ ] Semana 2 — GitHub
- [ ] Semana 3 — Front-end de conteúdo
- [ ] Semana 4 — Auth + contactos
- [ ] Semana 5 — Chatbot
- [ ] Semana 6 — Robustez
- [ ] Semana 7 — CI/CD + integrações extra
- [ ] Semana 8 — Acabamento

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
