# CardosOS — Semana 7: CI/CD e integrações — Plano de Implementação

> **Para workers agénticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`).

## Progresso (atualizado 2026-08-19)

- [x] Tarefa 1 — Webhook do GitHub com validação de assinatura (teste não negociável 3) (`c449e10`)
- [x] Tarefa 2 — Webhook dispara a sincronização em background, sem duplicar trabalho (`b3c74a7`)
- [x] Tarefa 3 — Revalidação ISR: a sincronização avisa o Next e o site atualiza-se sem deploy (`5eabaf3`)
- [x] Tarefa 4 — Rate limiter partilhado na base de dados (item 3.4 do `PENDENTES.md`) (`7a3c701`)
- [x] Tarefa 5 — GitHub Actions: testes do back-end e do front-end em cada push (`59c2175`) — **falta confirmar o run: o PAT não tem `Actions: read`**
- [x] Tarefa 6 — GitHub Actions: imagens publicadas no GHCR a partir de `main` (`784223a`) — imagem do front-end verificada em local; o run fica por confirmar pela mesma razão
- [x] Tarefa 7 — WakaTime: cliente, sincronização diária e endpoint público (`7fdef9e`) — sincronização real por verificar, falta `WAKATIME_API_KEY`
- [x] Tarefa 8 — Cartão "AGORA" com dados reais e fontes por ligar assinaladas (`20fe368`)
- [x] Tarefa 9 — Verificação ponta a ponta e fecho (`v0.7.0`)

Execução: inline, tarefa a tarefa, no branch `Developing`. Padrão de cada tarefa: escrever → `./mvnw test` ou `npx tsc --noEmit` → verificar a sério → parar processos → **um commit por tarefa**. No fim: merge para `main` + tag `v0.7.0`.

**Goal:** Um `git push` passa a correr os testes sozinho e a publicar imagens; um push num repositório do David passa a atualizar o site em menos de três minutos sem ninguém tocar em nada.

**Architecture:** O webhook do GitHub entra por `POST /webhooks/github`, valida a assinatura HMAC antes de olhar para o corpo, responde `202` de imediato e manda a sincronização para um executor em background (o GitHub desiste ao fim de 10s). Terminada a sincronização, o back-end chama uma rota do Next que invalida as páginas em cache — é isso que fecha o ciclo "push → site atualizado". O GitHub Actions corre a mesma suíte que corre em local e publica as imagens no GHCR; o passo que falta para produção (Watchtower numa VPS) fica documentado, porque não há servidor.

**Tech Stack:** Spring Boot 4.1 (`javax.crypto.Mac` HMAC-SHA256, `MessageDigest.isEqual`, `SimpleAsyncTaskExecutor`), `JdbcClient` para o rate limiter partilhado, Flyway V11/V12, Next.js 16 (`revalidatePath`, `output: "standalone"`), GitHub Actions, GHCR, WireMock e Testcontainers nos testes.

## Global Constraints

- Um commit por tarefa, mensagens em português.
- `ModularityTests` (`modulith:verify`) tem de continuar a passar.
- Nenhum teste novo pode depender de rede externa. WireMock para HTTP, Testcontainers para a base de dados. A exceção são os *smoke tests* marcados com `@EnabledIfEnvironmentVariable`, que saltam sem chave.
- **`./mvnw test` precisa de `JWT_SECRET` no ambiente** — `application.yml` não lhe dá valor por omissão de propósito. Sem ele, *todos* os `@SpringBootTest` falham com `Could not resolve placeholder 'JWT_SECRET'`. Em local: `$env:JWT_SECRET = "dGVzdGUtc2VjcmV0by1kZS0zMi1ieXRlcy1wYXJhLXRlc3Rlcw=="`.
- Migrações continuam em **V11** e **V12**.
- O build de produção do front-end tem de continuar a passar **sem back-end**.
- Nada de dados inventados na interface: uma fonte por ligar diz que está por ligar (P2 do Documento de Design, e a regra que a Semana 6 tornou verdade).
- Segredos novos vão para o `.env` da raiz, nunca para o repositório: `GITHUB_WEBHOOK_SECRET`, `REVALIDATE_SECRET`, `WAKATIME_API_KEY`.

## Desvios ao Documento Técnico

1. **Sem Watchtower e sem deploy.** O §1263 descreve `push → Actions → GHCR → Watchtower → container reiniciado`. Os três primeiros passos ficam feitos e verificáveis. O último precisa da VPS, que precisa do domínio, que continua por registar desde a Semana 1. O que a Semana 7 entrega é a cadeia até ao GHCR mais o `docker-compose.prod.yml` e o procedimento escritos para o dia em que houver servidor.

2. **O webhook não pode ser entregue pelo GitHub a uma máquina local.** A validação da assinatura, a resposta `202`, o `401` e a sincronização em background são todos testados com assinaturas geradas no teste — que é exatamente o que o GitHub faz. Fica documentado o passo de configuração no GitHub (URL, segredo, eventos `push` e `repository`) para quando existir domínio. **O teste não negociável 3 fica cumprido nesta semana** (era o que faltava da Semana 6).

3. **Spotify e Strava ficam para a Semana 8 ou para quando houver credenciais.** O fluxo OAuth destas duas é manual e uma única vez (§720), mas precisa de um *redirect URI* público e das aplicações criadas nas contas do David — nenhuma das duas coisas existe hoje. O próprio documento (§1401) manda cortar Strava primeiro e Spotify a seguir quando algo derrapa. O cartão "AGORA" passa a dizer que estas fontes estão por ligar, em vez de mostrar os dados de exemplo que mostra hoje.

4. **WakaTime entra com sincronização diária, não com histórico.** O plano gratuito só devolve os últimos 14 dias (§709). A mitigação recomendada — guardar cada janela em `integration_metric` para construir histórico próprio — é o que fica implementado. O histórico em si só existe com o tempo.

5. **Sem `pnpm`.** O §1258 fala em `pnpm install` no job do front-end. O projeto usa `npm` desde a Semana 1 e tem `package-lock.json`; o workflow usa `npm ci`. Trocar de gestor de pacotes numa semana de CI/CD só acrescentaria uma variável ao que se quer estabilizar.

6. **RF-03 e RF-10 continuam por resolver.** A secção "Atividade" (heatmap) e o `StatusStrip` foram removidos no redesenho de 2026-08-13 e estão registados no `PENDENTES.md` 2.1. Esta semana liga o cartão "AGORA" a dados reais, mas não reintroduz componentes removidos — isso é decisão de âmbito, e vai com o acabamento da Semana 8.

## File Structure

| Ficheiro | Responsabilidade |
|---|---|
| `backend/.../integrations/web/GithubWebhookController.java` | Recebe o webhook, valida a assinatura, responde `202`/`401` |
| `backend/.../integrations/internal/WebhookSignatureVerifier.java` | HMAC-SHA256 em tempo constante, isolado para ser testável sozinho |
| `backend/.../integrations/sync/BackgroundSyncRunner.java` | Corre a sincronização fora do pedido, sem empilhar execuções |
| `backend/.../integrations/internal/FrontendRevalidator.java` | Avisa o Next depois de uma sincronização com sucesso |
| `frontend/src/app/api/revalidate/route.ts` | Invalida as páginas em cache quando o back-end pede |
| `backend/.../shared/ratelimit/PersistentRateLimiter.java` | Contagem por chave e janela na base de dados, partilhada entre instâncias |
| `backend/src/main/resources/db/migration/V11__rate_limit.sql` | Tabela `rate_limit_hit` |
| `backend/src/main/resources/db/migration/V12__integration_metric.sql` | Tabela `integration_metric` (WakaTime e futuras métricas) |
| `backend/.../integrations/wakatime/WakatimeClient.java` | Chamada à API do WakaTime |
| `backend/.../integrations/sync/WakatimeSyncJob.java` | `SyncJob` do WakaTime, guarda snapshot e métricas |
| `backend/.../integrations/web/CodingStatsController.java` | `GET /api/v1/stats/coding` |
| `frontend/src/components/landing/NowCard.tsx` | Cartão "AGORA" com dados reais e fontes por ligar |
| `frontend/Dockerfile` | Imagem do front-end para o GHCR |
| `.github/workflows/ci.yml` | Testes em cada push |
| `.github/workflows/publish.yml` | Imagens no GHCR a partir de `main` |
| `docs/DEPLOY.md` | O que falta fazer no servidor, quando existir |

---

### Tarefa 1: Webhook do GitHub com validação de assinatura

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/internal/WebhookSignatureVerifier.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/web/GithubWebhookController.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/web/GithubWebhookControllerTest.java`
- Modificar: `backend/src/main/java/com/cardosos/auth/internal/SecurityConfig.java`
- Modificar: `backend/src/main/resources/application.yml`
- Modificar: `.env` (local, não commitado)

