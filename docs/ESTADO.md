# CardosOS — onde as coisas estão

Reescrito a **2026-09-01**, para retomar o trabalho sem depender da memória de nenhuma
conversa. As fontes de verdade continuam a ser os planos em `docs/superpowers/plans/`
(cada um com a secção "Progresso") e o `docs/PENDENTES.md`; isto é o mapa por cima deles.

**73 commits em `Developing` por integrar em `main`.** Enquanto lá estiverem, o workflow
`publish` constrói imagens de código antigo.

## O que está feito

| Área | Estado |
|---|---|
| Sincronização do GitHub | De 6 em 6h por cron, imediata por webhook, com reconciliação: repositório apagado na origem sai da base de dados |
| WakaTime | A funcionar desde 2026-09-01. Lê o `/summaries`, não o `/stats` — ver as armadilhas |
| Chatbot (DeepSeek) | Responde a partir da base de dados, recusa inventar. Usa o nome do perfil, não um nome escrito no código |
| Contactos | Formulário na capa e em `/contacto` → base de dados + email (Resend) |
| Painel `/admin` | Cinco separadores: **Projetos**, **Perfil**, **Percurso**, **Stack**, **Mensagens**. Guardar revalida o site no mesmo pedido |
| Identidade configurável | Nome, nome do site, domínio, metadados e links vivem no perfil. `grep` pelo nome antigo dá zero em código que renderiza. Ver `docs/ADOTAR.md` |
| i18n | `/pt` e `/en` com URL próprio, `hreflang`, canónico, sitemap |
| SEO | Títulos por `generateMetadata`, imagem OG gerada, JSON-LD `Person` com escape de `<` |
| Backups | Cifrados com chave pública, `verificar-backup.sh` restaura num container descartável, `cardosos-backup.cron` pronto |
| CI/CD | GitHub Actions: **tipos, lint e testes** em cada push; imagens no GHCR a partir de `main` |

**Testes:** 135 no back-end (1 ignorado — o smoke da WakaTime), **20 no front-end**
(Vitest + Testing Library, criados a 2026-08-29). Lint a zero.

**Migrações:** 20 (`V1` a `V20`).

## O que falta, por ordem

1. **Deploy.** Decidido a 2026-09-01: **Contabo com Ubuntu**, e o domínio será `.pt`
   (~12 €/ano no Site.pt; a Cloudflare não vende `.pt`). Falta comprar, e falta **o proxy
   com HTTPS** — o `docker-compose.prod.yml` não tem nada a escutar em 80/443. O Caddy é a
   peça em falta e pode ser escrita antes de haver servidor.
2. **Rodar as chaves** do Resend e do DeepSeek antes de publicar, e escolher password de
   admin. Passaram por conversa em texto simples.
3. **Instalar o cron dos backups** e apontar `BACKUP_MIRROR_DIR` para fora da máquina. Hoje
   é uma segunda pasta local: protege de apagar por engano, não de perder o disco.
4. **`Actions: read` no PAT** — só visibilidade, o CI está verde.
5. **RF-03**, o último "Must" por cumprir: heatmap de contribuições anual e métricas da
   WakaTime numa secção própria. A tira de 45 dias na capa cobre parte disto.
6. **Verificar o painel no browser.** Toda a lógica está provada pela API e pelo proxy, mas
   os formulários nunca foram vistos por mim — não escrevo passwords em formulários.

## Decisões de âmbito (não reabrir sem razão nova)

- **RF-09** (Spotify/Strava) e **RF-12** (dark mode): fora de âmbito, razões no `PENDENTES.md`.
- **RF-05** (notificação em tempo real): bloqueado pelo deploy.
- **Cores e tipografia não são configuráveis.** O contraste está medido; uma cor de
  destaque editável parte a acessibilidade sem ninguém dar por isso.
- **Imagens trocam-se por ficheiro**, com nomes fixos (`retrato.jpg`, `logotipo.svg`,
  `icon.png`). Upload pelo painel exigia armazenamento que o sistema não tem.
- **"Trabalho atual" e "formação atual" vêm da experiência**, não do perfil — duplicá-los
  criava duas verdades na mesma página.
- **O destaque da stack é editorial**, não derivado do GitHub: o que se domina não é o que
  tem mais linhas escritas.

## Desenho, como ficou a 2026-09-01

- Hero: nome, cargo, uma linha. **Sem botão** — a secção dos projetos vem logo a seguir.
- Secção `SOBRE`: **fundo escuro**, com os cartões AGORA e atividade **a branco**.
- Tira de atividade: 45 dias, degraus medidos (2.03 / 2.00 / 2.26:1), cheio em `accent-deep`.
- Cartões de projeto: todos com 488px. Sem excerto de código mostram a barra de linguagens.
- Stack: destacados a **preto**, não a azul — o azul é a cor de ação e não deve competir.

## Armadilhas (custaram tempo)

- **A WakaTime tem dois endpoints e um deles mente.** O `/stats/last_7_days` é
  pré-calculado e, no plano gratuito, devolve `total_seconds: 0` com `is_up_to_date: true`
  e `status: ok`. O `/summaries` tem os dados verdadeiros.
- **A guarda da sincronização era uma só para todas as fontes.** Pedir GitHub e WakaTime ao
  mesmo tempo fazia a segunda responder `200` sem fazer nada. Hoje é por fonte.
- **Duas vezes no mesmo dia a sincronização disse sucesso sem trazer nada.** Nada compara o
  que a sincronização diz ter feito com o que ficou na base de dados — vale a pena mostrar
  no painel o que a última sincronização trouxe, e não só a hora.
- **Consola do Windows corrompe acentos.** JSON com acentos enviado por `curl` chega como
  `CertificaÃ§Ã£o`; comparar texto acentuado com `grep` dá falso negativo. Usar ficheiro em
  UTF-8 com `--data-binary`, e verificar no browser.
- **`npm audit fix --omit=dev` poda as dependências de desenvolvimento** e parte o build
  com `Cannot find module '@tailwindcss/postcss'`. Recupera-se com `npm install` **e**
  apagando o `.next`, que fica envenenado.
- **`void carregar()` não satisfaz `react-hooks/set-state-in-effect`.** A guarda de
  cancelamento dentro do efeito satisfaz — e evita escrever em componente desmontado.
- **`flex-[1_1_340px]` numa coluna flex é altura, não largura.** Foi assim que o painel da
  atividade ficou com 340px para mostrar 25px de quadrados.
- **`docs/` está no `.gitignore`** (decisão do David). Ficheiros novos nessa pasta precisam
  de `git add -f`; os já versionados continuam a ser seguidos.
- **`.next/dev/cache`**: sem o apagar **e** reiniciar o servidor de desenvolvimento, o site
  serve dados antigos. A alternativa é chamar `/api/revalidate`.
- **`./mvnw test` precisa de `JWT_SECRET`**, e o smoke do GitHub precisa também de
  `GITHUB_USERNAME` — sem ela falha por não encontrar repositórios.

## Como correr

Duplo clique em **`correr.bat`**, que faz tudo: verifica o Docker, sobe a base de dados e o
back-end, espera pelo health check, instala dependências na primeira vez e abre o browser.

À mão:

```bash
docker compose up -d --build backend
npm run dev --prefix frontend
```

Site em `http://localhost:3000`, API em `http://localhost:8080`, painel em `/admin` com o
`ADMIN_EMAIL`/`ADMIN_PASSWORD` do `.env`.

Forçar sincronização sem esperar pelo cron: botão **Sincronizar agora** no painel, que
cobre as duas fontes.
