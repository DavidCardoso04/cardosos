# CardosOS — Semana 6: Robustez — Plano de Implementação

> **Para workers agênticos:** SUB-SKILL OBRIGATÓRIA: usar superpowers:executing-plans para implementar este plano tarefa a tarefa. Os passos usam sintaxe de checkbox (`- [ ]`).

## Progresso (atualizado 2026-08-19)

- [x] Tarefa 1 — Resilience4j: circuit breaker e retry no GitHub (`08cb884`)
- [x] Tarefa 2 — Teste não negociável 1: sincronização falha, site continua a servir (`0a3d52a`)
- [x] Tarefa 3 — Teste não negociável 4: idempotência de sincronizações (`c5906ee`)
- [x] Tarefa 4 — Estado degradado honesto: o cliente de API distingue "vazio" de "inacessível" (`acbdb96`)
- [x] Tarefa 5 — Front-end mostra a fonte indisponível em vez de mentir (`6187652`)
- [x] Tarefa 6 — ETags nos endpoints públicos (`b8555ab`)
- [x] Tarefa 7 — Healthchecks com estado das dependências (`d804a5d`)
- [x] Tarefa 8 — Backup e restauro, com ciclo testado (`e7f87a9`)
- [x] Tarefa 9 — Verificação ponta a ponta e fecho

Execução: inline, tarefa a tarefa, no branch `Developing`. Padrão de cada tarefa: escrever → `./mvnw test` ou `npx tsc --noEmit` → verificar a sério → parar processos → **um commit por tarefa**. No fim: merge para `main` + tag `v0.6.0`.

**Objetivo:** Provar que o RNF-05 é real — com uma API externa em baixo, o site continua a servir os últimos dados válidos e **diz que o está a fazer**, em vez de fingir que não há nada.

**Arquitetura:** o princípio do §140 já está cumprido — a leitura pública nunca chama o GitHub em tempo real, lê sempre da base de dados. Esta semana acrescenta-se o que falta à volta: proteger as chamadas de fundo com circuit breaker, provar o comportamento com testes, e tornar a degradação **visível** em vez de silenciosa.

**Tech Stack:** Resilience4j (CircuitBreaker + Retry), Spring Actuator (health indicators), ETags via `ShallowEtagHeaderFilter`, `pg_dump`/`pg_restore`, WireMock e Testcontainers (já em uso).

## Os cinco testes não negociáveis (§1361)

São eles que provam que o RNF-05 não é conversa.

| # | Teste | Onde |
|---|---|---|
| 1 | GitHub devolve 500 → snapshot anterior mantém-se, `sync_log` regista `FAILED`, endpoint público continua a servir | Tarefa 2 |
| 2 | Circuit breaker abre após falhas consecutivas e deixa de chamar a API | Tarefa 1 |
| 3 | Webhook com assinatura inválida → 401, sem processamento | **Semana 7** — ver Desvios |
| 4 | Duas sincronizações consecutivas → estado idêntico (idempotência) | Tarefa 3 |
| 5 | Limite diário do chat excedido → 429, sem chamada ao LLM | ✅ **já feito** na Semana 5 (`ChatControllerTest`) |

## Desvios ao Documento Técnico

1. **Teste 3 desce para a Semana 7.** Depende do webhook do GitHub, que o próprio documento agenda para a Semana 7 (§1398). Não é possível testar em Semana 6 uma coisa que só existe depois. O webhook traz consigo revalidação de ISR e configuração no GitHub, que pertencem ao pacote de CI/CD — separá-lo só para antecipar um teste tornaria as duas semanas piores. **A Semana 6 fecha com 4 dos 5 testes, e o quinto entra como primeira tarefa do plano da Semana 7.**

