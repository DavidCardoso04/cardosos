# CardosOS — Pendentes, erros conhecidos e coisas em falta

Estado em **2026-08-16**, fim da Semana 4 (tag `v0.4.0`). Semanas 1 a 4 feitas; 5 a 8 por fazer.

Este ficheiro existe para nada ficar só na cabeça de quem esteve a trabalhar. Cada entrada diz o que está mal, porquê, e o que é preciso para resolver.

---

## 1. Bloqueios externos — não se resolvem com código

### 1.1 Domínio `cardosos.dev` não registado
**Impacto:** alto. Trava o deploy em produção, o HTTPS, o SPF/DKIM/DMARC e o webhook do GitHub.

A Semana 1 dava como entregável "VPS provisionada, Caddy com HTTPS, `cardosos.dev` no ar". Nunca foi feito — o projeto só correu em local até hoje. O plano da Semana 1 tem os comandos exatos na Tarefa 8.

**Consequências que já se sentem:**
- O Resend só consegue enviar de `onboarding@resend.dev` para o email da própria conta. Emails reais podem cair no spam.
- Sem os registos DNS, o critério da Semana 4 "Resend com SPF/DKIM/DMARC" fica por cumprir.
- O CORS em `SecurityConfig` só permite `http://localhost:3000`; falta acrescentar o domínio.

### 1.2 Conta Meta restringida — sem segundo canal de notificação
**Impacto:** médio. É requisito **"Should"** (RF-05), não "Must".

O David escolheu WhatsApp para as notificações de contacto. Ao criar o portefólio de negócio exigido pela WhatsApp Cloud API, a Meta bloqueou — a conta Facebook dele está restringida de funcionalidades de negócio. Não há solução por código.

**Alternativas, se se quiser retomar:**
- Recurso junto da Meta (lento, resultado incerto)
- **Telegram** ou **Discord** — ambos previstos no RF-05, sem bloqueios, ~2 min de configuração
- O `NotificationListeners` já aceita notificadores independentes, portanto acrescentar um canal é escrever uma classe e injetá-la. Nada em `contact` ou no formulário muda.

### 1.3 `rehype-shiki` bloqueado pela política npm
**Impacto:** baixo, cosmético.

Os blocos de código do README dos projetos aparecem sem realce de sintaxe. O pacote traz `vscode-textmate` como dependência git, e o npm desta máquina recusa pacotes git (`EALLOWGIT`).

**Alternativas:** `@shikijs/rehype` (verificar se evita a dependência git), ou realce no servidor com outra biblioteca.

---

## 2. Erros conhecidos e comportamentos incorretos

### 2.1 O site mente quando o back-end está em baixo
**Impacto:** alto conceptualmente — contradiz o argumento central do projeto.
**Onde:** `frontend/src/lib/api/client.ts`, mais os componentes que mostram estados vazios.

Com o back-end inacessível, a landing e o `/projetos` mostram **"Sem projetos visíveis ainda."** — o que é falso. Projetos há; o que falhou foi a API.

O Documento de Design (§5, P2) pede o oposto: `○ github indisponível · valores de 30 jul`, com o último valor conhecido esbatido.

**Porque está assim:** o `apiFetch` devolve `null` tanto para "não existe" (404) como para "não cheguei lá" (rede em baixo). Quem consome não consegue distinguir.

**Como resolver:** trocar o retorno por um tipo discriminado, algo como `{ ok: true, data } | { ok: false, reason: "missing" | "unreachable" }`, e usar o `reason` para escolher a mensagem. Toca em todos os sítios que chamam a API. **É trabalho da Semana 6 (Robustez)** — está no âmbito dela, não é um esquecimento.

### 2.2 Quatro eventos por completar na base de dados
**Impacto:** por determinar. Merece investigação antes da Semana 6.

```sql
SELECT event_type, count(*) FROM event_publication WHERE completion_date IS NULL;
-- com.cardosos.integrations.events.RepoSyncedEvent | 4
```

Quatro `RepoSyncedEvent` nunca foram dados como processados. O Spring Modulith volta a publicá-los a cada arranque, o que significa que a projeção corre outra vez sem necessidade.

**Suspeita:** sobras da altura em que o `ProjectProjectionUpdater` rebentava com `LazyInitializationException` (corrigido a 2026-08-15). Nos logs de teste ainda aparece `Application exception overridden by rollback exception` neste listener.

**A fazer:** perceber se são históricos ou se continuam a acumular. Se forem históricos, limpar. Se acumulam, é um bug ativo.

