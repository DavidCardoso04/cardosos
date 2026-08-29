# CardosOS — onde as coisas estão

Escrito a **2026-08-25**, para retomar o trabalho sem depender da memória de nenhuma
conversa. As fontes de verdade continuam a ser os planos em `docs/superpowers/plans/`
(cada um com a secção "Progresso") e o `docs/PENDENTES.md`; isto é o mapa por cima deles.

## O que está feito

**As oito semanas do plano estão fechadas**, com tag por semana em `main` até `v0.8.0`.
Depois disso houve trabalho adicional, ainda só em `Developing`.

| Área | Estado |
|---|---|
| Sincronização do GitHub | De 6 em 6h por cron, e imediata por webhook (assinatura HMAC validada) |
| WakaTime | Ligada. Devolve `0 secs` até o plugin do editor registar tempo |
| Chatbot (DeepSeek) | Responde a partir da base de dados, recusa inventar. 200/dia, 20/hora por IP |
| Contactos | Formulário na capa e em `/contacto` → base de dados + email (Resend) |
| Painel `/admin` | Quatro separadores. **Projetos**: estado, privado/público, destaque, ordem, descrições PT/EN, excerto de código. **Perfil**: cargo, linha do hero, biografia, base, disponibilidade, línguas, legendas da foto e links, em PT e EN. **Percurso**: criar, editar, ordenar e apagar, com campos próprios para certificações. **Stack**: criar, editar, esconder, ordenar, apagar. **Mensagens**: ler, marcar lidas, responder. Guardar revalida o site no mesmo pedido |
| Página `/sobre` | Retrato e ficha de factos; "agora" e "formação" lidos da base de dados |
| i18n | `/pt` e `/en` com URL próprio, `hreflang`, canónico, sitemap |
| SEO | `sitemap.xml`, `robots.txt`, imagem OG gerada, JSON-LD `Person` |
| Resiliência | Circuit breaker, ETags, health checks, backups com restauro testado |
| CI/CD | GitHub Actions: testes em cada push, imagens no GHCR a partir de `main` |
| Documentação | Nove ADRs em `docs/adr/`, README com diagramas Mermaid |

**Testes:** 128 no back-end (1 ignorado — o smoke test da WakaTime, que precisa de chave real).
Lighthouse ≥ 90 nas quatro categorias, Acessibilidade 100, nas seis páginas e nas duas
línguas.

## O que falta, por ordem de importância

1. **Deploy.** O domínio `cardosos.dev` nunca foi registado. Prende três critérios da
   definição de "pronto" (§12.1): site acessível, `git push` a chegar a produção, e
   backups automáticos. Ver `docs/DEPLOY.md`.
2. **Rodar segredos antes de publicar.** As chaves do Resend e do DeepSeek passaram por
   conversa em texto simples; a password de admin foi gerada automaticamente.
3. **`Actions: read` no PAT do GitHub.** O CI está verde (confirmado à mão), mas o token
   não deixa ler o estado por API — ver `PENDENTES.md` 4.2b.
4. **Plugin da WakaTime** no editor, para a linha do cartão deixar de dizer "ainda sem dados".
5. **16 commits em `Developing` por integrar em `main`** — tudo o que veio depois da
   `v0.8.0`. Enquanto não forem, o workflow `publish` constrói imagens de código antigo.

## Decisões de âmbito já tomadas (não reabrir sem razão nova)

- **RF-03** (secção Atividade / heatmap): fica por cumprir. Os dados existem na base de
  dados; falta desenho. Registado no `PENDENTES.md` 2.1.
- **RF-12** (dark mode): **saiu do documento**. O site tem tema único, por decisão de desenho.
- **Spotify e Strava**: removidos a 2026-08-24 — ambas as APIs exigem subscrição paga. O
  Spotify devolve `403` até no `/me` com conta gratuita. Com eles saiu o fluxo de OAuth
  manual e a tabela `integration_oauth_token` (migração `V14`); o código está nos commits
  `b82a7bc`..`23c4b88`.
- **SoundCloud**: avaliado e descartado — a API exige Artist Pro (pago) e não tem estado de
  reprodução. Se um dia se quiser "a ouvir agora" com conta gratuita, o caminho é o
  **Last.fm** (API grátis, recebe o que se toca no Spotify via scrobbler).
- **Sem Playwright** e **sem `next-intl`**: razões nos planos das Semanas 6 e 8.

## Coisas que só se aprendem à segunda

- **Uma integração só está provada quando a conta real responde.** O Spotify e o Strava
  passaram todos os testes com WireMock e só falharam ao ligar as contas verdadeiras.
- **`.next/dev/cache`** — para ver o site degradado em desenvolvimento é preciso apagá-lo,
  senão o Next continua a servir os dados antigos.
- **`./mvnw test` precisa de `JWT_SECRET`** no ambiente, senão *todos* os `@SpringBootTest`
  falham com `Could not resolve placeholder`.
- **O `npm start` antigo não morre com `pkill`** no Windows: confirmar que o PID que serve
  a porta 3000 é mais recente do que o `.next/BUILD_ID` antes de medir seja o que for.
- O resto está em `docs/PENDENTES.md`, Parte 5.

## Como correr

Docker Desktop aberto. Back-end e base de dados:

```bash
docker compose up -d --build backend
```

Front-end (num terminal próprio, para não morrer com a sessão):

```bash
npm run dev --prefix frontend
```

Site em `http://localhost:3000` (redireciona para `/pt`), API em `http://localhost:8080`,
painel em `/admin` com o `ADMIN_EMAIL`/`ADMIN_PASSWORD` do `.env`.

Forçar uma sincronização sem esperar pelo cron, com token de admin:

```bash
curl -X POST -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/admin/sync/github
```