2. **Backups testados em local, sem R2 nem cifra.** O critério pede "restauro de backup testado com sucesso". Os scripts de dump e restauro são escritos e o **ciclo completo é testado a sério** contra o Postgres do Docker: dados reais → dump → apagar → restaurar → confirmar que voltaram. Fica documentado para quando houver VPS: agendamento por cron, cifra e envio para o Cloudflare R2. Sem servidor, essas três partes não têm onde correr.

3. **Sem fail2ban.** Precisa da VPS. Fica no `PENDENTES.md` com o resto do que depende do deploy.

4. **Sem Caffeine.** O §277 indica-o para cache. O único cache real do projeto — o system prompt do chat — já foi resolvido na Semana 5 com um campo `volatile` de dez linhas. Acrescentar a biblioteca agora seria para nada.

## Restrições globais

- Um commit por tarefa, mensagens em português.
- `modulith:verify` tem de continuar a passar.
- **P2 do Documento de Design:** um bloco nunca desaparece por a API falhar — mostra o último valor conhecido com indicador de estado degradado. Esta semana é onde isso passa a ser verdade no front-end.
- Nenhum teste novo pode depender de rede externa. WireMock para HTTP, Testcontainers para a base de dados.
- Migrações continuam em **V11**, se forem precisas.
- O build de produção do front-end tem de continuar a passar **sem back-end** (regressão corrigida a 2026-08-15).

---

### Tarefa 1: Resilience4j — circuit breaker e retry no GitHub

**Ficheiros:**
- Modificar: `backend/pom.xml`
- Modificar: `backend/src/main/resources/application.yml`
- Modificar: `backend/src/main/java/com/cardosos/integrations/github/GithubClient.java`
- Criar: `backend/src/test/java/com/cardosos/integrations/github/GithubClientResilienceTest.java`

**Interfaces:**
- Produz: as chamadas ao GitHub passam a estar protegidas. O `SyncOrchestrator` continua a ver uma exceção quando falha — o que muda é que, com o disjuntor aberto, a exceção chega **sem** a chamada ter saído para a rede.

- [ ] **Passo 1: Dependências**

```xml
<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-spring-boot3</artifactId>
    <version>2.2.0</version>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

O `resilience4j-spring-boot3` continua a ser o artefacto certo para o Spring Boot 4 — não existe um `-boot4`. Se o arranque falhar por incompatibilidade, confirmar a versão mais recente antes de assumir que a biblioteca não serve.

O `starter-aop` é obrigatório: sem ele as anotações são ignoradas **em silêncio** — o código compila, o teste de resiliência falha, e a causa não é nada óbvia.

- [ ] **Passo 2: Configuração**

```yaml
resilience4j:
  circuitbreaker:
    instances:
      github:
        sliding-window-type: COUNT_BASED
        sliding-window-size: 10
        minimum-number-of-calls: 5
        failure-rate-threshold: 50
        wait-duration-in-open-state: 60s
        permitted-number-of-calls-in-half-open-state: 2
        automatic-transition-from-open-to-half-open-enabled: true
  retry:
    instances:
      github:
        max-attempts: 3
        wait-duration: 1s
        exponential-backoff-multiplier: 2
