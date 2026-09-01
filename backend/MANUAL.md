# Manual do back-end

Para quem abre este código e precisa de o mudar. Diz onde as coisas estão, porque estão
assim, e o que parte se forem mexidas sem cuidado.

Spring Boot 3 com Java 21, PostgreSQL 17, Flyway para o esquema, Spring Modulith para as
fronteiras. Cerca de 5000 linhas em 7 módulos.

## Correr e testar

```bash
docker compose up -d --build backend
```

Sobe o Postgres e o back-end. API em `http://localhost:8080`.

Os testes precisam do Docker (levantam Postgres com Testcontainers) e de uma chave:

```bash
cd backend
JWT_SECRET=$(openssl rand -base64 32) ./mvnw verify
```

Sem `JWT_SECRET` todos os `@SpringBootTest` falham com *"Could not resolve placeholder"*.
É de propósito: um segredo com valor por omissão acaba em produção sem ninguém dar por
isso.

Dois testes ficam ignorados sem chaves reais: `GithubLiveSyncSmokeTest` (precisa de
`GITHUB_TOKEN` e `GITHUB_USERNAME`) e `WakatimeLiveSyncSmokeTest` (`WAKATIME_API_KEY`).
São os únicos que falam com as APIs a sério.

## Os sete módulos

Um monólito dividido em módulos, com as fronteiras verificadas **no build**. O
`ModularityTests` falha se um módulo importar do `internal` de outro — não é convenção,
é uma barreira.

| Módulo | Responsabilidade | Depende de |
|---|---|---|
| `portfolio` | Projetos, percurso e stack. O que o site mostra | `shared` |
| `integrations` | GitHub e WakaTime: ler, guardar snapshots, registar sincronizações | `shared` |
| `chat` | Assistente DeepSeek, com o contexto vindo da base de dados | `shared`, `portfolio` |
| `contact` | Formulário, honeypot, limite por IP | `shared` |
| `notification` | Enviar email (Resend), a partir de eventos | `shared` |
| `auth` | Login do administrador, JWT, refresh tokens, e a cadeia de segurança | `shared` |
| `shared` | Envelope de API, rate limiter, IP do cliente | — |

Dentro de cada módulo:

- `domain/` — entidades JPA e repositórios. Visível de fora do módulo.
- `web/` — controladores REST e os DTOs deles.
- `internal/` — tudo o resto. **Nenhum outro módulo pode importar daqui.**
- `events/` — os eventos que este módulo publica, quando os há.

Dois módulos falam de duas maneiras. Por interface, quando um precisa de perguntar algo:
o `chat` chama `PortfolioApi` para construir o contexto. Por evento, quando um só precisa
de avisar: o `contact` publica `ContactSubmittedEvent` e o `notification` ouve, sem que
nenhum conheça o outro.

Os eventos usam `@ApplicationModuleListener`, que corre **depois do commit** e noutra
thread. É por isso que enviar um email não segura o pedido do visitante.

## Onde mexer, por tarefa

**Mudar o que a API devolve numa página** — o DTO em `<módulo>/web/dto/` e o controlador
em `<módulo>/web/`. Os DTOs são `record`, sem lógica.

**Acrescentar um campo à base de dados** — uma migração nova em
`src/main/resources/db/migration/`, com o número seguinte (`V21__...sql`), mais o campo na
entidade. Nunca editar uma migração já aplicada: o Flyway guarda a soma de verificação e
recusa arrancar se ela mudar. O `ddl-auto` está em `validate`, portanto o Hibernate não
cria nada sozinho — se a entidade e a tabela discordarem, a aplicação não arranca.

**Mudar as regras do chatbot** — `chat/internal/PromptBuilder`. As regras estão em texto
no `systemPrompt()`. O conhecimento vem do `PortfolioApi`, não está escrito lá.
O prompt tem cache de 1 hora: em desenvolvimento, reinicia o back-end para o ver mudar.

**Mudar o que se lê do GitHub ou da WakaTime** — `integrations/github/GithubClient` e
`integrations/wakatime/WakatimeClient` para as chamadas; `integrations/sync/*SyncJob` para
o que se faz com a resposta.

**Acrescentar um endpoint de administração** — um controlador em `<módulo>/web/` com o
caminho debaixo de `/api/v1/admin/`. Fica protegido automaticamente: o `SecurityConfig`
exige `ROLE_ADMIN` em tudo o que esteja nesse prefixo. Não é preciso anotar nada.

**Acrescentar uma fonte de dados nova** — implementar `SyncJob` e registá-la como bean. O
`SyncOrchestrator` recolhe todas as implementações; não é preciso mexer nele.

## As regras que não se quebram

