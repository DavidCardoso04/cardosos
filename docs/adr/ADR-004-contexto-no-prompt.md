# ADR-004: Contexto do chatbot no system prompt, RAG adiado

> Extraído do `CardosOS-Documento-Tecnico.md` §5 sem alterações de conteúdo.

**Estado:** Aceite

**Contexto.** O corpus de conhecimento sobre o David (CV, ~15 projetos, stack, experiências) cabe em ~3-5k tokens.

**Decisão.** Fase 1: construir o system prompt dinamicamente a partir da base de dados a cada pedido, com cache. Fase 2: migrar para RAG com pgvector se o corpus crescer (blog) ou como vitrine técnica.

**Porquê.** Com 3-5k tokens de contexto, RAG não melhora a qualidade da resposta — só acrescenta pipeline de embeddings, custo e latência. Com os preços atuais (DeepSeek ~0,14 $/M tokens de input), 5k tokens por pergunta custa cerca de 0,0007 $. Mil conversas custam menos de 1 €.

**Consequências.** Se o corpus passar de ~20k tokens, o custo e a latência tornam o RAG obrigatório. O schema já prevê a tabela `chat_document_embedding` para essa transição.