```

`minimum-number-of-calls: 5` evita que uma falha isolada abra o disjuntor. `wait-duration-in-open-state: 60s` é curto de propósito: a sincronização corre de 6 em 6h, portanto o disjuntor tem de estar fechado quando a próxima chegar.

- [ ] **Passo 3: Anotar o cliente**

Em `GithubClient`, nos métodos que chamam a rede (`listRepositories`, `fetchLanguages`):

```java
@CircuitBreaker(name = "github")
@Retry(name = "github")
public List<GithubRepoDto> listRepositories() { ... }
```

**A ordem importa:** o Resilience4j aplica `Retry` por fora do `CircuitBreaker`, portanto três tentativas do mesmo pedido contam como **uma** falha para o disjuntor. É o comportamento certo.

O `fetchReadmeMarkdown` **fica sem anotação**, de propósito: já engole exceções e devolve `null`, porque um repo sem README é estado válido. Como nunca deixa passar uma falha, o disjuntor ali seria decorativo.

- [ ] **Passo 4: Teste não negociável 2**

```java
@Test
void circuitBreakerOpensAndStopsCallingTheApi() {
    wireMock.stubFor(get(urlPathEqualTo("/user/repos")).willReturn(aResponse().withStatus(500)));

    for (int i = 0; i < 5; i++) {
        assertThatThrownBy(() -> client.listRepositories()).isInstanceOf(Exception.class);
    }

    int chamadasAntes = wireMock.getAllServeEvents().size();
    assertThatThrownBy(() -> client.listRepositories())
            .isInstanceOf(CallNotPermittedException.class);

    // com o disjuntor aberto, a chamada NAO chega a sair para a rede
    assertThat(wireMock.getAllServeEvents()).hasSize(chamadasAntes);
}
```

A última asserção é o ponto todo: não basta lançar exceção, tem de **não chamar**. Um teste que só verificasse a exceção passaria com o disjuntor desligado.

Precisa do contexto do Spring (as anotações são AOP), portanto `@SpringBootTest` com `@DynamicPropertySource` a apontar para o WireMock, como no `GithubSyncJobIntegrationTest`.

- [ ] **Passo 5: Correr e commitar**

```bash
cd backend && ./mvnw test
git commit -m "feat: circuit breaker e retry nas chamadas ao GitHub"
```

---

### Tarefa 2: Teste não negociável 1 — a sincronização falha, o site continua a servir

**Ficheiros:**
- Criar: `backend/src/test/java/com/cardosos/integrations/sync/SyncResilienceTest.java`

> Este teste pode passar à primeira. Se passar, é **boa notícia**: significa que o desenho das Semanas 1 e 2 já era resiliente. O valor está em ficar provado e protegido contra regressões, não em escrever código novo.

- [ ] **Passo 1: O teste**

`@SpringBootTest` com Testcontainers e WireMock:

1. Primeira sincronização com o GitHub a responder bem → projetos na base de dados
2. Guardar o estado (contagem, `stars`, `capturedAt` do snapshot)
3. Segunda sincronização com o GitHub a devolver **500**
4. Verificar:

```java
assertThat(projectRepository.findAll()).hasSize(estadoAnterior.size());
assertThat(syncLogRepository.findFirstBySourceAndStatusOrderByStartedAtDesc("GITHUB", "FAILED")).isPresent();
assertThat(snapshotRepository.findFirstBySourceAndKindAndCurrentTrue("GITHUB", "REPOSITORIES"))
        .get().extracting(IntegrationSnapshot::getCapturedAt).isEqualTo(capturaOriginal);
```

Nenhum projeto apagado, nenhum esvaziado, e o snapshot corrente continua a ser o da **primeira** sincronização.

**Atenção ao disjuntor da Tarefa 1:** cinco falhas seguidas abrem-no e o teste passaria a medir o disjuntor em vez do que quer medir. Usar propriedades próprias no teste (`minimum-number-of-calls` alto) para isolar.

- [ ] **Passo 2: Commit**

---

### Tarefa 3: Teste não negociável 4 — idempotência

**Ficheiros:**
- Criar: `backend/src/test/java/com/cardosos/integrations/sync/SyncIdempotencyTest.java`

- [ ] **Passo 1: O teste**

Duas sincronizações com exatamente a mesma resposta têm de deixar o estado idêntico:

```java
orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);
var depoisDaPrimeira = estadoAtual();

