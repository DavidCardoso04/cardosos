#!/usr/bin/env bash
# Backup da base de dados do CardosOS.
#
# Formato custom (-Fc) e nao SQL simples: e o unico que o pg_restore consegue restaurar
# selectivamente e com --clean --if-exists, que e o que o restore.sh usa.
#
# O que este script NAO faz, por nao haver servidor ainda (ver docs/RESTAURO.md):
# agendamento por cron, cifra do dump e envio para fora da maquina.
set -euo pipefail

CONTAINER="${POSTGRES_CONTAINER:-cardosos-postgres-1}"
DB_NAME="${DB_NAME:-cardosos}"
DB_USER_NAME="${DB_USER:-cardosos}"
BACKUP_DIR="${BACKUP_DIR:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/backups}"
RETENTION_DAYS="${RETENTION_DAYS:-30}"

mkdir -p "$BACKUP_DIR"
FICHEIRO="$BACKUP_DIR/cardosos-$(date +%Y%m%d-%H%M%S).dump"

if ! docker ps --format '{{.Names}}' | grep -qx "$CONTAINER"; then
    echo "erro: container '$CONTAINER' nao esta a correr" >&2
    exit 1
fi

# O dump sai pelo stdout do container: assim o ficheiro fica na maquina e nao dentro do
# container, que e efemero.
docker exec "$CONTAINER" pg_dump -U "$DB_USER_NAME" -d "$DB_NAME" -Fc > "$FICHEIRO"

# Um dump de zero bytes e pior do que nenhum: parece backup e nao restaura nada.
if [ ! -s "$FICHEIRO" ]; then
    echo "erro: o dump saiu vazio — ficheiro apagado" >&2
    rm -f "$FICHEIRO"
    exit 1
fi

echo "backup: $FICHEIRO ($(du -h "$FICHEIRO" | cut -f1))"

APAGADOS=$(find "$BACKUP_DIR" -name 'cardosos-*.dump' -type f -mtime "+$RETENTION_DAYS" -print -delete | wc -l)
if [ "$APAGADOS" -gt 0 ]; then
    echo "limpeza: $APAGADOS dump(s) com mais de $RETENTION_DAYS dias apagados"
fi