**Interfaces:**
- Produz: `WebhookSignatureVerifier.isValid(byte[] corpo, String cabecalhoAssinatura)` → `boolean`. A Tarefa 2 liga o controlador ao `BackgroundSyncRunner`.

- [ ] **Passo 1: Configuração**

Em `application.yml`, dentro do bloco `github:` que já existe:

```yaml
github:
  webhook-secret: ${GITHUB_WEBHOOK_SECRET:}
```

Sem segredo configurado, o verificador rejeita tudo — é o comportamento seguro. Um webhook aberto a quem passa é um botão de "sincroniza agora" para o mundo inteiro.

No `.env` da raiz: `GITHUB_WEBHOOK_SECRET=` com um valor gerado por `openssl rand -hex 32`.

- [ ] **Passo 2: O verificador**

```java
package com.cardosos.integrations.internal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * §434 do Documento Tecnico: validar X-Hub-Signature-256 (HMAC-SHA256 do corpo com o
 * segredo partilhado) e comparar em tempo constante.
 *
 * A comparacao em tempo constante nao e cerimonia: um equals() normal sai no primeiro
 * byte diferente, e a diferenca de tempo entre "errou no primeiro byte" e "errou no
 * ultimo" chega para descobrir a assinatura byte a byte.
 */
@Component
public class WebhookSignatureVerifier {

    private static final String ALGORITMO = "HmacSHA256";
    private static final String PREFIXO = "sha256=";

    private final String secret;

    WebhookSignatureVerifier(@Value("${github.webhook-secret:}") String secret) {
        this.secret = secret;
    }

    public boolean isValid(byte[] corpo, String cabecalho) {
        // Sem segredo configurado nao se valida nada — e nao se aceita nada.
        if (secret == null || secret.isBlank()) {
            return false;
        }
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO)) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITMO));
            String esperada = PREFIXO + HexFormat.of().formatHex(mac.doFinal(corpo));
            return MessageDigest.isEqual(
                    esperada.getBytes(StandardCharsets.UTF_8),
                    cabecalho.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }
}
```

- [ ] **Passo 3: O controlador**

```java
package com.cardosos.integrations.web;

import com.cardosos.integrations.internal.WebhookSignatureVerifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * §702: responder 202 de imediato e processar em background — o GitHub desiste ao fim
 * de 10 segundos e volta a tentar, o que duplicaria sincronizacoes.
 *
 * O corpo entra como byte[] de proposito: a assinatura e calculada sobre os bytes
 * exatos que o GitHub enviou. Desserializar para um objeto e voltar a serializar mudaria
 * espacos e ordem de campos, e a assinatura deixaria de bater certo.
 */
@RestController
public class GithubWebhookController {

    private static final Set<String> EVENTOS_QUE_SINCRONIZAM = Set.of("push", "repository");

    private final WebhookSignatureVerifier verifier;

    GithubWebhookController(WebhookSignatureVerifier verifier) {
        this.verifier = verifier;
    }

    @PostMapping("/webhooks/github")
    public ResponseEntity<Void> receive(
            @RequestBody byte[] corpo,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String assinatura,
            @RequestHeader(value = "X-GitHub-Event", required = false) String evento) {

        if (!verifier.isValid(corpo, assinatura)) {
            // Nada e lido, nada e processado, nada e registado alem do 401.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (evento != null && EVENTOS_QUE_SINCRONIZAM.contains(evento)) {
            // Tarefa 2 liga aqui o BackgroundSyncRunner.
            return ResponseEntity.accepted().build();
        }

        // ping, e tudo o resto que o GitHub decida mandar: aceite e ignorado.
        return ResponseEntity.accepted().build();
    }
}
```

- [ ] **Passo 4: Deixar o webhook passar na segurança**

Em `SecurityConfig`, a cadeia acaba em `.anyRequest().denyAll()` — sem esta linha o webhook leva `403` antes de chegar ao controlador, e o teste do `401` passaria a testar a coisa errada:

```java
.requestMatchers(HttpMethod.POST, "/webhooks/github").permitAll()
```

Colocar **antes** de `.anyRequest().denyAll()`, junto às outras rotas públicas.

- [ ] **Passo 5: O teste — TESTE NÃO NEGOCIÁVEL 3**

```java
package com.cardosos.integrations.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TESTE NAO NEGOCIAVEL 3 (Documento Tecnico §1365): webhook com assinatura invalida
 * devolve 401 e nao processa nada.
 *
 * Precisa do contexto completo (@SpringBootTest): com @WebMvcTest a seguranca nao carrega
 * e um teste destes devolve 200 onde devia dar 401 — ja aconteceu neste projeto.
 */
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class GithubWebhookControllerTest {

    private static final String SEGREDO = "segredo-de-teste";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("github.webhook-secret", () -> SEGREDO);
    }

    @Autowired
    MockMvc mockMvc;

    private static String assinar(String corpo) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SEGREDO.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(corpo.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void invalidSignatureIsRejected() throws Exception {
        String corpo = "{\"ref\":\"refs/heads/main\"}";

        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .header("X-Hub-Signature-256", "sha256=0000000000000000000000000000000000000000000000000000000000000000")
                        .content(corpo))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingSignatureIsRejected() throws Exception {
        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .content("{\"ref\":\"refs/heads/main\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signatureOfAnotherBodyIsRejected() throws Exception {
        // O ataque obvio: apanhar uma assinatura valida e reutiliza-la noutro corpo.
        String assinaturaDeOutroCorpo = assinar("{\"ref\":\"refs/heads/outra\"}");

        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .header("X-Hub-Signature-256", assinaturaDeOutroCorpo)
                        .content("{\"ref\":\"refs/heads/main\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validSignatureIsAccepted() throws Exception {
        String corpo = "{\"ref\":\"refs/heads/main\"}";

        mockMvc.perform(post("/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-GitHub-Event", "push")
                        .header("X-Hub-Signature-256", assinar(corpo))
                        .content(corpo))
                .andExpect(status().isAccepted());
    }
}
```

