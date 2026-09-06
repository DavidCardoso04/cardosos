#!/usr/bin/env bash
# Prova que o backup mais recente restaura mesmo.
#
# Um backup nunca restaurado e uma suposicao, nao uma garantia: o ficheiro pode estar
# truncado, cifrado com uma chave que ja nao existe, ou de uma versao do Postgres que
# nao le. Nada disso aparece ate ao dia em que faz falta.
#
# NAO toca na base de dados real. Sobe um container descartavel, restaura la dentro,
# conta o que restaurou, e apaga o container no fim aconteca o que acontecer.
set -euo pipefail

BACKUP_DIR="${BACKUP_DIR:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/backups}"
DB_USER_NAME="${DB_USER:-cardosos}"
DB_NAME="${DB_NAME:-cardosos}"
IMAGEM="${POSTGRES_IMAGE:-postgres:17-alpine}"
CONTAINER="cardosos-verificacao-$$"
# Minimo de tabelas que um restauro bom tem de trazer. Um dump que restaura "com
# sucesso" mas devolve tres tabelas nao e um backup, e um susto adiado.
MINIMO_TABELAS="${MINIMO_TABELAS:-10}"

FICHEIRO="${1:-}"
if [ -z "$FICHEIRO" ]; then
    FICHEIRO=$(find "$BACKUP_DIR" -name 'cardosos-*.dump*' -type f -print0 2>/dev/null \
        | xargs -0 ls -t 2>/dev/null | head -1 || true)
fi
if [ -z "$FICHEIRO" ] || [ ! -s "$FICHEIRO" ]; then
    echo "erro: nao ha nenhum backup em '$BACKUP_DIR' (nem foi indicado um ficheiro)" >&2
    exit 1
fi

echo "a verificar: $FICHEIRO"

limpar() {
    docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
}
trap limpar EXIT

docker run -d --name "$CONTAINER" \
    -e POSTGRES_USER="$DB_USER_NAME" \
    -e POSTGRES_PASSWORD=verificacao \
    -e POSTGRES_DB="$DB_NAME" \
    "$IMAGEM" >/dev/null

# -h 127.0.0.1 e nao o socket, e a diferenca nao e cosmetica. A imagem do Postgres, com
# a pasta de dados vazia, levanta um servidor temporario SO no socket para se inicializar,
# desliga-o, e so entao abre o verdadeiro. Perguntando pelo socket, o pg_isready responde
# "pronto" a esse temporario e o pg_restore apanha o desligar a meio:
#   FATAL: the database system is shutting down
# Pela porta TCP isso nao acontece, porque o temporario nao a abre. Apanhado no servidor
# a 2026-09-06; em maquinas lentas a corrida passa despercebida.
pronto=nao
for _ in $(seq 1 60); do
    if docker exec "$CONTAINER" pg_isready -h 127.0.0.1 -U "$DB_USER_NAME" -d "$DB_NAME" >/dev/null 2>&1; then
        pronto=sim
        break
    fi
    sleep 1
done
if [ "$pronto" != "sim" ]; then
    echo "FALHOU: o Postgres de verificacao nao arrancou em 60s" >&2
    exit 1
fi

set +e
if [[ "$FICHEIRO" == *.gpg ]]; then
    gpg --decrypt --quiet "$FICHEIRO" \
        | docker exec -i "$CONTAINER" pg_restore -U "$DB_USER_NAME" -d "$DB_NAME" --no-owner
    CODIGO=${PIPESTATUS[1]}
else
    docker exec -i "$CONTAINER" pg_restore -U "$DB_USER_NAME" -d "$DB_NAME" --no-owner < "$FICHEIRO"
    CODIGO=$?
fi
set -e

TABELAS=$(docker exec "$CONTAINER" psql -U "$DB_USER_NAME" -d "$DB_NAME" -t -A \
    -c "select count(*) from information_schema.tables where table_schema='public'")
PROJETOS=$(docker exec "$CONTAINER" psql -U "$DB_USER_NAME" -d "$DB_NAME" -t -A \
    -c "select count(*) from portfolio_project" 2>/dev/null || echo "0")
PERFIL=$(docker exec "$CONTAINER" psql -U "$DB_USER_NAME" -d "$DB_NAME" -t -A \
    -c "select count(*) from portfolio_profile" 2>/dev/null || echo "0")

echo "tabelas restauradas: $TABELAS"
echo "projetos: $PROJETOS · linhas de perfil: $PERFIL"

if [ "$CODIGO" -ne 0 ]; then
    echo "aviso: o pg_restore saiu com codigo $CODIGO (avisos de owner/grant sao normais)" >&2
fi
if [ "$TABELAS" -lt "$MINIMO_TABELAS" ]; then
    echo "FALHOU: esperava pelo menos $MINIMO_TABELAS tabelas e vieram $TABELAS" >&2
    exit 1
fi
if [ "$PERFIL" -ne 1 ]; then
    echo "FALHOU: o perfil tem de ter exatamente uma linha e tem $PERFIL" >&2
    exit 1
fi

echo "OK: o backup restaura."
