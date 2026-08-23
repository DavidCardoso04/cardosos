# ADR-006: Degradação honesta em vez de estado vazio

**Estado:** Aceite · **Data:** 2026-08-19 (Semana 6)

**Contexto.** O cliente de API do front-end devolvia `null` tanto para um `404` como para uma falha de rede. Quem consumia não distinguia os dois casos, e por isso, com o back-end em baixo, a landing e o `/projetos` mostravam **"Sem projetos visíveis ainda."** — uma afirmação falsa sobre o trabalho do David, escrita pelo próprio site.

Num portfólio, isto é pior do que um erro técnico: contradiz o argumento central do projeto, que é o site ler-se a si próprio a partir de fontes reais.

**Decisão.** O `apiFetch` devolve um tipo discriminado:

```ts
type ApiResult<T> =
  | { ok: true; data: T; syncedAt: string | null }
  | { ok: false; reason: "missing" | "unreachable" };
```

Cada secção da interface distingue os três estados: com dados, sem dados, e *não foi possível saber*. O terceiro mostra um aviso com ícone, cor **e** texto (`SourceUnavailable`).

**Alternativas consideradas**

| Opção | Porque não |
|---|---|
| Lançar exceção e ter *error boundary* | O `next build` pré-renderiza estas páginas; uma exceção aborta o build inteiro, e o site deixaria de poder ser construído sem um back-end vivo com dados — impossível de garantir em CI |
| Manter `null` e escrever textos vagos | Continuaria a afirmar ausência de conteúdo onde há falha de leitura |
| Mostrar o último valor conhecido do lado do cliente | Precisaria de armazenamento próprio no browser e ainda assim mentiria na primeira visita |

**Consequências**
- Os números do nav e o total de experiência aceitam `null` e mostram um travessão: um `0` ali afirmava "zero projetos" e "zero experiência".
- Cada consumidor novo da API tem de tratar os três estados — o `tsc` obriga.
- Quem reproduzir o cenário em desenvolvimento tem de apagar `frontend/.next/dev/cache`, senão o Next continua a servir os dados antigos e a verificação não prova nada.