- [ ] **Passo 6: Correr**

```bash
./mvnw test -Dtest=GithubWebhookControllerTest
```

Esperado: 4 testes verdes.

- [ ] **Passo 7: Testar o teste**

Trocar `MessageDigest.isEqual(...)` por `esperada.equals(cabecalho)` **não** faz o teste falhar (o resultado é o mesmo, só o tempo muda) — por isso a prova aqui é outra: comentar a linha do `401` no controlador e confirmar que três dos quatro testes falham. Repor a seguir.

- [ ] **Passo 8: Commit**

```bash
git add backend/src .env.example 2>/dev/null; git add backend/src
git commit -m "feat: webhook do GitHub com validacao de assinatura"
```

---

### Tarefa 2: O webhook dispara a sincronização em background

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/BackgroundSyncRunner.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/sync/BackgroundSyncRunnerTest.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/web/GithubWebhookController.java`
- Modificar: `backend/src/test/java/com/cardosos/integrations/web/GithubWebhookControllerTest.java`

**Interfaces:**
- Consome: `SyncOrchestrator.run(SyncSource, TriggerType)` (já existe).
- Produz: `BackgroundSyncRunner.trigger(SyncSource)` → `boolean` (true se arrancou, false se já havia uma a correr).

- [ ] **Passo 1: O corredor**

```java
package com.cardosos.integrations.sync;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * §702: o GitHub tem timeout de 10s, portanto o webhook responde primeiro e sincroniza
 * depois. Dez pushes seguidos disparam dez webhooks; sem guarda, eram dez sincronizacoes
 * a correr ao mesmo tempo sobre a mesma tabela.
 *
 * A guarda e um AtomicBoolean e nao um lock distribuido de proposito: enquanto houver
 * uma instancia, chega. Com varias instancias a pior consequencia sao duas sincronizacoes
 * simultaneas, e essas ja sao idempotentes (SyncIdempotencyTest).
 */
@Component
public class BackgroundSyncRunner {

    private static final Logger log = LoggerFactory.getLogger(BackgroundSyncRunner.class);

    private final SyncOrchestrator orchestrator;
    private final TaskExecutor taskExecutor;
    private final AtomicBoolean aCorrer = new AtomicBoolean(false);

    BackgroundSyncRunner(SyncOrchestrator orchestrator, TaskExecutor taskExecutor) {
        this.orchestrator = orchestrator;
        this.taskExecutor = taskExecutor;
    }

    /** @return true se a sincronizacao arrancou; false se ja havia uma a correr. */
    public boolean trigger(SyncSource source) {
        if (!aCorrer.compareAndSet(false, true)) {
            log.info("Sincronizacao de {} pedida com outra ja a correr — ignorada", source);
            return false;
        }
        taskExecutor.execute(() -> {
            try {
                orchestrator.run(source, TriggerType.WEBHOOK);
            } catch (Exception e) {
                // O orquestrador ja regista a falha no sync_log; aqui so nao se deixa a
                // excecao morrer sem rasto no executor.
                log.warn("Sincronizacao de {} por webhook falhou", source, e);
            } finally {
                aCorrer.set(false);
            }
        });
        return true;
    }
}
```

**Corrigido a 2026-08-19:** o `TaskExecutor` tem de levar `@Qualifier("applicationTaskExecutor")`.
O Spring regista **dois** beans desse tipo (`applicationTaskExecutor` e `taskScheduler`) e, sem o
qualificador, o contexto nem arranca — e o sintoma não é um erro no ficheiro novo, são doze
`@SpringBootTest` a falhar com `Failed to load ApplicationContext`.

- [ ] **Passo 2: Ligar ao controlador**

Substituir o comentário `// Tarefa 2 liga aqui...` por:

```java
        if (evento != null && EVENTOS_QUE_SINCRONIZAM.contains(evento)) {
            backgroundSyncRunner.trigger(SyncSource.GITHUB);
            return ResponseEntity.accepted().build();
        }
```

E acrescentar o campo e o parâmetro no construtor:

```java
    private final BackgroundSyncRunner backgroundSyncRunner;

    GithubWebhookController(WebhookSignatureVerifier verifier, BackgroundSyncRunner backgroundSyncRunner) {
        this.verifier = verifier;
        this.backgroundSyncRunner = backgroundSyncRunner;
    }
```

- [ ] **Passo 3: O teste do corredor**

```java
package com.cardosos.integrations.sync;

import org.junit.jupiter.api.Test;
import org.springframework.core.task.SyncTaskExecutor;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BackgroundSyncRunnerTest {

    /** Orquestrador falso: regista as chamadas em vez de tocar em rede ou base de dados. */
    private static class OrquestradorFalso extends SyncOrchestrator {
        final List<TriggerType> chamadas = new ArrayList<>();

        OrquestradorFalso() {
            super(List.of(), null);
        }

        @Override
        public void run(SyncSource source, TriggerType triggerType) {
            chamadas.add(triggerType);
        }
    }

    @Test
    void triggersTheSyncWithTheWebhookTriggerType() {
        OrquestradorFalso orquestrador = new OrquestradorFalso();
        BackgroundSyncRunner runner = new BackgroundSyncRunner(orquestrador, new SyncTaskExecutor());

        assertThat(runner.trigger(SyncSource.GITHUB)).isTrue();
        assertThat(orquestrador.chamadas).containsExactly(TriggerType.WEBHOOK);
    }

    @Test
    void doesNotPileUpWhenOneIsAlreadyRunning() {
        OrquestradorFalso orquestrador = new OrquestradorFalso();
        // Executor que guarda a tarefa sem a correr: simula uma sincronizacao em curso.
        List<Runnable> pendentes = new ArrayList<>();
        BackgroundSyncRunner runner = new BackgroundSyncRunner(orquestrador, pendentes::add);

        assertThat(runner.trigger(SyncSource.GITHUB)).isTrue();
        assertThat(runner.trigger(SyncSource.GITHUB))
                .as("com uma sincronizacao em curso, a segunda e ignorada")
                .isFalse();
        assertThat(pendentes).hasSize(1);
    }
}
```

`SyncOrchestrator.run` tem de deixar de ser `final` implicitamente — já não é, mas a classe precisa de ser extensível: confirmar que `SyncOrchestrator` é `public class` (é) e que o construtor aceita `List.of()` e `null` (aceita, só guarda os campos).

- [ ] **Passo 4: Acrescentar ao teste do webhook**

No `GithubWebhookControllerTest`, substituir a asserção de `validSignatureIsAccepted` por uma que prove que **só a assinatura válida** chega ao corredor. Acrescentar o campo:

```java
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    com.cardosos.integrations.sync.BackgroundSyncRunner backgroundSyncRunner;
```

E nos testes de rejeição, a seguir ao `andExpect(status().isUnauthorized())`:

```java
        org.mockito.Mockito.verifyNoInteractions(backgroundSyncRunner);
```

E no teste do caminho feliz:

```java
        org.mockito.Mockito.verify(backgroundSyncRunner)
                .trigger(com.cardosos.integrations.sync.SyncSource.GITHUB);
```

Sem isto, "não processa nada" fica por provar — o `401` sozinho não diz que ninguém sincronizou.

