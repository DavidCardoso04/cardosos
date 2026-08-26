# ADR-009: Um evento pertence ao módulo que tem os dados, não ao que o dispara

**Estado:** Aceite · **Data:** 2026-08-25

**Contexto.** A coluna `contact_message.notified_at` existia desde a Semana 4 e nunca foi
preenchida: ninguém chamava o `markNotified()`. O log dizia *"Email de contacto enviado"* e
a base de dados dizia que não. Só se descobriu quando o painel de administração passou a
mostrar "email por enviar" em mensagens cujo email tinha saído — a interface a desmentir o
log.

Para corrigir, o módulo `notification` precisa de avisar que o email saiu. Mas não pode
escrever na entidade do `contact`: as fronteiras entre módulos são verificadas em tempo de
teste pelo `ModularityTests`.

**Decisão.** A comunicação faz-se por evento — `ContactNotifiedEvent` — e **o evento vive
no módulo `contact`**, apesar de ser o `notification` a publicá-lo.

**Porquê, e o que se aprendeu ao errar primeiro.** A primeira tentativa pôs o evento em
`notification.events`, que é onde a intuição o coloca: quem publica, define. O
`ModularityTests` rejeitou de imediato:

```
Violations - Cycle detected: Slice contact -> notification -> contact
```

O `notification` já depende do `contact` (lê o `ContactSubmittedEvent`). Pôr o evento de
resposta do lado de lá fecha o ciclo. Com o evento no `contact`, a dependência continua a
correr num só sentido.

**Consequências**
- A regra fica escrita: **o evento pertence a quem tem os dados**, não a quem o dispara.
- Um módulo pode publicar um evento definido noutro. Parece estranho à primeira leitura, e
  por isso o ficheiro do evento explica-o em comentário.
- O ciclo foi apanhado por um teste, não por revisão — é exatamente para isto que o
  `ModularityTests` existe (ver [ADR-001](ADR-001-monolito-modular.md)).

**Armadilha associada, para quem escrever o próximo teste destes.** O
`@ApplicationModuleListener` entrega **depois do commit**. Publicar um evento fora de uma
transação é publicar para o vazio: o teste fica à espera de algo que nunca chega. Nos
testes, publicar dentro de um `TransactionTemplate`.
