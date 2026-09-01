#!/usr/bin/env bash
# Restauro da base de dados do CardosOS a partir de um dump do backup.sh.
#
# Aceita .dump e .dump.gpg. No caso cifrado o dump em claro nunca toca no disco: vai do
# gpg para o pg_restore por um cano.
#
# ISTO APAGA DADOS. O pg_restore --clean --if-exists larga as tabelas existentes antes de
# as recriar. A confirmacao explicita nao e cerimonia: um erro de dedo no argumento seria
# irreversivel, e nao ha undo numa base de dados.
set -euo pipefail

CONTAINER="${POSTGRES_CONTAINER:-cardosos-postgres-1}"
DB_NAME="${DB_NAME:-cardosos}"
DB_USER_NAME="${DB_USER:-cardosos}"

FICHEIRO="${1:-}"
if [ -z "$FICHEIRO" ]; then
    echo "uso: $0 <ficheiro.dump> [--sim]" >&2
    exit 1
fi
if [ ! -s "$FICHEIRO" ]; then
    echo "erro: '$FICHEIRO' nao existe ou esta vazio" >&2
    exit 1
fi
if ! docker ps --format '{{.Names}}' | grep -qx "$CONTAINER"; then
    echo "erro: container '$CONTAINER' nao esta a correr" >&2
    exit 1
fi

echo "Vai substituir TODO o conteudo da base de dados '$DB_NAME' em '$CONTAINER'"
echo "pelo conteudo de: $FICHEIRO"

# --sim existe para o ciclo de teste automatizado. Sem ele, pergunta sempre.
if [ "${2:-}" != "--sim" ]; then
    read -r -p "Escreve 'restaurar' para continuar: " RESPOSTA
    if [ "$RESPOSTA" != "restaurar" ]; then
        echo "cancelado"
        exit 1
    fi
fi

# --clean --if-exists: sem o --if-exists, o restauro grita por cada objeto que ainda nao
# existe e sai com erro numa base de dados vazia.
# O pg_restore devolve codigo != 0 por avisos que nao sao falhas (owner/grant), por isso
# o set -e e desligado a volta desta chamada e o resultado e avaliado a seguir.
set +e
if [[ "$FICHEIRO" == *.gpg ]]; then
    if ! command -v gpg >/dev/null 2>&1; then
        echo "erro: o ficheiro esta cifrado e o gpg nao esta instalado" >&2
        exit 1
    fi
    # A chave privada tem de estar neste chaveiro; o gpg pede a palavra-passe dela.
    gpg --decrypt --quiet "$FICHEIRO"         | docker exec -i "$CONTAINER" pg_restore -U "$DB_USER_NAME" -d "$DB_NAME" --clean --if-exists --no-owner
    CODIGO=${PIPESTATUS[1]}
else
    docker exec -i "$CONTAINER" pg_restore -U "$DB_USER_NAME" -d "$DB_NAME" --clean --if-exists --no-owner < "$FICHEIRO"
    CODIGO=$?
fi
set -e

if [ "$CODIGO" -ne 0 ]; then
    echo "aviso: pg_restore saiu com codigo $CODIGO — confirmar o conteudo antes de dar por bom" >&2
fi

TABELAS=$(docker exec "$CONTAINER" psql -U "$DB_USER_NAME" -d "$DB_NAME" -t -A \
    -c "select count(*) from information_schema.tables where table_schema='public'")
echo "restauro terminado: $TABELAS tabelas em public"