- [ ] **Passo 5: Correr e commitar**

```bash
./mvnw test -Dtest='GithubWebhookControllerTest,BackgroundSyncRunnerTest'
git add backend/src
git commit -m "feat: webhook dispara sincronizacao em background sem empilhar"
```

---

### Tarefa 3: Revalidação ISR — a sincronização avisa o Next

**Ficheiros:**
- Criar: `frontend/src/app/api/revalidate/route.ts`
- Criar: `backend/src/main/java/com/cardosos/integrations/internal/FrontendRevalidator.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/internal/FrontendRevalidatorTest.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/sync/SyncOrchestrator.java`
- Modificar: `backend/src/main/resources/application.yml`

**Interfaces:**
- Produz: `FrontendRevalidator.onSyncSucceeded()` — chamado pelo `SyncOrchestrator` depois de uma sincronização com sucesso.

- [ ] **Passo 1: A rota do Next**

```ts
import { revalidatePath } from "next/cache";

// As páginas que dependem de dados sincronizados. A de detalhe leva "page" como tipo
// porque é uma rota dinâmica — sem isso, o Next revalidaria só o layout.
const PAGINAS = ["/", "/projetos", "/experiencia", "/sobre"] as const;

export async function POST(request: Request) {
  const segredo = process.env.REVALIDATE_SECRET;

  // Sem segredo configurado, a rota não existe na prática. Uma rota de invalidação
  // aberta é um convite a apagar a cache do site em ciclo.
  if (!segredo) {
    return new Response(JSON.stringify({ error: "revalidação não configurada" }), { status: 503 });
  }
  if (request.headers.get("x-revalidate-secret") !== segredo) {
    return new Response(JSON.stringify({ error: "não autorizado" }), { status: 401 });
  }

  for (const pagina of PAGINAS) {
    revalidatePath(pagina);
  }
  revalidatePath("/projetos/[slug]", "page");

  return Response.json({ revalidated: true, at: new Date().toISOString() });
}
```

- [ ] **Passo 2: Configuração do back-end**

```yaml
frontend:
  revalidate-url: ${FRONTEND_REVALIDATE_URL:http://localhost:3000/api/revalidate}
  revalidate-secret: ${REVALIDATE_SECRET:}
```

No `.env`: `REVALIDATE_SECRET=` (`openssl rand -hex 32`), e o mesmo valor em `frontend/.env.local` como `REVALIDATE_SECRET=`.

- [ ] **Passo 3: O notificador**

```java
package com.cardosos.integrations.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Fecha o ciclo "push -> site atualizado": sem isto, os dados novos ficavam na base de
 * dados ate a cache do Next expirar sozinha (5 min por pagina).
 *
 * Nunca lanca. Uma sincronizacao bem-sucedida nao pode ser dada como falhada porque o
 * front-end esta em baixo — sao dois sistemas, e o dado ja esta guardado.
 */
@Component
public class FrontendRevalidator {

    private static final Logger log = LoggerFactory.getLogger(FrontendRevalidator.class);

    private final RestClient restClient;
    private final String url;
    private final String secret;

    FrontendRevalidator(RestClient.Builder builder,
                        @Value("${frontend.revalidate-url:}") String url,
                        @Value("${frontend.revalidate-secret:}") String secret) {
        // Corrigido a 2026-08-22: sem requestFactory explicito, o cliente HTTP do JDK
        // falha o POST contra o servidor do Next com "header parser received no bytes".
        this.restClient = builder.requestFactory(new SimpleClientHttpRequestFactory()).build();
        this.url = url;
        this.secret = secret;
    }

    public void onSyncSucceeded() {
        if (url == null || url.isBlank() || secret == null || secret.isBlank()) {
            log.debug("Revalidacao do front-end nao configurada — ignorada");
            return;
        }
        try {
            restClient.post()
                    .uri(url)
                    .header("x-revalidate-secret", secret)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Front-end revalidado");
        } catch (Exception e) {
            log.warn("Nao foi possivel revalidar o front-end: {}", e.getMessage());
        }
    }
}
```

- [ ] **Passo 4: Chamar do orquestrador**

No `SyncOrchestrator`, injetar `FrontendRevalidator` e chamar **só** no caminho de sucesso:

```java
            int items = job.run();
            log.markSuccess(items, Duration.between(start, Instant.now()).toMillis());
            revalidator.onSyncSucceeded();
```

Uma sincronização falhada não muda dados; revalidar aí só apagava cache boa.

**Atenção:** isto muda o construtor do `SyncOrchestrator` de dois para três parâmetros, e
o `OrquestradorFalso` do `BackgroundSyncRunnerTest` (Tarefa 2) estende-o. Atualizar lá o
`super(List.of(), null)` para `super(List.of(), null, null)` na mesma tarefa — o teste
deixa de compilar sem isso, e a mensagem do compilador não aponta para aqui.

- [ ] **Passo 5: O teste**

```java
package com.cardosos.integrations.internal;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThatCode;

class FrontendRevalidatorTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    // O cliente HTTP do JDK rebenta com o WireMock em POST (EOFException). Em producao
    // usa-se o builder auto-configurado do Spring; aqui e preciso o factory explicito.
    private RestClient.Builder builder() {
        return RestClient.builder().requestFactory(new SimpleClientHttpRequestFactory());
    }

    @Test
    void sendsTheSecretHeader() {
        wireMock.stubFor(post(urlEqualTo("/api/revalidate")).willReturn(aResponse().withStatus(200)));

        new FrontendRevalidator(builder(), wireMock.baseUrl() + "/api/revalidate", "segredo")
                .onSyncSucceeded();

        wireMock.verify(postRequestedFor(urlEqualTo("/api/revalidate"))
                .withHeader("x-revalidate-secret", equalTo("segredo")));
    }

    @Test
    void doesNotThrowWhenTheFrontendIsDown() {
        wireMock.stubFor(post(urlEqualTo("/api/revalidate")).willReturn(aResponse().withStatus(500)));

        assertThatCode(() -> new FrontendRevalidator(builder(), wireMock.baseUrl() + "/api/revalidate", "segredo")
                .onSyncSucceeded())
                .as("o front-end em baixo nao pode falhar uma sincronizacao ja guardada")
                .doesNotThrowAnyException();
    }

    @Test
    void doesNothingWhenNotConfigured() {
        new FrontendRevalidator(builder(), "", "").onSyncSucceeded();

        wireMock.verify(0, postRequestedFor(urlEqualTo("/api/revalidate")));
    }
}
```

- [ ] **Passo 6: Verificar a sério**

```bash
docker compose up -d --build backend
npm run dev --prefix frontend
```

Com os dois a correr e `REVALIDATE_SECRET` igual dos dois lados:

1. Abrir `/projetos` e anotar as estrelas de um projeto.
2. Mudar o valor na base de dados:
   `docker exec cardosos-postgres-1 psql -U cardosos -d cardosos -c "update portfolio_project set stars = stars + 100 where slug = 'cardosos';"`
3. Recarregar `/projetos` — ainda mostra o valor antigo (cache).
4. Disparar uma sincronização manual (`POST /api/v1/admin/sync/github` se existir, ou reiniciar o container e esperar pelo cron) e confirmar no log `Front-end revalidado`.
5. Recarregar sem limpar cache nenhuma: o valor novo aparece.

Depois, repor a base de dados com uma sincronização real.