orchestrator.run(SyncSource.GITHUB, TriggerType.MANUAL);
assertThat(estadoAtual()).isEqualTo(depoisDaPrimeira);
```

Comparar por um `record` com os campos que interessam (`id`, `slug`, `stars`, `featured`, `sortOrder`) — **não** pelo `equals` da entidade JPA, que compara por identidade e passaria sempre, mesmo com duplicação.

Cobre três coisas: não duplica linhas, não recria `id`, e os campos editoriais sobrevivem. O `ProjectEditorialTest` já cobre uma sincronização; este cobre duas seguidas, que é onde a idempotência se parte.

- [ ] **Passo 2: Commit**

---

### Tarefa 4: O cliente de API distingue "vazio" de "inacessível"

**Ficheiros:**
- Modificar: `frontend/src/lib/api/client.ts`, `types.ts`
- Modificar: todas as páginas e o `layout.tsx`

> **É esta a correção do item 3.1 do `PENDENTES.md`.** Hoje o `apiFetch` devolve `null` tanto para 404 como para falha de rede, e por isso o site diz "Sem projetos visíveis ainda" quando o back-end está em baixo — o que é falso.

- [ ] **Passo 1: O tipo**

```ts
export type ApiResult<T> =
  | { ok: true; data: T; syncedAt: string | null }
  | { ok: false; reason: "missing" | "unreachable" };
```

- [ ] **Passo 2: `apiFetch` devolve o tipo novo**

```ts
async function apiFetch<T>(path: string, revalidateSeconds: number): Promise<ApiResult<T>> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}${path}`, { next: { revalidate: revalidateSeconds } });
  } catch (cause) {
    console.warn(`[api] ${path} inacessível`, cause);
    return { ok: false, reason: "unreachable" };
  }
  if (res.status === 404) return { ok: false, reason: "missing" };
  if (!res.ok) {
    console.warn(`[api] ${path} respondeu ${res.status}`);
    return { ok: false, reason: "unreachable" };
  }
  const envelope = await res.json();
  return { ok: true, data: envelope.data, syncedAt: envelope.meta?.syncedAt ?? null };
}
```

**Continua a nunca lançar** — a garantia de 2026-08-15 mantém-se, e com ela o build sem back-end.

- [ ] **Passo 3: Atualizar quem chama**

O `tsc` é o que garante que nenhuma ficou por converter. Não avançar enquanto não estiver limpo.

- [ ] **Passo 4: Commit**

---

### Tarefa 5: O front-end mostra a fonte indisponível

**Ficheiros:**
- Criar: `frontend/src/components/layout/SourceUnavailable.tsx`
- Modificar: `ProjectsSection`, `ProjectsIndex`, `ExperienceSection`, `ExperienceDetail`, `StackSection`, `AboutDetail`
- Modificar: `frontend/src/lib/i18n/dictionary.ts`

- [ ] **Passo 1: O componente**

Segue o §5 do Documento de Design — ícone, cor **e** texto, nunca só cor:

```tsx
export function SourceUnavailable({ source }: { source: string }) {
  const { t } = useLocale();
  return (
    <p className="flex items-center gap-2 font-mono text-mono-data text-fault">
      <span aria-hidden="true">○</span>
      {t.states.unavailable.replace("{source}", source)}
    </p>
  );
}
```

Strings — pt: `"{source} indisponível · o site não conseguiu ler esta secção"`; en: `"{source} unavailable · the site could not read this section"`.

- [ ] **Passo 2: Cada secção distingue os dois casos**

```tsx
{!result.ok && result.reason === "unreachable" ? (
  <SourceUnavailable source="github" />
) : projects.length === 0 ? (
  <p>{t.projects.empty}</p>
) : (
  <ProjectGrid ... />
)}
```

A diferença que interessa: **"não há projetos" e "não consegui ler os projetos" deixam de ser a mesma frase.**

- [ ] **Passo 3: Verificar a sério — é este o teste da semana no front-end**

```bash
docker compose stop backend
```

Com o front-end a correr, abrir `/`, `/projetos`, `/experiencia` e `/sobre` e confirmar que **cada secção diz que a fonte está indisponível**, em vez de dizer que não há nada. Religar e confirmar que volta ao normal.

