# ADR-005: Docker Compose numa VPS, sem Kubernetes

> Extraído do `CardosOS-Documento-Tecnico.md` §5 sem alterações de conteúdo.

**Estado:** Aceite

**Decisão.** VPS Hetzner CX32 (4 vCPU, 8 GB, ~6,80 €/mês), Docker Compose, Caddy como reverse proxy, Cloudflare à frente.

**Porquê.** Um único nó não beneficia de orquestração. K3s acrescentaria ~500 MB de overhead e uma superfície de configuração enorme para zero ganho. Caddy resolve TLS automático em duas linhas, ao contrário de Nginx (configuração ACME manual) ou Traefik (requer acesso ao socket do Docker, o que é uma superfície de ataque desnecessária).

**Alternativa rejeitada:** servidor em casa. Poupa ~7 €/mês mas troca-os por IP dinâmico, dependência da rede doméstica, exposição da LAN e falta de uptime. Se por alguma razão for necessário, usar **Cloudflare Tunnel** (ligação de saída, sem abrir portas no router).