- [ ] **Passo 7: Commit**

```bash
git add backend/src frontend/src
git commit -m "feat: sincronizacao revalida as paginas do Next"
```

---

### Tarefa 4: Rate limiter partilhado na base de dados

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V11__rate_limit.sql`
- Criar: `backend/src/main/java/com/cardosos/shared/ratelimit/PersistentRateLimiter.java`
- Criar: `backend/src/test/java/com/cardosos/shared/ratelimit/PersistentRateLimiterTest.java`
- Modificar: `backend/src/main/java/com/cardosos/contact/internal/RateLimiter.java`
- Modificar: `backend/src/main/java/com/cardosos/chat/internal/ChatRateLimiter.java`
- Modificar: `docs/PENDENTES.md` (item 3.4)

**Interfaces:**
- Produz: `PersistentRateLimiter.tryAcquire(String chave, int limite, Duration janela)` → `boolean`.

- [ ] **Passo 1: A migração**

```sql
-- Contagem de pedidos por chave e janela, partilhada entre instancias.
-- Sem isto, dois containers a correr davam o dobro do limite a quem abusasse (3.4 do
-- PENDENTES.md).
CREATE TABLE rate_limit_hit (
    bucket_key   VARCHAR(160) NOT NULL,
    window_start TIMESTAMPTZ  NOT NULL,
    hits         INTEGER      NOT NULL DEFAULT 0,
    PRIMARY KEY (bucket_key, window_start)
);

CREATE INDEX idx_rate_limit_window ON rate_limit_hit (window_start);
```

- [ ] **Passo 2: O limitador**

```java
package com.cardosos.shared.ratelimit;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Janela fixa, contada na base de dados. Duas instancias partilham a contagem porque
 * partilham a linha: o INSERT ... ON CONFLICT DO UPDATE e atomico e devolve o valor ja
 * incrementado, sem leitura-e-escrita pelo meio (que era onde duas instancias se
 * atropelavam).
 *
 * Janelas alinhadas ao relogio (truncadas), nao deslizantes: o pior caso e o dobro do
 * limite na fronteira de duas janelas. Para 3 contactos/hora e 20 perguntas/hora, isso
 * e irrelevante — e nao precisa de guardar carimbo de cada pedido.
 */
@Component
public class PersistentRateLimiter {

    private static final String SQL = """
            insert into rate_limit_hit (bucket_key, window_start, hits)
            values (:chave, :janela, 1)
            on conflict (bucket_key, window_start)
            do update set hits = rate_limit_hit.hits + 1
            returning hits
            """;

    private final JdbcClient jdbcClient;

    PersistentRateLimiter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** @return true se o pedido pode passar. */
    public boolean tryAcquire(String chave, int limite, Duration janela) {
        Instant inicioDaJanela = inicioDaJanela(Instant.now(), janela);
        Integer hits = jdbcClient.sql(SQL)
                .param("chave", chave)
                .param("janela", java.sql.Timestamp.from(inicioDaJanela))
                .query(Integer.class)
                .single();
        return hits <= limite;
    }

    static Instant inicioDaJanela(Instant agora, Duration janela) {
        long segundos = janela.toSeconds();
        return Instant.ofEpochSecond((agora.getEpochSecond() / segundos) * segundos);
    }

    /** Linhas de janelas passadas nao servem para nada e a tabela nao pode crescer sem fim. */
    @Scheduled(fixedDelay = 3_600_000) // 1 h
    void limparAntigas() {
        jdbcClient.sql("delete from rate_limit_hit where window_start < :corte")
                .param("corte", java.sql.Timestamp.from(Instant.now().minus(Duration.ofDays(1))))
                .update();
    }
}
```

- [ ] **Passo 3: O teste**

```java
package com.cardosos.shared.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class PersistentRateLimiterTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("cardosos");

    @Autowired
    PersistentRateLimiter limiter;

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void allowsUpToTheLimitAndThenBlocks() {
        String chave = "teste-" + UUID.randomUUID();

        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(chave, 3, Duration.ofHours(1)))
                .as("o quarto pedido na mesma janela e bloqueado")
                .isFalse();
    }

    @Test
    void countsAreSharedNotPerInstance() {
        // Duas instancias do limitador sobre a mesma base de dados: e este o cenario que
        // o contador em memoria falhava (3.4 do PENDENTES.md).
        String chave = "partilhado-" + UUID.randomUUID();
        PersistentRateLimiter outraInstancia = new PersistentRateLimiter(jdbcClient);

        assertThat(limiter.tryAcquire(chave, 2, Duration.ofHours(1))).isTrue();
        assertThat(outraInstancia.tryAcquire(chave, 2, Duration.ofHours(1))).isTrue();
        assertThat(outraInstancia.tryAcquire(chave, 2, Duration.ofHours(1)))
                .as("a segunda instancia conta o que a primeira ja gastou")
                .isFalse();
    }

    @Test
    void windowsAreAlignedToTheClock() {
        Instant meio = Instant.parse("2026-08-19T14:37:12Z");

        assertThat(PersistentRateLimiter.inicioDaJanela(meio, Duration.ofHours(1)))
                .isEqualTo(Instant.parse("2026-08-19T14:00:00Z"));
    }

    @Test
    void differentKeysDoNotShareCounts() {
        String a = "a-" + UUID.randomUUID();
        String b = "b-" + UUID.randomUUID();

        assertThat(limiter.tryAcquire(a, 1, Duration.ofHours(1))).isTrue();
        assertThat(limiter.tryAcquire(b, 1, Duration.ofHours(1))).isTrue();
    }
}
```

- [ ] **Passo 4: Ligar os dois consumidores**

`contact/internal/RateLimiter.java` passa a delegar (mantém o nome e a assinatura, por isso o `ContactController` não muda):

```java
package com.cardosos.contact.internal;

import com.cardosos.shared.ratelimit.PersistentRateLimiter;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 3 mensagens por hora e por IP (§437). A contagem passou para a base de dados na
 * Semana 7: em memoria, duas instancias davam 6/hora a quem abusasse.
 */
@Component
public class RateLimiter {

    private static final int MAX_PER_WINDOW = 3;
    private static final Duration WINDOW = Duration.ofHours(1);

    private final PersistentRateLimiter limiter;

    RateLimiter(PersistentRateLimiter limiter) {
        this.limiter = limiter;
    }

    public boolean tryAcquire(String key) {
        return limiter.tryAcquire("contact:" + key, MAX_PER_WINDOW, WINDOW);
    }
}
```

No `ChatRateLimiter`, substituir o mapa `perIp` e o `@Scheduled` de limpeza pelo mesmo padrão, mantendo o limite global como está (esse já vem da base de dados):

```java
    public boolean allowIp(String ipHash) {
        return limiter.tryAcquire("chat-ip:" + ipHash, MAX_PER_HOUR_PER_IP, IP_WINDOW);
    }