- [ ] **Passo 4: Commit**

---

### Tarefa 6: ETags nos endpoints públicos

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/shared/config/EtagConfig.java`
- Criar: `backend/src/test/java/com/cardosos/shared/config/EtagTest.java`

- [ ] **Passo 1: O filtro**

```java
@Bean
FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
    var registration = new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
    // So nos endpoints de leitura publica. Nunca em /chat (respostas sempre
    // diferentes, o ETag so gastaria CPU) nem em /admin (dados por sessao).
    registration.setUrlPatterns(List.of("/api/v1/projects/*", "/api/v1/experience", "/api/v1/stack"));
    return registration;
}
```

O `ShallowEtagHeaderFilter` calcula o hash do corpo **já gerado** — poupa largura de banda, não trabalho de servidor. É a escolha proporcional: o trabalho pesado já é evitado pelo `revalidate` do Next.

- [ ] **Passo 2: Teste**

Primeiro pedido devolve `200` com cabeçalho `ETag`; segundo com `If-None-Match` devolve `304` e corpo vazio.

- [ ] **Passo 3: Commit**

---

### Tarefa 7: Healthchecks com estado das dependências

**Ficheiros:**
- Criar: `backend/src/main/java/com/cardosos/integrations/internal/SyncHealthIndicator.java`
- Modificar: `backend/src/main/resources/application.yml`

- [ ] **Passo 1: Indicador próprio**

O `/actuator/health` já cobre a base de dados. Falta o que é específico deste sistema: a última sincronização com sucesso.

**Regra deliberada: nunca pôr a aplicação a `DOWN` por dados velhos.** Um `DOWN` faria o Docker reiniciar o container ou o balanceador tirá-lo de serviço — quando o serviço está perfeitamente capaz de servir os últimos dados válidos. Seria transformar degradação graciosa em indisponibilidade, o oposto do RNF-05.

Devolve `UP` com um detalhe `lastSuccessfulSync` e um estado `live`/`stale`, calculado como no `SystemStatusController`.

- [ ] **Passo 2: Expor detalhes**

```yaml
management:
  endpoint:
    health:
      show-details: when-authorized
