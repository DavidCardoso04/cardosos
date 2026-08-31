#!/usr/bin/env bash
# Backup da base de dados do CardosOS.
#
# Formato custom (-Fc) e nao SQL simples: e o unico que o pg_restore consegue restaurar
# selectivamente e com --clean --if-exists, que e o que o restore.sh usa.
#
# Variaveis (todas opcionais):
#   BACKUP_GPG_RECIPIENT  chave publica que cifra o dump. Sem ela o dump fica em claro.
#   BACKUP_MIRROR_DIR     pasta para onde se copia o resultado (segundo disco, rede...).
#   RETENTION_DAYS        dias a manter (30 por omissao), aplicado nas duas pastas.
set -euo pipefail

CONTAINER="${POSTGRES_CONTAINER:-cardosos-postgres-1}"
DB_NAME="${DB_NAME:-cardosos}"
DB_USER_NAME="${DB_USER:-cardosos}"
BACKUP_DIR="${BACKUP_DIR:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/backups}"
RETENTION_DAYS="${RETENTION_DAYS:-30}"
GPG_RECIPIENT="${BACKUP_GPG_RECIPIENT:-}"
MIRROR_DIR="${BACKUP_MIRROR_DIR:-}"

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

# --- cifra ------------------------------------------------------------------------
# Chave publica e nao palavra-passe: o servidor cifra mas nao decifra. Quem entrar no
# servidor leva backups que nao consegue abrir. O dump tem mensagens de contacto de
# pessoas reais — nao e o mesmo que perder codigo.
if [ -n "$GPG_RECIPIENT" ]; then
    if ! command -v gpg >/dev/null 2>&1; then
        echo "erro: BACKUP_GPG_RECIPIENT definido mas o gpg nao esta instalado" >&2
        rm -f "$FICHEIRO"
        exit 1
    fi
    # --trust-model always: a chave e a nossa e foi importada de proposito; sem isto o
    # gpg pede confirmacao interativa e o cron fica pendurado para sempre.
    if ! gpg --batch --yes --trust-model always --recipient "$GPG_RECIPIENT" \
             --output "$FICHEIRO.gpg" --encrypt "$FICHEIRO"; then
        echo "erro: a cifra falhou — o dump em claro foi apagado" >&2
        rm -f "$FICHEIRO" "$FICHEIRO.gpg"
        exit 1
    fi
    # O dump em claro nao pode ficar no disco depois de existir a versao cifrada.
    rm -f "$FICHEIRO"
    FICHEIRO="$FICHEIRO.gpg"
else
    echo "aviso: sem BACKUP_GPG_RECIPIENT — o dump fica em claro" >&2
fi

echo "backup: $FICHEIRO ($(du -h "$FICHEIRO" | cut -f1))"

# --- copia para fora --------------------------------------------------------------
# Uma segunda pasta protege de apagar por engano. NAO protege de perder o disco nem a
# maquina: para isso o destino tem de estar noutro sitio (montagem de rede, remoto).
if [ -n "$MIRROR_DIR" ]; then
    mkdir -p "$MIRROR_DIR"
    cp "$FICHEIRO" "$MIRROR_DIR/"
    echo "copia: $MIRROR_DIR/$(basename "$FICHEIRO")"
fi

# --- limpeza -----------------------------------------------------------------------
limpar() {
    local pasta="$1"
    [ -d "$pasta" ] || return 0
    local apagados
    apagados=$(find "$pasta" -name 'cardosos-*.dump*' -type f -mtime "+$RETENTION_DAYS" -print -delete | wc -l)
    if [ "$apagados" -gt 0 ]; then
        echo "limpeza: $apagados ficheiro(s) com mais de $RETENTION_DAYS dias em $pasta"
    fi
}

limpar "$BACKUP_DIR"
[ -n "$MIRROR_DIR" ] && limpar "$MIRROR_DIR"
exit 0
