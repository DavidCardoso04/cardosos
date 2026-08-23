# ADR-002: Next.js (App Router) para o front-end

> Extraído do `CardosOS-Documento-Tecnico.md` §5 sem alterações de conteúdo.

**Estado:** Aceite

**Contexto.** Back-end em Java separado, portanto o servidor Next não acede à BD — vai sempre chamar a API REST. Requisitos de SEO (RNF), interatividade elevada na Fase 2 (modo OS).

**Decisão.** Next.js 15+ com App Router, React Server Components para a landing, Client Components para as partes interativas.

**Porquê.** O Astro produziria uma landing mais leve, mas o modo OS da Fase 2 é uma aplicação fortemente interativa — e manter duas ferramentas (Astro para conteúdo, React para o OS) duplica configuração, build e mental overhead. O Next serve bem os dois regimes: RSC + ISR para o conteúdo, client-side puro na rota `/os`. É também a stack que os recrutadores mais reconhecem.

**Consequências.** Bundle maior que Astro; mitiga-se mantendo a landing quase toda em Server Components e carregando as bibliotecas de animação com `next/dynamic`.