```

Confirmar o nome real do método no `ChatController` antes de trocar, e atualizar o comentário de classe que dizia "Nota para a Semana 7".

- [ ] **Passo 5: Correr a suíte toda**

```bash
./mvnw test
```

O `ChatRateLimiterTest` e o `ContactControllerTest` já existem e passam a exercitar o caminho novo — se algum falhar, é porque o comportamento mudou, não porque o teste está velho.

- [ ] **Passo 6: Fechar o item no PENDENTES**

Marcar o 3.4 como corrigido, com o commit, tal como foi feito com o 3.1 na Semana 6.

- [ ] **Passo 7: Commit**

```bash
git add backend/src docs/PENDENTES.md
git commit -m "fix: rate limiter partilhado na base de dados"
```

---

### Tarefa 5: GitHub Actions — testes em cada push

**Ficheiros:**
- Criar: `.github/workflows/ci.yml`

- [ ] **Passo 1: O workflow**

```yaml
name: ci

on:
  push:
    branches: [main, Developing]
  pull_request:
    branches: [main]

jobs:
  backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven
      # Os testes levantam Postgres com Testcontainers — o runner do Ubuntu ja traz
      # Docker, nao e preciso servico nenhum aqui.
      - name: Testes
        working-directory: backend
        env:
          # A aplicacao nao arranca sem isto e todos os @SpringBootTest falhariam com
          # "Could not resolve placeholder 'JWT_SECRET'". E um valor descartavel, so
          # para o contexto de teste subir.
          JWT_SECRET: ${{ secrets.CI_JWT_SECRET || 'dGVzdGUtc2VjcmV0by1kZS0zMi1ieXRlcy1wYXJhLXRlc3Rlcw==' }}
        run: ./mvnw -B verify

  frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: npm
          cache-dependency-path: frontend/package-lock.json
      - name: Instalar
        working-directory: frontend
        run: npm ci
      - name: Tipos
        working-directory: frontend
        run: npx tsc --noEmit
      # O build corre sem back-end de proposito: e a garantia de 2026-08-15, e e assim
      # que vai correr em CI para sempre.
      - name: Build
        working-directory: frontend
        run: npm run build
```

- [ ] **Passo 2: Verificar a sério**

```bash
git add .github/workflows/ci.yml
git commit -m "ci: testes do back-end e do front-end em cada push"
git push origin Developing
gh run watch
```

Esperado: os dois jobs verdes. Se o job do back-end falhar por tempo, confirmar primeiro se é o *download* das imagens do Testcontainers — nesse caso é lentidão do runner, não do código.

- [ ] **Passo 3: Registar o resultado**

Anotar no plano o número do run e o tempo de cada job. Se o job do back-end passar dos 10 minutos, é sinal para dividir a suíte mais tarde (não nesta semana).

---

### Tarefa 6: GitHub Actions — imagens no GHCR

**Ficheiros:**
- Criar: `frontend/Dockerfile`
- Criar: `.github/workflows/publish.yml`
- Criar: `docker-compose.prod.yml`
- Criar: `docs/DEPLOY.md`
- Modificar: `frontend/next.config.ts`

- [ ] **Passo 1: Saída standalone no Next**

Em `next.config.ts`, dentro do objeto de configuração:

```ts
  output: "standalone",
```

Sem isto, a imagem do front-end teria de levar o `node_modules` inteiro — centenas de MB por deploy em vez de dezenas.

- [ ] **Passo 2: Dockerfile do front-end**

```dockerfile
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# O build corre sem back-end: as paginas pre-renderizadas ficam vazias e voltam a
# buscar dados sozinhas com o revalidate. E o que ja acontece em local.
RUN npm run build

FROM node:22-alpine AS runtime
WORKDIR /app
ENV NODE_ENV=production
COPY --from=build /app/.next/standalone ./
COPY --from=build /app/.next/static ./.next/static
COPY --from=build /app/public ./public
EXPOSE 3000
CMD ["node", "server.js"]
```

- [ ] **Passo 3: O workflow de publicação**

```yaml
name: publish

on:
  push:
    branches: [main]

jobs:
  images:
    runs-on: ubuntu-latest
    permissions:
      contents: read
      packages: write
    strategy:
      matrix:
        include:
          - nome: backend
            contexto: ./backend
          - nome: frontend
            contexto: ./frontend
    steps:
      - uses: actions/checkout@v4
      - uses: docker/setup-buildx-action@v3
      - uses: docker/login-action@v3
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      - uses: docker/build-push-action@v6
        with:
          context: ${{ matrix.contexto }}
          push: true
          tags: |
            ghcr.io/davidcardoso04/cardosos-${{ matrix.nome }}:latest
            ghcr.io/davidcardoso04/cardosos-${{ matrix.nome }}:${{ github.sha }}
          cache-from: type=gha
          cache-to: type=gha,mode=max
```

O nome do repositório no GHCR tem de estar em minúsculas — `davidcardoso04`, não `DavidCardoso04`. Com maiúsculas, o push falha com `invalid reference format`.

- [ ] **Passo 4: Compose de produção**

```yaml
# Para a VPS, quando existir. Nao substitui o docker-compose.yml de desenvolvimento:
# aqui nao se constroi nada, puxam-se as imagens que o GitHub Actions publicou.
services:
  postgres:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: cardosos
      POSTGRES_USER: ${DB_USER}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - pgdata:/var/lib/postgresql/data
    restart: unless-stopped

  backend:
    image: ghcr.io/davidcardoso04/cardosos-backend:latest
    env_file: .env
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/cardosos
    depends_on: [postgres]
    restart: unless-stopped

  frontend:
    image: ghcr.io/davidcardoso04/cardosos-frontend:latest
    environment:
      INTERNAL_API_URL: http://backend:8080/api/v1
      REVALIDATE_SECRET: ${REVALIDATE_SECRET}
    depends_on: [backend]
    restart: unless-stopped

  watchtower:
    image: containrrr/watchtower
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock
    # De 2 em 2 min, so os containers deste compose.
    command: --interval 120 --cleanup --label-enable
    restart: unless-stopped

volumes:
  pgdata:
```

- [ ] **Passo 5: `docs/DEPLOY.md`**

Escrever, com os comandos exatos: preparação do servidor (§10.6 do Documento Técnico), Caddy com HTTPS automático, `docker compose -f docker-compose.prod.yml up -d`, e a configuração do webhook no GitHub (Settings → Webhooks → `https://cardosos.dev/webhooks/github`, content type `application/json`, segredo = `GITHUB_WEBHOOK_SECRET`, eventos `push` e `repository`).

Dizer também, sem rodeios, o que **não** está verificado: nada disto correu num servidor, porque não há servidor. O que está verificado é a construção e publicação das imagens.

- [ ] **Passo 6: Verificar a sério**

Build local das duas imagens antes de confiar no CI:

```bash
docker build -t cardosos-frontend-teste ./frontend
docker run --rm -p 3001:3000 -e INTERNAL_API_URL=http://host.docker.internal:8080/api/v1 cardosos-frontend-teste
```

Abrir `http://localhost:3001` e confirmar que o site aparece. Depois, `git push` para `main` **não** — o merge para `main` é só no fim da semana. Para ver o workflow correr agora, acrescentar temporariamente `workflow_dispatch:` ao `on:` e disparar com `gh workflow run publish.yml --ref Developing`.

- [ ] **Passo 7: Commit**

```bash
git add .github frontend/Dockerfile frontend/next.config.ts docker-compose.prod.yml docs/DEPLOY.md
git commit -m "ci: imagens do back-end e do front-end publicadas no GHCR"
```

---

### Tarefa 7: WakaTime — cliente, sincronização e endpoint

