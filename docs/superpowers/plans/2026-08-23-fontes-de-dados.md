# CardosOS — Fechar as fontes de dados (Spotify, Strava, WakaTime) — Plano de Implementação

> **Para workers agénticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`).

## Progresso (atualizado 2026-08-23)

- [x] Tarefa 1 — Guardar tokens OAuth (`V13`, entidade, repositório, store) (`b82a7bc`)
- [x] Tarefa 2 — Cliente de tokens OAuth, com a rotação do Strava tratada (`285aedd`)
- [x] Tarefa 3 — Endpoints de administração para a autorização única (`0734afd`)
- [x] Tarefa 4 — Cliente e endpoint do Spotify (`0734afd`)
- [x] Tarefa 5 — Cliente e endpoint do Strava (`0734afd`)
- [x] Tarefa 6 — Cartão "AGORA" com as três fontes reais (`c41561d`)
- [ ] **Tarefa 7 ← falta o David**: autorizar a sério e verificar ponta a ponta

Execução: inline, tarefa a tarefa, no branch `Developing`. Um commit por tarefa.

**Goal:** As quatro linhas do cartão "AGORA" deixarem de ter fontes "por ligar": GitHub (já feito), WakaTime, Spotify e Strava a mostrarem dados reais — ou a dizerem honestamente que não conseguiram ler.

**Architecture:** O fluxo OAuth destas duas APIs é manual e feito **uma única vez** (§720 do Documento Técnico). O back-end guarda `access_token` e `refresh_token` em `integration_oauth_token` e renova sozinho a partir daí. A autorização inicial passa por dois endpoints de administração já protegidos pelo JWT existente: um devolve o URL a abrir no browser, o outro recebe o `code` e troca-o por tokens.

**Tech Stack:** Spring Boot 4.1, Flyway V13, `RestClient`, WireMock e Testcontainers nos testes, e o `PersistentRateLimiter`/`ApiEnvelope` que já existem.

## Global Constraints

- Um commit por tarefa, mensagens em português.
- **Nada de dados inventados na interface.** Fonte por ligar diz que está por ligar; fonte que falhou diz que falhou.
- Nenhum teste novo depende de rede externa: WireMock para HTTP, Testcontainers para a base de dados. Os testes contra as APIs reais levam `@EnabledIfEnvironmentVariable`.
- `./mvnw test` precisa de `JWT_SECRET` no ambiente.
- Segredos novos no `.env` da raiz, nunca no repositório: `SPOTIFY_CLIENT_ID`, `SPOTIFY_CLIENT_SECRET`, `STRAVA_CLIENT_ID`, `STRAVA_CLIENT_SECRET`, `WAKATIME_API_KEY`.
- Sem credenciais configuradas, **nada rebenta**: os clientes não chegam a chamar a API e os endpoints devolvem `404`, que o front-end já traduz para "por ligar".

## Resultado: só o GitHub e a WakaTime ficam (2026-08-24)

O plano foi executado até ao fim e as duas integrações de música e desporto **saíram**, por
razões que só se descobrem ao ligar as contas a sério:

| Fonte | Estado | Porquê |
|---|---|---|
| GitHub | ✅ a funcionar | Sincroniza de 6 em 6h e por webhook |
| WakaTime | ✅ ligada | Devolve `0 secs` até o plugin do editor registar tempo. Precisou de fuso horário definido no perfil, senão a API responde `422 User is missing a timezone` |
| Spotify | ❌ removido | `403 Active premium subscription required for the owner of the app` em **todos** os endpoints, incluindo `/me`. A Web API está fechada a contas gratuitas |
| Strava | ❌ removido | Acesso à API exige subscrição paga |

Com o Spotify saiu o fluxo de OAuth manual inteiro — ficava sem consumidor. A tabela
`integration_oauth_token` é apagada na migração `V14`; o código está nos commits
`b82a7bc`..`23c4b88` para o dia em que entrar um serviço com OAuth.

**O que fica desta ronda, mesmo com duas fontes fora:** o endpoint de administração para
disparar sincronizações (`POST /api/v1/admin/sync/{source}`), o `TtlCache`, e a lição de que
uma integração só está provada quando a conta real responde — as duas falharam **depois** de
todos os testes passarem.

## Mudança de âmbito: o Strava sai (2026-08-23)

O acesso que a linha do cartão precisaria passou a exigir **subscrição paga** da API do
Strava. Decisão do David: sai do site. Não fica como "por ligar" — uma fonte que nunca vai
ligar é ruído, e código morto para um serviço inutilizável é pior do que não o ter.

Removidos: `StravaClient`, `LastActivityDto`, o endpoint `/api/v1/now/strava`, a configuração,
o valor `STRAVA` do enum, o chip no rodapé e a linha do cartão. O `OAuthProvider` fica com um
valor só de propósito — a forma do fluxo mantém-se pronta para o próximo serviço.

O plano abaixo mantém-se como foi escrito e executado; as Tarefas 5 e 6 leem-se agora sem a
parte do Strava.

## Correção a uma decisão anterior

O plano da Semana 7 adiou o Spotify e o Strava com esta justificação: *"o OAuth é manual e precisa de um redirect URI público"*. **Está errado, e é o que desbloqueia este trabalho agora:**

- Spotify: a própria documentação do *Authorization Code flow* usa `http://127.0.0.1:8888/callback` como exemplo — os endereços de loopback são aceites.
- Strava: `localhost` e `127.0.0.1` estão explicitamente na lista branca dos domínios de callback.

