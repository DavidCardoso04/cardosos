#!/usr/bin/env bash
# Atualiza a producao para um commit. Corre no servidor, chamado pelo GitHub Actions.
#
# Esta e a unica coisa que a chave de deploy consegue fazer. No authorized_keys ela esta
# presa a este ficheiro com command="...", portanto quem tiver a chave dispara um deploy
# e mais nada: nao ha shell, nao ha tunel, nao ha leitura do .env.
#
# O commit chega em SSH_ORIGINAL_COMMAND, que e o que o cliente pediu antes de o
# command= o substituir. Nao se confia nele: so passa se forem 40 digitos hexadecimais.
# Sem essa validacao, uma linha com ; ou $() era executada por este script.
#
# Instalar no ~/.ssh/authorized_keys do utilizador david, tudo numa linha:
#
#   command="/home/david/cardosos/scripts/deploy.sh",no-port-forwarding,\
#   no-agent-forwarding,no-X11-forwarding,no-pty ssh-ed25519 AAAA... deploy@github
#
set -euo pipefail

PROJETO="${PROJETO:-$HOME/cardosos}"
COMPOSE="docker compose -f docker-compose.prod.yml"

COMMIT="${SSH_ORIGINAL_COMMAND:-}"
if [[ ! "$COMMIT" =~ ^[0-9a-f]{40}$ ]]; then
    echo "erro: esperava o SHA do commit, 40 digitos hexadecimais; recebi '${COMMIT}'" >&2
    exit 2
fi

cd "$PROJETO"

echo "==> commit $COMMIT"

# O .env fica de fora do git e leva os segredos; so lhe tocamos nesta linha.
sed -i "s/^IMAGE_TAG=.*/IMAGE_TAG=$COMMIT/" .env
grep -q "^IMAGE_TAG=$COMMIT$" .env || { echo "erro: IMAGE_TAG nao ficou escrito no .env" >&2; exit 1; }

# reset --hard e nao pull: a producao segue o main e nao tem alteracoes proprias para
# preservar. O clean sem -x limpa ficheiros que sairam do repositorio sem apagar o .env
# nem os backups, que estao no .gitignore.
git fetch --quiet origin
git reset --quiet --hard "$COMMIT"
git clean --quiet -fd

$COMPOSE pull
$COMPOSE up -d

# Sem isto o workflow ficava verde com o site em baixo: o `up -d` devolve 0 assim que
# lanca os containers, e as migracoes do Flyway ainda nem correram.
echo "==> a esperar pelo backend"
for _ in $(seq 1 60); do
    estado=$(docker inspect -f '{{.State.Health.Status}}' cardosos-backend-1 2>/dev/null || echo ausente)
    [ "$estado" = "healthy" ] && break
    sleep 5
done
if [ "${estado:-}" != "healthy" ]; then
    echo "erro: o backend nao ficou saudavel. Ultimas linhas:" >&2
    $COMPOSE logs --tail=40 backend >&2
    exit 1
fi

$COMPOSE ps
echo "==> deploy concluido"