**Ficheiros:**
- Criar: `backend/src/main/resources/db/migration/V12__integration_metric.sql`
- Criar: `backend/src/main/java/com/cardosos/integrations/wakatime/WakatimeClient.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/wakatime/WakatimeStatsDto.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/sync/WakatimeSyncJob.java`
- Criar: `backend/src/main/java/com/cardosos/integrations/web/CodingStatsController.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/wakatime/WakatimeClientTest.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/live/WakatimeLiveSyncSmokeTest.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/sync/SyncSource.java`
- Modificar: `backend/src/main/java/com/cardosos/integrations/sync/SyncScheduler.java`
- Modificar: `backend/src/main/resources/application.yml`

**Interfaces:**
- Produz: `GET /api/v1/stats/coding` → `ApiEnvelope<CodingStatsDto>` com `totalSeconds`, `humanReadable` e `languages` (nome + percentagem).

- [ ] **Passo 1: A migração**

```sql
-- Historico proprio de metricas. O plano gratuito da WakaTime so devolve 14 dias (§709);
-- guardar cada janela aqui constroi, com o tempo, o historico que eles nao dao.
CREATE TABLE integration_metric (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source       VARCHAR(32)  NOT NULL,
    metric_key   VARCHAR(64)  NOT NULL,
    metric_value NUMERIC(14,2) NOT NULL,
    unit         VARCHAR(16)  NOT NULL,
    captured_for DATE         NOT NULL,
    captured_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (source, metric_key, captured_for)
);

CREATE INDEX idx_metric_source_date ON integration_metric (source, captured_for DESC);
```

O `UNIQUE` é o que torna a sincronização idempotente: correr duas vezes no mesmo dia atualiza a linha em vez de criar outra.

- [ ] **Passo 2: Configuração**

```yaml
wakatime:
  api-key: ${WAKATIME_API_KEY:}
  base-url: ${WAKATIME_BASE_URL:https://wakatime.com/api/v1}
```

- [ ] **Passo 3: O cliente**

```java
package com.cardosos.integrations.wakatime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * §7.3: a WakaTime autentica com Basic, e a password e a propria chave em base64.
 *
 * Sem chave configurada devolve null em vez de rebentar — o site tem de arrancar sem
 * esta integracao, e o cartao "AGORA" trata o null como "fonte por ligar".
 */
@Component
public class WakatimeClient {

    private final RestClient restClient;
    private final String apiKey;

    WakatimeClient(RestClient.Builder builder,
                   @Value("${wakatime.base-url}") String baseUrl,
                   @Value("${wakatime.api-key:}") String apiKey) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /** @return estatisticas dos ultimos 7 dias, ou null se nao houver chave. */
    public WakatimeStatsDto lastSevenDays() {
        if (!isConfigured()) {
            return null;
        }
        String basic = Base64.getEncoder()
                .encodeToString(apiKey.getBytes(StandardCharsets.UTF_8));
        return restClient.get()
                .uri("/users/current/stats/last_7_days")
                .header("Authorization", "Basic " + basic)
                .retrieve()
                .body(WakatimeStatsDto.class);
    }
}
```

- [ ] **Passo 4: O DTO**

```java
package com.cardosos.integrations.wakatime;

import tools.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WakatimeStatsDto(@JsonProperty("data") Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            @JsonProperty("total_seconds") double totalSeconds,
            @JsonProperty("human_readable_total") String humanReadableTotal,
            List<Language> languages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Language(String name, double percent, @JsonProperty("total_seconds") double totalSeconds) {
    }
}
```

Confirmar o pacote das anotações Jackson usado no projeto (`tools.jackson.*`, Jackson 3) — o `GithubRepoDto` é a referência.

- [ ] **Passo 5: O `SyncJob`**

Acrescentar `WAKATIME` ao enum `SyncSource`, e criar o job com a mesma forma do `GithubSyncJob`: guarda um snapshot `CODING_LAST_7_DAYS` e faz upsert das métricas por linguagem em `integration_metric`. Sem chave, o job devolve `0` e não escreve nada — não é falha, é fonte por ligar.

No `SyncScheduler`, uma entrada nova:

```java
    // Uma vez por dia chega: a janela da WakaTime e de 7 dias e so muda ao dia.
    @Scheduled(cron = "0 30 3 * * *")
    void syncWakatime() {
        orchestrator.run(SyncSource.WAKATIME, TriggerType.SCHEDULED);
    }
```

- [ ] **Passo 6: O endpoint**

`GET /api/v1/stats/coding` lê o snapshot corrente `WAKATIME`/`CODING_LAST_7_DAYS` e devolve `ApiEnvelope`. Sem snapshot: `404` (o cliente do front-end já distingue `404` de inacessível desde a Semana 6, e o cartão mostra "por ligar").

- [ ] **Passo 7: Testes**

`WakatimeClientTest` com WireMock: resposta normal desserializa; sem chave devolve `null` sem sair para a rede (`wireMock.verify(0, getRequestedFor(...))`).

`WakatimeLiveSyncSmokeTest` com `@EnabledIfEnvironmentVariable(named = "WAKATIME_API_KEY", matches = ".+")`, no molde do `GithubLiveSyncSmokeTest`: corre a sincronização real e confirma que ficaram métricas na tabela.

- [ ] **Passo 8: Commit**

```bash
./mvnw test
git add backend/src
git commit -m "feat: integracao WakaTime com metricas diarias"
```

---

### Tarefa 8: Cartão "AGORA" com dados reais

**Ficheiros:**
- Modificar: `frontend/src/components/landing/NowCard.tsx`
- Modificar: `frontend/src/lib/api/client.ts`, `types.ts`
- Modificar: `frontend/src/lib/i18n/dictionary.ts`
- Modificar: `frontend/src/app/page.tsx`

- [ ] **Passo 1: Cliente e tipos**

```ts
export type CodingStats = {
  totalSeconds: number;
  humanReadable: string;
  languages: { name: string; percentage: number }[];
};
```

```ts
export function getCodingStats() {
  return apiFetch<CodingStats>("/stats/coding", 900);
}
```

- [ ] **Passo 2: O cartão**

O `NowCard` deixa de ler `t.now.rows` (dados de exemplo) e passa a receber `coding: ApiResult<CodingStats>`. Três linhas, três estados possíveis, nenhum deles inventado:

- **WakaTime:** com dados, mostra `humanReadable` e as três linguagens com maior percentagem. Com `reason: "missing"` (ainda sem sincronização) ou sem chave, mostra a linha de fonte por ligar. Com `reason: "unreachable"`, o `SourceUnavailable` da Semana 6.
- **Spotify** e **Strava:** linha fixa de "por ligar" — são as duas integrações adiadas (ver Desvios).

Strings novas no dicionário, pt e en:

```ts
    now: {
      notConnected: "por ligar",
      notConnectedHint: "integração agendada",
    },
```

E **apagar** `t.now.rows`, o `t.now.note` de "dados de exemplo" e as linhas falsas do Bicep/8,4 km. Enquanto lá estiverem, o site mostra atividade inventada — exatamente o que a Semana 6 se dedicou a acabar.

- [ ] **Passo 3: Verificar a sério**

Com o back-end a correr e **sem** `WAKATIME_API_KEY`: a capa mostra as três fontes como "por ligar", e nenhuma música nem corrida inventadas.

Com `WAKATIME_API_KEY` definida (se o David a fornecer): sincronizar e confirmar que a linha da WakaTime mostra horas reais.

