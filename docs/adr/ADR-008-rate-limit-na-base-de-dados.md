# ADR-008: Rate limiting na base de dados, sem Redis

**Estado:** Aceite · **Data:** 2026-08-22 (Semana 7)

**Contexto.** O formulário de contacto (3/hora por IP) e o chat (20/hora por IP) contavam num `ConcurrentHashMap` em memória. Com o CI/CD a tornar possível mais do que uma instância, o limite efetivo passava a ser o dobro: cada instância contava a sua metade.

**Decisão.** Uma tabela `rate_limit_hit (bucket_key, window_start, hits)` e um único comando atómico:

```sql
insert into rate_limit_hit (bucket_key, window_start, hits)
values (:chave, :janela, 1)
on conflict (bucket_key, window_start)
do update set hits = rate_limit_hit.hits + 1
returning hits
```

Janelas fixas alinhadas ao relógio, não deslizantes.

**Alternativas consideradas**

| Opção | Porque não |
|---|---|
| Redis | Mais um container para manter, monitorizar e fazer backup, para guardar dois contadores pequenos |
| Bucket4j com backend JDBC | Biblioteca inteira para o que são doze linhas de SQL |
| Manter em memória e aceitar o erro | O limite existe para proteger a caixa de correio e a carteira; um limite que duplica sozinho não protege |

**Consequências**
- A contagem é partilhada por todas as instâncias, e há um teste que o prova com duas instâncias sobre a mesma base de dados.
- Janela fixa: no pior caso passam o dobro dos pedidos na fronteira de duas janelas. Para 3/hora e 20/hora é irrelevante, e evita guardar o carimbo de cada pedido.
- O incremento corre dentro da transação de quem chama; no `ContactController` um pedido bloqueado acaba por não ficar contado, porque o `429` desfaz a transação. É o comportamento certo — o limite conta pedidos aceites.
- Uma tarefa agendada limpa janelas com mais de um dia, senão a tabela cresce sem fim.
