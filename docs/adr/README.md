# Decisões de arquitetura (ADR)

Cada ficheiro regista **uma** decisão: o contexto em que foi tomada, o que se decidiu, o
que se rejeitou e o que isso passou a custar. Servem para quem chega de fora perceber
*porquê assim* sem ter de perguntar — e para o próprio autor não reabrir discussões já
fechadas.

As cinco primeiras foram tomadas no desenho, antes de haver código, e estão no
`CardosOS-Documento-Tecnico.md` §5; aqui aparecem uma por ficheiro, sem alterações. As
quatro últimas foram tomadas a construir, e até agora só existiam em mensagens de commit.

| # | Decisão | Quando | Estado |
|---|---|---|---|
| [ADR-001](ADR-001-monolito-modular.md) | Monólito modular (Spring Modulith) em vez de microserviços | Desenho | Aceite |
| [ADR-002](ADR-002-nextjs-app-router.md) | Next.js com App Router no front-end | Desenho | Aceite |
| [ADR-003](ADR-003-jwt-proprio.md) | JWT próprio em vez de Keycloak | Desenho | Aceite |
| [ADR-004](ADR-004-contexto-no-prompt.md) | Contexto do chatbot no system prompt, RAG adiado | Desenho | Aceite |
| [ADR-005](ADR-005-compose-sem-kubernetes.md) | Docker Compose numa VPS, sem Kubernetes | Desenho | Aceite |
| [ADR-006](ADR-006-degradacao-honesta.md) | Degradação honesta em vez de estado vazio | Semana 6 | Aceite |
| [ADR-007](ADR-007-watchtower-sem-ssh.md) | Watchtower em vez de deploy por SSH | Semana 7 | Aceite |
| [ADR-008](ADR-008-rate-limit-na-base-de-dados.md) | Rate limiting na base de dados, sem Redis | Semana 7 | Aceite |
| [ADR-009](ADR-009-eventos-pertencem-a-quem-tem-os-dados.md) | Um evento pertence ao módulo que tem os dados | 2026-08-25 | Aceite |

## O fio condutor

As oito partilham o mesmo critério: **a solução tem de ser do tamanho do problema.** Um
utilizador administrador não justifica um Keycloak; um corpus de 5k tokens não justifica
RAG; dois contadores não justificam Redis; um nó não justifica Kubernetes. O que se
demonstra aqui não é conhecer as ferramentas grandes — é saber quando não são precisas,
e conseguir dizer porquê.

As duas exceções à regra são deliberadas e estão nos ADR-001 e ADR-006: o Modulith existe
para que a modularidade seja **verificada** e não prometida, e a degradação honesta existe
porque um portfólio que mente sobre os seus próprios dados não vale o que custou a fazer.
