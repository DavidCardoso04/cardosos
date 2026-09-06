#!/usr/bin/env bash
# Backup da base de dados do CardosOS.
#
# Formato custom (-Fc) e nao SQL simples: e o unico que o pg_restore consegue restaurar
# selectivamente e com --clean --if-exists, que e o que o restore.sh usa.
#
# Variaveis (todas opcionais):
#   BACKUP_GPG_RECIPIENT  chave publica que cifra o dump. Sem ela o dump fica em claro.
#   BACKUP_MIRROR_DIR     pasta para onde se copia o resultado (segundo disco, rede...).
#   BACKUP_REMOTO         destino do rclone, ex. "b2:cardosos-backups". E o unico que
#                         sobrevive a perder a maquina.
#   RETENTION_DAYS        dias a manter (30 por omissao), aplicado nas duas pastas.
set -euo pipefail

CONTAINER="${POSTGRES_CONTAINER:-cardosos-postgres-1}"
DB_NAME="${DB_NAME:-cardosos}"
DB_USER_NAME="${DB_USER:-cardosos}"
BACKUP_DIR="${BACKUP_DIR:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/backups}"
RETENTION_DAYS="${RETENTION_DAYS:-30}"
GPG_RECIPIENT="${BACKUP_GPG_RECIPIENT:-}"
MIRROR_DIR="${BACKUP_MIRROR_DIR:-}"
REMOTO="${BACKUP_REMOTO:-}"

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

# --- verificacao ------------------------------------------------------------------
# Aqui, e nao num cron a parte: depois de cifrado o servidor nao reabre o proprio backup,
# porque so tem a chave publica — e e essa a intencao. Estes segundos, com o ficheiro
# ainda em claro, sao o unico momento em que a maquina pode provar que ele restaura.
#
# Custa uns 15 segundos e um container descartavel, uma vez por dia. Poe-se a 0 para
# saltar, mas entao o backup volta a ser uma suposicao.
if [ "${VERIFICAR_BACKUP:-1}" = "1" ]; then
    if ! "$(dirname "${BASH_SOURCE[0]}")/verificar-backup.sh" "$FICHEIRO"; then
        # Guardado e nao apagado: o culpado tanto pode ser o dump como o verificador, e
        # ja aconteceu ser o verificador. Apagar dados bons por causa de um teste com
        # falhas e pior do que ficar com um ficheiro suspeito no disco.
        #
        # O nome muda de cardosos- para falhado-, que e o que tira o ficheiro do alcance
        # da limpeza por idade e do proprio verificador — nao pode passar por bom.
        FALHADO="$BACKUP_DIR/falhado-$(basename "$FICHEIRO")"
        mv "$FICHEIRO" "$FALHADO"
        echo "erro: o dump nao passou na verificacao — guardado em $FALHADO" >&2
        exit 1
    fi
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

# --- copia para fora da maquina ----------------------------------------------------
# A pasta espelho acima e o remoto aqui resolvem problemas diferentes. A pasta protege de
# apagar por engano; so isto protege de perder o disco, a maquina ou o fornecedor. O
# ficheiro ja vai cifrado, portanto o que fica no fornecedor nao se le sem a chave.
if [ -n "$REMOTO" ]; then
    if ! command -v rclone >/dev/null 2>&1; then
        echo "erro: BACKUP_REMOTO definido mas o rclone nao esta instalado" >&2
        exit 1
    fi
    if ! rclone copy "$FICHEIRO" "$REMOTO"; then
        echo "erro: a copia para $REMOTO falhou" >&2
        exit 1
    fi
    echo "remoto: $REMOTO/$(basename "$FICHEIRO")"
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

# O remoto tem a sua propria limpeza: o find nao la chega.
if [ -n "$REMOTO" ]; then
    if ! rclone delete --min-age "${RETENTION_DAYS}d" "$REMOTO"; then
        echo "aviso: nao foi possivel limpar o antigo em $REMOTO" >&2
    fi
fi

exit 0