### 2.3 `champeons` perdeu o destaque sem explicação
**Impacto:** baixo. Provavelmente erro humano, não do produto.

A meio da sessão de 2026-08-16, o projeto `champeons` deixou de estar marcado como destacado, tendo sido marcado pouco antes.

**O que se sabe:** o teste `preservesEditorialFieldsOnUpdate` (`ProjectProjectionUpdaterTest`) prova, com Postgres real e o evento verdadeiro, que a sincronização **não** apaga o campo. E o `cardosos`, marcado na mesma altura, sobreviveu.

**Conclusão honesta:** o mais provável é ter sido desmarcado à mão numa das muitas interações de teste no browser. Fica registado como incerteza, não como causa apurada. Se voltar a acontecer sem intervenção humana, é bug a sério.

### 2.4 `notified_at` nunca é escrito
**Impacto:** baixo hoje, relevante na Semana 6.
**Onde:** `backend/.../contact/domain/ContactMessage.java:58`

O método `markNotified()` existe mas ninguém lhe chama — a coluna `notified_at` da tabela `contact_message` está sempre a `NULL`.

**Porquê:** o `NotificationListeners` vive no módulo `notification`, que não tem acesso a `contact.domain` (só a `contact.events`, que é a interface nomeada). Marcar exigiria um evento de volta, tipo `ContactNotifiedEvent`.

Só vale a pena quando houver retentativas de notificação — ou seja, na Semana 6. Até lá é uma coluna morta, assinalada aqui para não passar por esquecimento.

### 2.5 Rate limiter não sobrevive a mais do que uma instância
**Impacto:** nenhum hoje, bloqueante na Semana 7.
**Onde:** `backend/.../contact/internal/RateLimiter.java`

A contagem é um `ConcurrentHashMap` em memória. Com duas instâncias da aplicação, cada uma conta as suas e o limite real passa a ser o dobro. Está documentado no próprio ficheiro.

**Quando resolver:** quando o CI/CD da Semana 7 puser mais do que uma instância a correr. Aí precisa de estado partilhado (Redis, ou a base de dados).

---

## 3. Código órfão — existe mas ninguém usa

Nada disto parte o build. Está aqui para se decidir entre reaproveitar ou apagar, em vez de apodrecer.

| Ficheiro | Situação |
|---|---|
| `components/stats/ContributionHeatmap.tsx` | Construído e testado na Semana 3. O redesenho tirou a secção "Atividade" da landing. Não é importado por ninguém. |
| `components/stats/StatCard.tsx` | Igual ao anterior. |
| `lib/api/client.ts` → `getGithubStats()` | Não é chamado em lado nenhum do front-end. O endpoint `/stats/github` do back-end continua a funcionar. |
| `app/api/proxy/system-status/route.ts` | A rota existe, mas o `StatusStrip` que a consumia foi apagado no redesenho. |

**Decisão pendente:** o heatmap de contribuições era um dos entregáveis da Semana 3 e desapareceu com o redesenho. Ou volta numa secção do novo desenho, ou os ficheiros saem. Deixar assim é o pior dos dois.

---

## 4. Dados de exemplo por substituir antes de publicar

### 4.1 Experiência profissional é fictícia
**Onde:** `frontend/src/lib/data/experience.ts`

As três entradas (Sistemas Atlântico, Norvia IT Services, Datalis) vieram do mockup de desenho e **são inventadas**. Aparecem na capa e em `/experiencia`, e alimentam o contador `4a8m` do nav.

**Crítico:** isto não pode ir para o ar como está. É um portfólio profissional com percurso falso.

### 4.2 Cartão "AGORA" com dados inventados
**Onde:** `frontend/src/lib/i18n/dictionary.ts` → `now.rows`

Mostra Spotify, WakaTime e Strava com valores fixos ("Bicep — Glue", "14h 22m", "Corrida 8,4 km"). Está assinalado na interface com a nota *"dados de exemplo · ligam-se às APIs reais numa fase posterior"*.

As integrações chegam na Semana 7 (WakaTime, Spotify ou Strava). Até lá, ou fica com o aviso visível, ou sai.

### 4.3 Chat responde sempre que não está ligado
**Onde:** `frontend/src/components/chat/ChatDock.tsx`

A interface funciona (escreve, envia, mostra estados), mas não há modelo nenhum atrás. Responde sempre com a mensagem de indisponibilidade ao fim de ~900ms.

É a Semana 5 inteira. Precisa de chave de API de um modelo — o Documento Técnico aponta DeepSeek.

### 4.4 Só um projeto tem painel de código
**Onde:** `frontend/src/lib/data/projectEditorial.ts`

