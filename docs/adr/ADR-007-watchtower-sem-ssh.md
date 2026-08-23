# ADR-007: Watchtower em vez de deploy por SSH

**Estado:** Aceite · **Data:** 2026-08-22 (Semana 7)

**Contexto.** O `git push` em `main` tem de chegar a produção sozinho. O GitHub Actions constrói e publica as imagens no GHCR; falta a parte de a VPS passar a correr a imagem nova.

**Decisão.** Um container **Watchtower** na VPS vigia as imagens com a etiqueta `latest` e reinicia os containers quando aparece uma versão nova. O workflow não toca no servidor.

**Alternativas consideradas**

| Opção | Trade-off |
|---|---|
| `ssh` a partir do Actions | Obriga a guardar uma chave privada de produção nos segredos do GitHub. Quem comprometer a conta do GitHub entra no servidor |
| Runner auto-hospedado na VPS | Dá ao GitHub a capacidade de correr código arbitrário na máquina; mais superfície, não menos |
| `docker compose pull` manual | Deixa de ser deploy automático — que era o requisito |
| **Watchtower** | Sem credenciais de produção fora da VPS; custo: até 2 min de atraso |

**Consequências**
- Nenhum segredo do servidor vive no GitHub.
- O deploy é *eventual*: até dois minutos entre o push e o container novo. Irrelevante para este tráfego.
- Os containers levam `com.centurylinklabs.watchtower.enable`, e o Postgres está explicitamente **excluído** — reiniciar a base de dados por causa de uma imagem nova seria trocar disponibilidade por nada.
- **Por verificar:** nada disto correu num servidor, porque o domínio `cardosos.dev` continua por registar. Ver `docs/DEPLOY.md`.