Ou seja, a autorização única pode ser feita na máquina do David, hoje, sem domínio registado. O que continua a depender dele são as credenciais das aplicações e o clique em "Autorizar" — ninguém pode fazer isso por ele.

## Desvios ao Documento Técnico

1. **Sem `SyncJob` para o Spotify.** O §9.2 chama-lhe "o único dado verdadeiramente vivo". Guardar de 6 em 6 horas o que está a tocar não faz sentido nenhum: quando fosse lido já não estaria a tocar. O endpoint chama a API na hora, com cache curta em memória.

2. **Strava também sem `SyncJob`, mas por outra razão:** a última atividade muda poucas vezes por semana e o limite da API é largo (200 pedidos/15 min). Uma chamada com cache de 15 minutos é mais simples do que mais um job, mais um snapshot e mais uma linha no `sync_log` — e o histórico de atividades não é conteúdo do site.

3. **Tokens guardados em claro na base de dados.** A alternativa seria cifrá-los com uma chave que teria de viver... no mesmo `.env` que já guarda os segredos das aplicações. Não acrescenta segurança real contra quem tenha acesso à base de dados; acrescenta uma chave para gerir. Fica registado como decisão consciente, e o `PENDENTES.md` regista-a a par das outras coisas a rever antes de publicar.

---