Com o back-end parado: a linha da WakaTime cai no aviso de fonte indisponível, não em "por ligar" — são coisas diferentes e o cartão tem de as distinguir.

- [ ] **Passo 4: Commit**

```bash
npx tsc --noEmit
git add frontend/src
git commit -m "feat: cartao AGORA com dados reais e fontes por ligar assinaladas"
```

---

### Tarefa 9: Verificação ponta a ponta e fecho

**Resultado da verificação, 2026-08-22:**

- `./mvnw test` — 80 testes, 0 falhas, 2 ignorados (os dois smoke tests que precisam de chaves reais)
- **Os cinco testes não negociáveis, por nome:** `SyncResilienceTest` (1), `GithubClientResilienceTest` (2), `GithubWebhookControllerTest` (3), `SyncIdempotencyTest` (4), `ChatControllerTest` (5) — todos verdes. É esta a semana em que os cinco ficam completos.
- `npx tsc --noEmit` e `npm run build` **com o back-end parado** — ambos a passar
- Ciclo real em local: webhook assinado → `202` → sincronização em background → log `Front-end revalidado`; assinatura inválida → `401` sem sincronizar
- Cache isolada: base de dados a 77 com a página a 77, base de dados a 11 com a página ainda a 77, `POST /api/revalidate` com segredo, página a 11
- Rate limiter partilhado: quota da hora gasta por uma escrita externa (a fazer de segunda instância) → `POST /api/v1/contact` devolveu `429` e não guardou nada
- Imagem do front-end: `docker build ./frontend` e container a responder `200` em `/projetos` com dados reais (301 MB)
- Cartão "AGORA" nos quatro estados: com dados, ainda sem dados, por ligar, indisponível
- Back-end desligado: `/`, `/projetos`, `/experiencia` e `/sobre` mostram o aviso de fonte indisponível
- Lighthouse Accessibility nas seis páginas: **100** em todas, sem auditorias falhadas

**Segunda passagem de validação (2026-08-22), a substituir o "por confirmar" pelo que se conseguiu provar sem acesso ao Actions:**

- `actionlint` sobre `.github/workflows/` — **sem findings** (sintaxe e expressões válidas)
- Os comandos exatos do job `backend` correram em local: `./mvnw -B verify` → 80 testes, 0 falhas, `BUILD SUCCESS`
- Os comandos exatos do job `frontend` correram em local: `npm ci`, `npx tsc --noEmit`, `npm run build` → todos a `0`
- Os dois contextos que o `publish.yml` constrói: `docker build ./backend` e `docker build ./frontend` → ambos a `0`
- Endpoints reconfirmados no container depois de toda a semana: webhook assinado `202`, sem assinatura `401`, `ping` `202` sem sincronizar; `/api/v1/stack` devolve `ETag` e depois `304`; `/api/v1/stats/coding` `404` enquanto não houver dados
- Uso da API da WakaTime conferido contra a documentação oficial: `GET /api/v1/users/current/stats/last_7_days`, `Authorization: Basic <base64(api_key)>`, campos `total_seconds`, `human_readable_total` e `languages[].{name,percent,total_seconds}` — é exatamente o que o `WakatimeClient` e o `WakatimeStatsDto` fazem
- `frontend/.env.local` está coberto pelo `.gitignore` do front-end (`.env*`), confirmado com `git check-ignore`

**Run real do CI (2026-08-23):** a primeira tentativa falhou no job `backend` com `exit code 126` — o
`backend/mvnw` ia com modo `100644` e no runner Linux não é executável. Corrigido no commit `a2caa99`
(bit de execução no índice do git para o `mvnw` e para os `scripts/*.sh`, `.gitattributes` na raiz a forçar
LF, e as ações `checkout`/`setup-java`/`setup-node` de v4 para v5). **Com essa correção o CI ficou verde**,
confirmado pelo David.
**O que continua por confirmar, e porquê:** se o GitHub correu mesmo os workflows e se as imagens chegaram ao GHCR. O PAT do `.env` responde `403` em `/actions/runs`, `/actions/workflows` e `/user/packages` — falta-lhe `Actions: read` (e `read:packages` para listar as imagens). O repositório é privado, por isso a página do Actions também não abre sem sessão iniciada.


- [ ] Suite completa: `./mvnw test`, `npx tsc --noEmit`, `npm run build` **sem back-end**
- [ ] **Os cinco testes não negociáveis passam** — listá-los pelo nome na saída do Maven: `SyncResilienceTest` (1), `GithubClientResilienceTest` (2), `GithubWebhookControllerTest` (3), `SyncIdempotencyTest` (4), `ChatControllerTest` (5). É esta a semana em que os cinco ficam completos.
- [ ] CI verde no GitHub Actions, com o número do run anotado
- [ ] Imagens visíveis no GHCR (`gh api user/packages?package_type=container`)
- [ ] Ciclo `push → webhook → sincronização → revalidação` simulado em local: disparar o webhook com `curl` e assinatura gerada, e confirmar no log `Front-end revalidado` seguido do valor novo no site sem limpar cache
- [ ] Lighthouse nas seis páginas — Accessibility 100, não regredir
- [ ] Atualizar `README.md` e `PENDENTES.md` (3.4 resolvido; teste não negociável 3 cumprido; Spotify/Strava adiados com razão)
- [ ] Commit, merge para `main`, tag `v0.7.0`
- [ ] Confirmar que o push para `main` disparou o workflow `publish` e que as imagens saíram

---

## Auto-revisão

**Cobertura (§1398, Semana 7):**
- GitHub Actions → Tarefa 5 ✓
- GHCR → Tarefa 6 ✓
- Watchtower → **fora de âmbito**, precisa da VPS. Ficheiro de compose e procedimento escritos (Tarefa 6).
- Webhook do GitHub → Tarefas 1 e 2 ✓
- Revalidação ISR → Tarefa 3 ✓
- WakaTime → Tarefa 7 ✓
- Spotify ou Strava → **adiados**, com razão nos Desvios. O critério do documento diz "WakaTime, Spotify **ou** Strava" — uma das três, e é a WakaTime.
- Critério "um push atualiza o site em < 3 min" → provado em local (Tarefa 9); em produção depende do deploy.
- Item 3.4 do `PENDENTES.md` → Tarefa 4 ✓
- Teste não negociável 3, herdado da Semana 6 → Tarefa 1 ✓

**Placeholders:** nenhum. As Tarefas 7 e 8 descrevem o `SyncJob` e o controlador pelo molde de ficheiros existentes (`GithubSyncJob`, `StatsController`) em vez de repetirem código idêntico — o molde está no repositório e é a referência exata.

**Consistência de tipos:** `BackgroundSyncRunner.trigger(SyncSource)` é usado tal e qual na Tarefa 2; `PersistentRateLimiter.tryAcquire(String, int, Duration)` é o mesmo na Tarefa 4 e nos dois consumidores; `getCodingStats()` devolve `ApiResult<CodingStats>` como todos os outros clientes desde a Semana 6.

**Risco identificado:** a Tarefa 4 mexe em dois limitadores que já têm testes verdes. Se algum falhar depois da troca, a causa provável é a janela — a versão em memória começava a contar no primeiro pedido, a nova alinha ao relógio. É mudança de comportamento aceite e documentada, mas um teste que dependa do instante exato tem de ser ajustado, não silenciado.
