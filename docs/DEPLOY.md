# Deploy

O que existe, o que está verificado, e o que falta. Escrito na Semana 7 (CI/CD).

## Estado honesto

| Etapa | Estado |
|---|---|
| Testes em cada push (GitHub Actions) | Configurado — `.github/workflows/ci.yml` |
| Imagens publicadas no GHCR a partir de `main` | Configurado — `.github/workflows/publish.yml` |
| Imagem do front-end construída e a servir | ✅ **verificado em local** (`docker build ./frontend`, contentor a responder na porta 3000 com dados reais do back-end) |
| Imagem do back-end construída e a servir | ✅ verificado desde a Semana 1 (`docker compose up --build`) |
| Servidor, HTTPS, domínio | ❌ **por fazer** — `cardosos.dev` nunca foi registado |
| Watchtower a reiniciar containers | ❌ por fazer — precisa do servidor |
| Webhook do GitHub a entregar de verdade | ❌ por fazer — precisa de URL público |

**Nada em `docker-compose.prod.yml` correu num servidor.** O ficheiro está escrito a
partir do §10.6 do Documento Técnico e do que funciona em local, mas nunca foi executado
numa VPS. Tratar como ponto de partida, não como receita provada.

## Fluxo pretendido

```
git push origin main
   → GitHub Actions: testes (ci.yml)
   → GitHub Actions: build e push das imagens para o GHCR (publish.yml)
   → Watchtower na VPS deteta a tag :latest nova (≤ 2 min) e reinicia os containers
```

E, em paralelo, o ciclo dos dados — este **já funciona** e está verificado em local:

```
push num repositório do David
   → webhook POST /webhooks/github (assinatura HMAC validada)
   → 202 imediato, sincronização em background
   → back-end chama /api/revalidate no Next
   → páginas atualizadas sem deploy nenhum
```

## Preparação do servidor (uma vez)

```bash
# utilizador nao-root com sudo
adduser david && usermod -aG sudo,docker david

# SSH: so chave, sem root
sed -i 's/^#\?PermitRootLogin.*/PermitRootLogin no/;
        s/^#\?PasswordAuthentication.*/PasswordAuthentication no/' /etc/ssh/sshd_config
systemctl restart ssh

# firewall
ufw default deny incoming && ufw default allow outgoing
ufw allow OpenSSH && ufw allow 80/tcp && ufw allow 443/tcp && ufw enable

# fail2ban (item pendente desde a Semana 6)
apt install -y fail2ban && systemctl enable --now fail2ban
```

## Pôr a correr

```bash
# na VPS, com o .env preenchido (nunca commitado)
docker login ghcr.io -u DavidCardoso04
docker compose -f docker-compose.prod.yml up -d
docker compose -f docker-compose.prod.yml ps
```

Variáveis obrigatórias no `.env` do servidor: `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL`,
`ADMIN_PASSWORD`, `GITHUB_TOKEN`, `GITHUB_USERNAME`, `GITHUB_WEBHOOK_SECRET`,
`REVALIDATE_SECRET`, `RESEND_API_KEY`, `CONTACT_FROM_EMAIL`, `CONTACT_TO_EMAIL`,
`LLM_API_KEY`. Sem `JWT_SECRET` a aplicação **não arranca** — é de propósito.

## Configurar o webhook no GitHub

Depois de o domínio existir e o site responder em HTTPS:

1. Repositório → **Settings → Webhooks → Add webhook**
2. Payload URL: `https://cardosos.dev/webhooks/github`
3. Content type: `application/json`
4. Secret: o mesmo valor de `GITHUB_WEBHOOK_SECRET` no `.env` do servidor
5. Eventos: **Just the push event** mais `repository` (via "Let me select individual events")
6. Guardar. O GitHub envia logo um `ping` — o back-end responde `202` sem sincronizar.

Para conferir depois: **Recent Deliveries** mostra o corpo, a assinatura enviada e a
resposta. Uma entrega com `401` significa que o segredo dos dois lados não é o mesmo.

## Antes de publicar seja o que for

Continua tudo em `docs/PENDENTES.md`, Parte 4. Em resumo: registar o domínio, rodar as
chaves do Resend e do DeepSeek (passaram por conversa em texto simples) e escolher uma
password de administrador própria.