### Tarefa 1: Guardar tokens OAuth

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V13__integration_oauth_token.sql`
- Criar: `backend/.../integrations/domain/IntegrationOAuthToken.java`, `IntegrationOAuthTokenRepository.java`
- Criar: `backend/.../integrations/internal/OAuthTokenStore.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/internal/OAuthTokenStoreTest.java`

**Interfaces:**
- Produz: `OAuthTokenStore.save(provider, accessToken, refreshToken, expiresAt, scope)` e `OAuthTokenStore.find(provider)` → `Optional<IntegrationOAuthToken>`.

- [ ] **Passo 1: Migração**

```sql
CREATE TABLE integration_oauth_token (
    provider      VARCHAR(32) PRIMARY KEY,
    access_token  TEXT        NOT NULL,
    refresh_token TEXT        NOT NULL,
    expires_at    TIMESTAMPTZ,
    scope         TEXT,
    obtained_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

Chave primária no `provider`: há exatamente uma conta por serviço, e uma linha por serviço evita a pergunta "qual destas é a boa?".

- [ ] **Passo 2: Entidade, repositório e store**

O store expõe apenas o que os clientes precisam, e é o único sítio que escreve na tabela.

- [ ] **Passo 3: Teste com Testcontainers**

Guardar, ler, e **voltar a guardar o mesmo provider** — tem de atualizar a linha, não rebentar por chave duplicada. É esse o caso que a rotação do Strava vai exercitar a cada renovação.

- [ ] **Passo 4: Commit**

---

### Tarefa 2: Cliente de tokens OAuth

**Ficheiros:**
- Criar: `backend/.../integrations/oauth/OAuthProvider.java`, `OAuthTokenClient.java`, `OAuthTokens.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/oauth/OAuthTokenClientTest.java`
- Modificar: `application.yml`

**Interfaces:**
- Produz: `OAuthTokenClient.exchangeCode(provider, code)` e `OAuthTokenClient.validAccessToken(provider)` → `Optional<String>` (renova sozinho se estiver expirado).

- [ ] **Passo 1: Configuração**

```yaml
spotify:
  client-id: ${SPOTIFY_CLIENT_ID:}
  client-secret: ${SPOTIFY_CLIENT_SECRET:}
  redirect-uri: ${SPOTIFY_REDIRECT_URI:http://127.0.0.1:8080/api/v1/admin/oauth/spotify/callback}
strava:
  client-id: ${STRAVA_CLIENT_ID:}
  client-secret: ${STRAVA_CLIENT_SECRET:}
  redirect-uri: ${STRAVA_REDIRECT_URI:http://localhost:8080/api/v1/admin/oauth/strava/callback}
```

- [ ] **Passo 2: As duas diferenças entre os dois serviços**

| | Spotify | Strava |
|---|---|---|
| Credenciais | cabeçalho `Authorization: Basic base64(id:secret)` | `client_id` e `client_secret` no corpo |
| URL do token | `https://accounts.spotify.com/api/token` | `https://www.strava.com/api/v3/oauth/token` |
| Refresh token | mantém-se | **muda a cada renovação** |

- [ ] **Passo 3: A rotação do Strava**

```java
// O Strava devolve um refresh_token novo a cada renovacao e invalida o anterior.
// Se este save falhar ou for esquecido, perde-se o acesso e e preciso reautorizar a mao.
store.save(provider, tokens.accessToken(), tokens.refreshToken(), tokens.expiresAt(), tokens.scope());
```

- [ ] **Passo 4: Testes com WireMock**

Três casos: troca de `code` por tokens; renovação quando o access token expirou; e **a rotação persistida** — renovar duas vezes e confirmar que a segunda usou o refresh token novo, não o original.

- [ ] **Passo 5: Commit**

---

### Tarefa 3: Endpoints de administração para a autorização única

**Ficheiros:**
- Criar: `backend/.../integrations/web/OAuthAdminController.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/web/OAuthAdminControllerTest.java`

- [ ] **Passo 1: Dois endpoints, ambos sob `/api/v1/admin/**`**

```
GET  /api/v1/admin/oauth/{provider}/authorize-url  → { "url": "https://..." }
POST /api/v1/admin/oauth/{provider}/exchange       { "code": "..." } → 204
```

O `SecurityConfig` já exige `ROLE_ADMIN` em `/api/v1/admin/**` — não é preciso tocar-lhe. **O teste tem de o provar**, porque um endpoint que troca códigos OAuth aberto ao mundo é um convite.

- [ ] **Passo 2: Teste de autorização**

Sem token → `401`. Com token de admin → `200`. Segue o molde do `AdminPortfolioControllerTest`, incluindo `@Import(SecurityConfig.class)` se for `@WebMvcTest` — sem isso o teste devolve `200` onde devia dar `401` e fica verde sem testar nada.

- [ ] **Passo 3: Commit**

---

### Tarefa 4: Spotify — a ouvir agora

**Ficheiros:**
- Criar: `backend/.../integrations/spotify/SpotifyClient.java`, `NowPlayingDto.java`
- Criar: `backend/.../integrations/web/NowController.java` (partilhado com a Tarefa 5)
- Criar: testes com WireMock

- [ ] **Passo 1: A chamada**

`GET https://api.spotify.com/v1/me/player/currently-playing` com `Authorization: Bearer <access>`.

Três respostas a tratar, e nenhuma é erro:
- `200` com `is_playing: true` → há música
- `204` (corpo vazio) → não está a tocar nada
- `401` → o token expirou; renovar uma vez e repetir

- [ ] **Passo 2: O endpoint**

`GET /api/v1/now/spotify` → `ApiEnvelope<NowPlayingDto>` ou `404` quando não há nada a tocar ou a conta não está ligada. Cache em memória de 60s: o §9.2 chama-lhe o único dado vivo, mas vivo não é "a cada pedido de cada visitante".

- [ ] **Passo 3: Commit**

---

### Tarefa 5: Strava — última atividade

**Ficheiros:**
- Criar: `backend/.../integrations/strava/StravaClient.java`, `LastActivityDto.java`
- Modificar: `NowController`

- [ ] **Passo 1: A chamada**

`GET https://www.strava.com/api/v3/athlete/activities?per_page=1` com `Authorization: Bearer <access>`. Interessam `name`, `type`, `distance` (metros), `moving_time` (segundos) e `start_date`.

- [ ] **Passo 2: O endpoint**

`GET /api/v1/now/strava` → `ApiEnvelope<LastActivityDto>` ou `404`. Cache de 15 minutos.

- [ ] **Passo 3: Commit**

---

### Tarefa 6: Cartão "AGORA" com as três fontes reais

**Ficheiros:**
- Modificar: `frontend/src/lib/api/client.ts`, `types.ts`, `components/landing/NowCard.tsx`, `components/landing/AboutSection.tsx`, `app/(site)/[locale]/page.tsx`, `lib/i18n/dictionary.ts`

- [ ] **Passo 1: Cliente**

```ts
export function getNowPlaying() {
  return apiFetch<NowPlaying>("/now/spotify", 60);
}

export function getLastActivity() {
  return apiFetch<LastActivity>("/now/strava", 900);
}
```

- [ ] **Passo 2: As linhas**

A linha do Spotify passa a mostrar `artista — título` e o álbum; a do Strava, `tipo distância` e o tempo. Sem ligação (`404`), continuam a dizer "por ligar" — o estado já existe e não muda.

- [ ] **Passo 3: Verificar os três estados**, como nas semanas anteriores: com dados, sem ligação, e com o back-end em baixo.

- [ ] **Passo 4: Commit**

---

### Tarefa 7: Autorizar a sério e verificar ponta a ponta

**Precisa do David.** Esta tarefa não se faz sozinha: as aplicações são criadas nas contas dele e o clique em "Autorizar" é dele.

- [ ] **Passo 1: Criar as aplicações**

- Spotify: `developer.spotify.com/dashboard` → Create app → Redirect URI `http://127.0.0.1:8080/api/v1/admin/oauth/spotify/callback` → guardar Client ID e Client Secret.
- Strava: `strava.com/settings/api` → Authorization Callback Domain `localhost` → guardar Client ID e Client Secret.
- WakaTime: `wakatime.com/settings/api-key`.

- [ ] **Passo 2: Preencher o `.env`** e reiniciar o back-end.

- [ ] **Passo 3: Autorizar**

```bash
# 1. obter o URL (com token de admin)
curl -H "Authorization: Bearer $TOKEN" localhost:8080/api/v1/admin/oauth/spotify/authorize-url
# 2. abrir no browser, autorizar, copiar o ?code= do redirect
# 3. trocar o codigo por tokens
curl -X POST -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
     -d '{"code":"..."}' localhost:8080/api/v1/admin/oauth/spotify/exchange
```

Repetir para o Strava.

- [ ] **Passo 4: Verificar**

`/api/v1/now/spotify` com música a tocar, `/api/v1/now/strava` com a última atividade, e o cartão "AGORA" com as quatro linhas reais. Correr também `WakatimeLiveSyncSmokeTest` com a chave no ambiente.

- [ ] **Passo 5: Fechar** — `PENDENTES.md` 4.4 deixa de ter dados de exemplo; commit e tag.

## Auto-revisão

**Cobertura:** §7.4 (OAuth manual, uma vez, tokens em `integration_oauth_token`, rotação do Strava) → Tarefas 1 a 3 ✓. Spotify e Strava no cartão → Tarefas 4 a 6 ✓. WakaTime só precisa da chave → Tarefa 7 ✓.

**Placeholders:** nenhum. Os endpoints, parâmetros e formas de autenticação foram confirmados contra a documentação oficial dos dois serviços antes de escrever este plano.

**Risco identificado:** a rotação do refresh token do Strava. Se a escrita do token novo falhar, o acesso perde-se e é preciso reautorizar à mão — daí o teste dedicado no Passo 4 da Tarefa 2, que renova duas vezes.
