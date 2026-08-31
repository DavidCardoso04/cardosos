# Backup e restauro

Como salvar e repor a base de dados do CardosOS. Escrito na Semana 6 (Robustez).

## O que existe

| Script | O que faz |
|---|---|
| `scripts/backup.sh` | `pg_dump -Fc` do container do Postgres, cifra com a chave pública, copia para a segunda pasta e apaga o que tem mais de 30 dias |
| `scripts/restore.sh` | `pg_restore --clean --if-exists` de um dump, com confirmação explícita antes de escrever. Aceita `.dump` e `.dump.gpg` |
| `scripts/verificar-backup.sh` | Restaura o backup mais recente num container descartável e confere o resultado. Não toca na base de dados real |
| `scripts/cardosos-backup.cron` | As duas entradas de cron para a VPS: backup diário e verificação semanal |

Todos aceitam `POSTGRES_CONTAINER`, `DB_NAME`, `DB_USER` e (o backup) `BACKUP_DIR` e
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

## Cifra

O dump tem mensagens de contacto de pessoas reais. Vai cifrado com **chave pública**, e
não com palavra-passe: a máquina que faz o backup cifra mas **não decifra**. Quem entrar
no servidor leva ficheiros que não consegue abrir.

Gerar a chave (uma vez, na tua máquina — a privada nunca sai daqui):

```bash
gpg --quick-generate-key "David Cardoso <o-teu-email>" default default never
gpg --armor --export "o-teu-email" > cardosos-backup.pub
```

Levar só a pública para o servidor e importá-la lá:

```bash
gpg --import cardosos-backup.pub
```

A partir daí, o `backup.sh` cifra sempre que `BACKUP_GPG_RECIPIENT` estiver definido. Sem
essa variável avisa que o dump fica em claro, mas não se recusa a correr — em
desenvolvimento é o que se quer.

**Guardar a chave privada fora desta máquina.** Sem ela os backups não abrem, e é a única
coisa do sistema que não se pode voltar a gerar.

## Restauro de verificação

`scripts/verificar-backup.sh` pega no backup mais recente (ou no ficheiro que se lhe
indicar), sobe um **container descartável**, restaura lá dentro e confere o resultado. Não
toca na base de dados real.

```bash
./scripts/verificar-backup.sh              # o mais recente
./scripts/verificar-backup.sh ficheiro.dump.gpg
```

Falha com código 1 se vierem menos de dez tabelas ou se o perfil não tiver exatamente uma
linha — os dois sinais de um restauro que "correu bem" sem trazer nada. Verificado a
2026-08-31: com o backup bom devolve `OK: o backup restaura` e código 0; com um ficheiro
truncado a 20 KB devolve `FALHOU` e código 1.

## Agendamento

`scripts/cardosos-backup.cron` tem as duas entradas prontas: backup diário às 03:15 e
restauro de verificação à segunda-feira às 04:00. Instalar na VPS com:

```bash
crontab scripts/cardosos-backup.cron
```

As variáveis estão dentro do próprio ficheiro de propósito: o cron corre com um ambiente
quase vazio e não lê o `.bashrc`.

## Cópia fora da máquina

`BACKUP_MIRROR_DIR` copia o resultado para uma segunda pasta. **Uma pasta no mesmo disco
protege de apagar por engano; não protege de perder o disco.** No dia da VPS, apontar essa
variável a uma montagem de rede ou trocar o passo por envio para armazenamento remoto.

## O que continua por fazer

- **Destino verdadeiramente fora da máquina.** Hoje é uma segunda pasta local, por decisão
  de 2026-08-31.
- **Correr isto num servidor.** Sem VPS, o cron acima nunca chegou a ser instalado — as
  duas entradas estão escritas e por estrear.
