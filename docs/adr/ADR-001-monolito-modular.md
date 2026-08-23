# ADR-001: Monólito modular em vez de microserviços

> Extraído do `CardosOS-Documento-Tecnico.md` §5 sem alterações de conteúdo.

**Estado:** Aceite · **Data:** 2026-08-02

**Contexto.** Equipa de uma pessoa, 8 semanas, ~100h. Requisito explícito de modularidade e de capacidade de expansão futura. VPS com 8 GB de RAM.

**Decisão.** Spring Boot único com **Spring Modulith 2.x**, organizado em módulos com fronteiras verificadas em tempo de teste.

**Opções consideradas**

| Dimensão | A: Monólito modular | B: 3 microserviços | C: 5-6 microserviços |
|---|---|---|---|
| Complexidade | Baixa | Média | Alta |
| RAM (JVMs) | ~500 MB | ~1,4 GB | ~2,5 GB+ |
| Tempo de setup infra | ~4h | ~15h | ~30h |
| Debugging | Stack trace único | Correlação de logs | Tracing distribuído obrigatório |
| Transações | ACID nativas | Saga/eventual | Saga/eventual |
| Modularidade garantida | **Sim** (build falha) | Sim | Sim |
| Caminho de expansão | Extrair módulo | Já feito | Já feito |

**Análise de trade-offs.** O argumento a favor dos microserviços aqui é pedagógico e de sinalização — mostrar a recrutadores que se domina sistemas distribuídos. Contra: cada Spring Boot em container consome 250-550 MB, o que com 5-6 serviços torna a VPS de 8 GB apertada; e o tempo gasto em gateway, service discovery, correlação de logs e transações distribuídas sai diretamente do orçamento de 100h que devia ir para o produto.

A modularidade que o requisito pede é **totalmente satisfeita** pelo Modulith, e de forma mais rigorosa do que num monólito convencional: as fronteiras são verificadas automaticamente. A sinalização técnica passa a vir da qualidade da decisão documentada, não do número de containers.

**Consequências**
- Fica mais fácil: deploy, debugging, testes end-to-end, transações, consumo de recursos.
- Fica mais difícil: escalar um módulo isoladamente (irrelevante — o tráfego previsto é residual).
- A rever: se algum módulo passar a ter necessidade real de escala ou ciclo de deploy próprio.

**Caminho de migração para microserviço** (documentar no README, é isto que impressiona):
1. O módulo já tem fronteira estanque e comunica por eventos.
2. Criar projeto Spring Boot novo, mover o package do módulo.
3. Substituir `ApplicationEventPublisher` por publicação externa (o Event Publication Registry do Modulith já implementa o padrão *transactional outbox*, portanto a semântica de entrega mantém-se).
4. Substituir chamadas à `@NamedInterface` por cliente HTTP.
5. Separar as tabelas do módulo (já têm prefixo próprio — ver §6).

**Ações**
- [ ] Adicionar `spring-modulith-starter-jpa` e `spring-modulith-actuator`
- [ ] Escrever `ModularityTests` com `ApplicationModules.of(...).verify()`
- [ ] Gerar diagrama de módulos com `Documenter` e incluir no README