**Ler nunca chama a API externa.** Os controladores públicos leem sempre da base de dados.
O GitHub e a WakaTime só são chamados pelos jobs de sincronização. É isto que faz o site
continuar a servir quando uma fonte está em baixo, e há um teste que o prova apagando a
resposta do GitHub.

**Uma leitura incompleta do GitHub é destrutiva, não é só incompleta.** A reconciliação
apaga da base de dados os projetos que não vierem na listagem. Por isso o
`listOwnedRepositories` pagina até ao fim e rebenta se truncar, e o `fetchReadmeMarkdown`
só engole o 404 — devolver `null` numa falha passageira apagava o README guardado.

**Chamadas externas nunca dentro de uma transação.** Uma chamada ao DeepSeek demora até 30
segundos; a sincronização do GitHub faz 2N+2 chamadas. Com o pool a 10 ligações isso
deixava o site inteiro sem base de dados. Por isso há três pares job/store — `ChatStore`,
`GithubSyncStore`, `WakatimeSyncStore`: quem chama a API não é transacional, quem escreve é.

O `store` tem de ser **um bean à parte**. `@Transactional` só vale quando a chamada passa
pelo proxy do Spring, e um método a chamar `this.guardar()` na mesma classe não passa —
fica sem transação nenhuma, em silêncio.

**Falta de dados não é erro.** Sem `WAKATIME_API_KEY` a fonte aparece como *por ligar*, não
como avariada. Sem `LLM_API_KEY` o chat responde que está indisponível. A aplicação arranca
sempre; a única exceção é o `JWT_SECRET`.

**O IP nunca é guardado em claro.** O que vai para a base de dados e para os contadores é
`SHA-256(app.ip-salt + ip)`, feito pelo `ClientIp` no `shared`. Em produção o `IP_SALT`
tem de ser definido: com o valor de desenvolvimento, que está no repositório, o hash não
protege nada.

**Rate limiting conta-se na base de dados**, não em memória — `PersistentRateLimiter`. Em
memória, duas instâncias davam o dobro do limite a quem abusasse. Atenção à transação: o
`tryAcquire` normal é desfeito se quem chama fizer rollback, o que é certo para o formulário
de contacto e errado para o login. Para o login existe `tryAcquireCommitted`, que confirma
na sua própria transação — senão cada tentativa falhada apagava-se a si mesma e o limite
nunca disparava.

## Armadilhas que já custaram tempo

**`WakatimeStatsDto` não é a resposta do `/stats`.** É o agregado do `/summaries`. O
`/stats/last_7_days` é pré-calculado e no plano gratuito devolve `total_seconds: 0` com
`is_up_to_date: true` e `status: ok` — não há erro nenhum, só não há dados.

**Coleções `@ElementCollection` são lazy e `open-in-view` está desligado.** Ler
`languageBytes` fora de uma transação lança `LazyInitializationException`; lê-la em ciclo
faz N+1. Os métodos de listagem do `ProjectRepository` têm `@EntityGraph` por isso.

**`./mvnw test` precisa de `JWT_SECRET`.** Ver acima.

**O `RestClient` precisa de fábrica de pedidos explícita nos testes com WireMock.** Em
produção a auto-configuração trata disso; em teste, sem ela, as ligações falham.

**Um `@WebMvcTest` com repositórios em mock não vê transações.** Havia um teste chamado
`persistsTheQuestionEvenWhenTheModelIsDown` que passava enquanto a produção fazia
exatamente o contrário: sem base de dados real não há rollback para observar. Garantias
transacionais testam-se com `@SpringBootTest` e Testcontainers.

**Sem `@Import(SecurityConfig.class)` um `@WebMvcTest` deixa tudo passar.** Qualquer teste
de "isto está protegido?" passa sem testar nada. Ver o topo do `ChatControllerTest`.

**A consola do Windows corrompe acentos.** JSON acentuado enviado por `curl` chega como
`CertificaÃ§Ã£o`. Usar ficheiro em UTF-8 com `--data-binary`, e confirmar no browser.

## Configuração

Tudo em `src/main/resources/application.yml`, e tudo vem de variáveis de ambiente com o
padrão `${VAR:omissão}`. O `.env` da raiz do repositório alimenta o `docker compose`, e o
`.env.example` diz onde gerar cada chave.

Sem valor por omissão, de propósito: `JWT_SECRET`. Em produção têm de ser definidos
também `IP_SALT`, `DB_PASSWORD` e `GITHUB_WEBHOOK_SECRET` — sem este último o webhook
rejeita tudo, que é o comportamento certo, porque um webhook aberto é um botão de
"sincroniza agora" para o mundo inteiro.