Apenas o `cardosos` tem excerto de código e categoria. Os outros três aparecem sem painel — de propósito, para não inventar código que não existe no repositório.

Para acrescentar: editar o ficheiro com código **real** do repositório em causa.

---

## 5. Segurança — a tratar antes de publicar

### 5.1 Rodar a chave do Resend
A chave atual foi partilhada em texto simples numa conversa. Funciona, mas deve ser substituída por uma nova no painel do Resend antes de o site ir para produção. Leva segundos.

### 5.2 Password de administrador gerada automaticamente
O `JWT_SECRET`, `ADMIN_EMAIL` e `ADMIN_PASSWORD` no `.env` foram gerados durante o desenvolvimento. A password é aleatória e forte, mas convém o David escolher a sua.

Basta mudar no `.env` e reiniciar: o `AdminUserBootstrap` repõe a password a cada arranque.

### 5.3 O que está bem, para não haver dúvidas
- `.env` **nunca** foi commitado e está no `.gitignore` desde a Semana 1. Confirmado com `git log` e contra a API do GitHub (404 no ficheiro).
- O repositório é **privado**.
- Passwords com BCrypt; refresh tokens guardados só em hash; IPs de quem submete o formulário guardados só em hash com salt (RGPD, §646).

---

## 6. Armadilhas já encontradas — não repetir

Estas custaram tempo ou quase passaram despercebidas. Ficam registadas para as semanas 5 a 8.

### 6.1 `@WebMvcTest` não carrega a segurança
Um teste de autorização escrito de forma ingénua **passa a devolver 200 onde devia dar 401** — o `@WebMvcTest` não carrega o `SecurityConfig`, portanto não há filtro nenhum a correr. O teste fica verde sem testar nada.

**Regra:** qualquer teste de "isto está protegido?" tem de ter `@Import(SecurityConfig.class)`. Ver `AdminPortfolioControllerTest`.

### 6.2 `env_file` do Compose ignora variáveis da shell
`RESEND_API_KEY="" docker compose up` **não** limpa a variável: o `docker-compose.yml` usa `env_file: .env`, que carrega o ficheiro diretamente para dentro do container.

**Para testar um caminho degradado:** usar um ficheiro de override do Compose com `environment:`, e confirmar dentro do container antes de tirar conclusões.

### 6.3 Testar só com base de dados vazia esconde bugs
As Semanas 1 a 3 foram todas verificadas sem dados reais. Quando o `GITHUB_TOKEN` foi configurado, apareceram logo dois bugs de produção que estiveram lá semanas: `/projects` a dar 500 (`LazyInitializationException`) e o `SystemStatusController` a devolver sempre `fault`.

**Regra:** sempre que uma tarefa dependa de dados de API, sincronizar dados reais pelo menos uma vez antes de dar a semana como verificada.

### 6.4 O Modulith obriga a `@NamedInterface` nos pacotes de eventos
Um pacote `x.events` só é visível a outros módulos com um `package-info.java` anotado. Sem isso, o `ModularityTests` falha. Ver `contact/events/package-info.java`.

### 6.5 A Meta recusa templates que terminem numa variável
Se algum dia se retomar o WhatsApp: o corpo do template não pode acabar em `{{3}}`. Tem de haver texto depois — daí o `— CardosOS` no fim.

### 6.6 `mx-auto` dentro de um contentor flex encolhe em vez de centrar
Ao tornar o layout `flex flex-col` para encostar o rodapé ao fundo, o nav encolheu ao tamanho do conteúdo. Margens automáticas comportam-se assim em flex. **Precisa de `w-full` junto do `max-w`.**

---

## 7. Resumo por prioridade

**Antes de publicar seja o que for:**
1. Substituir a experiência profissional fictícia (4.1)
2. Registar o domínio e fazer o deploy (1.1)
3. Rodar a chave do Resend e escolher password de admin (5.1, 5.2)

**Semana 5 (Chatbot):**
4. Ligar um modelo ao `ChatDock` (4.3)

**Semana 6 (Robustez):**
5. Estado degradado honesto quando a API falha (2.1)
6. Investigar os eventos por completar (2.2)
7. Retentativas de notificação e `notified_at` (2.4)

**Semana 7 (CI/CD + integrações):**
8. Rate limiter partilhado entre instâncias (2.5)
9. APIs reais para o cartão "AGORA" (4.2)

**Quando der jeito:**
10. Decidir o destino do heatmap e do `StatCard` (secção 3)
11. Segundo canal de notificação, por Telegram ou Discord (1.2)
12. Realce de sintaxe nos README (1.3)