```

- [ ] **Passo 3: Verificar e commitar**

---

### Tarefa 8: Backup e restauro, com ciclo testado

**Ficheiros:**
- Criar: `scripts/backup.sh`, `scripts/restore.sh`
- Criar: `docs/RESTAURO.md`

- [ ] **Passo 1: Scripts**

`backup.sh` — `pg_dump -Fc` com data no nome, e limpeza de dumps com mais de 30 dias.

`restore.sh` — recebe o ficheiro, **pede confirmação explícita** antes de escrever, e usa `pg_restore --clean --if-exists`. A confirmação não é cerimónia: é um comando que apaga dados, e um erro de dedo no argumento seria irreversível.

- [ ] **Passo 2: Testar o ciclo completo a sério**

Não basta correr o dump. O critério da semana diz *restauro testado com sucesso*.

**Corrigido a 2026-08-19:** o ciclo corre numa base de dados descartável, não na que está
em uso. É a mesma prova — o restauro escreve por cima de tabelas já povoadas — sem pôr os
dados reais na mão de um erro de dedo:

```bash
docker compose up -d
bash scripts/backup.sh
docker exec cardosos-postgres-1 psql -U cardosos -d postgres -c "CREATE DATABASE cardosos_restore_test;"
DB_NAME=cardosos_restore_test bash scripts/restore.sh backups/<ficheiro> --sim
docker exec cardosos-postgres-1 psql -U cardosos -d cardosos_restore_test -c "TRUNCATE portfolio_experience;"
DB_NAME=cardosos_restore_test bash scripts/restore.sh backups/<ficheiro> --sim
docker exec cardosos-postgres-1 psql -U cardosos -d cardosos_restore_test -c "SELECT count(*) FROM portfolio_experience;"
docker exec cardosos-postgres-1 psql -U cardosos -d postgres -c "DROP DATABASE cardosos_restore_test;"
```

Tem de devolver **5**. Se não devolver, o backup não presta e a tarefa não está feita.

- [ ] **Passo 3: Documentar o que falta para produção**

Em `docs/RESTAURO.md`: o procedimento passo a passo, e a lista explícita do que **não** está feito por não haver servidor — cron, cifra (`age` ou `gpg`) e envio para o Cloudflare R2.

- [ ] **Passo 4: Commit**

---

### Tarefa 9: Verificação ponta a ponta e fecho

**Resultado da verificação, 2026-08-19:**

- `./mvnw test` — 58 testes, 0 falhas, 1 ignorado (o smoke test que precisa de `GITHUB_TOKEN`)
- Os quatro testes não negociáveis desta semana, por nome: `GithubClientResilienceTest` (2), `SyncResilienceTest` (1), `SyncIdempotencyTest` (1), `ChatControllerTest` (6) — todos verdes
- `npx tsc --noEmit` e `npm run build` **com o back-end parado** — ambos a passar, 17 páginas pré-renderizadas
- Back-end desligado, as quatro rotas (`/`, `/projetos`, `/experiencia`, `/sobre`) mostram o aviso de fonte indisponível; a religar, voltam aos dados reais
- Ciclo de backup e restauro: dump → base de dados descartável → `TRUNCATE` → restauro → 5 experiências, 4 projetos, 13 itens de stack
- Lighthouse Accessibility nas seis páginas (`/`, `/projetos`, `/projetos/cardosos`, `/experiencia`, `/sobre`, `/contacto`): **100** em todas, sem auditorias falhadas
- ETag verificado no container: `200` com `ETag`, depois `304` com corpo vazio; `/api/v1/system/status` sem `ETag`
- `/actuator/health` anónimo devolve só `{"status":"UP"}`; com token de admin mostra `sync` → `state: stale`, `githubCircuitBreaker: CLOSED`


- [ ] Suite completa: `./mvnw test`, `npx tsc --noEmit`, `npm run build` **sem back-end**
- [ ] **Os quatro testes não negociáveis desta semana passam** — listá-los pelo nome na saída do Maven, não assumir
- [ ] Percurso no browser com o back-end **desligado**: cada secção diz que a fonte está indisponível
- [ ] Religar e confirmar que volta ao normal
- [ ] Ciclo de backup e restauro (Tarefa 8, Passo 2)
- [ ] Lighthouse nas seis páginas — Accessibility 100, não regredir
- [ ] Atualizar `README.md` e `PENDENTES.md` (item 3.1 resolvido; RNF-05 provado)
- [ ] Commit, merge para `main`, tag `v0.6.0`

---

## Auto-revisão

**Cobertura (§12, Semana 6):**
- Resilience4j → Tarefa 1 ✓
- ETags → Tarefa 6 ✓
- Testes com Testcontainers e WireMock → Tarefas 1, 2, 3 ✓
- Healthchecks → Tarefa 7 ✓
- Backups → Tarefa 8 ✓
- fail2ban → **fora de âmbito**, precisa da VPS. Documentado nos Desvios.
- Critério "os 5 testes não negociáveis passam" → 4 dos 5 nesta semana; o terceiro vai com o webhook na Semana 7, com a razão documentada.
- Critério "restauro testado com sucesso" → Tarefa 8, Passo 2 ✓

**O que esta semana corrige do `PENDENTES.md`:** item 3.1 — o site mente quando o back-end está em baixo. Tarefas 4 e 5.

**Placeholders:** nenhum.

**Risco identificado:** o disjuntor da Tarefa 1 interfere com os testes das Tarefas 2 e 3, que precisam de provocar falhas repetidas. Está assinalado na Tarefa 2 — usar propriedades próprias no teste para isolar.
