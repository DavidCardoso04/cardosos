# Backup e restauro

Como salvar e repor a base de dados do CardosOS. Escrito na Semana 6 (Robustez).

## O que existe

| Script | O que faz |
|---|---|
| `scripts/backup.sh` | `pg_dump -Fc` do container do Postgres para `backups/cardosos-<data>.dump`, e apaga dumps com mais de 30 dias |
| `scripts/restore.sh` | `pg_restore --clean --if-exists` de um dump, com confirmação explícita antes de escrever |

Ambos aceitam `POSTGRES_CONTAINER`, `DB_NAME`, `DB_USER` e (o backup) `BACKUP_DIR` e
`RETENTION_DAYS` como variáveis de ambiente. Os valores por omissão são os do
`docker-compose.yml`.

`backups/` está no `.gitignore`: os dumps têm os dados reais do site.

## Fazer um backup

```bash
bash scripts/backup.sh
```

Escreve o ficheiro e imprime o caminho. Se o dump sair vazio, o script apaga-o e falha —
um ficheiro de zero bytes é pior do que nenhum, porque parece um backup.

## Restaurar

**Isto apaga dados.** O `pg_restore --clean` larga as tabelas existentes antes de as
recriar.

```bash
bash scripts/restore.sh backups/cardosos-20260819-224214.dump
```

Pede confirmação: é preciso escrever `restaurar`. O `--sim` como segundo argumento salta
a pergunta e existe apenas para automatizar o ciclo de teste.

Para restaurar noutra base de dados (por exemplo, para conferir um dump sem tocar na que
está em uso):

```bash
DB_NAME=cardosos_verificacao bash scripts/restore.sh backups/<ficheiro>.dump
```

## O ciclo testado (2026-08-19)

O critério da semana é *restauro testado com sucesso*, não *script escrito*. O que foi
feito:

1. `bash scripts/backup.sh` → `cardosos-20260819-224214.dump` (80K)
2. `CREATE DATABASE cardosos_restore_test` e restauro do dump para lá
3. `TRUNCATE portfolio_experience` nessa base de dados
4. `DB_NAME=cardosos_restore_test bash scripts/restore.sh <dump> --sim`
5. Contagens: **5 experiências, 4 projetos, 13 itens de stack** — os valores reais
6. `DROP DATABASE cardosos_restore_test`

O ciclo correu numa base de dados descartável em vez de na que está em uso. É a mesma
prova — o dump repõe o conteúdo por cima de tabelas que já existiam — sem pôr os dados
reais na mão de um erro de dedo. O `--clean --if-exists` foi exercitado nos dois
restauros: o segundo escreveu por cima de um esquema já povoado.

## O que falta para produção

Sem VPS não há onde correr nada disto de forma automática. Por fazer, quando o servidor
existir:

- **Agendamento.** Entrada de cron diária a chamar o `backup.sh`.
- **Cifra.** O dump tem dados pessoais (mensagens de contacto). Cifrar com `age` ou
  `gpg` antes de sair da máquina.
- **Cópia fora da máquina.** Envio para o Cloudflare R2. Um backup que vive no mesmo
  disco que a base de dados não protege do caso que mais interessa: perder o disco.
- **Restauro periódico de verificação.** Repetir o ciclo acima de tempos a tempos, num
  ambiente separado. Um backup nunca restaurado é uma suposição, não uma garantia.

Estes quatro pontos estão também no `docs/PENDENTES.md`, com o resto do que depende do
deploy.
