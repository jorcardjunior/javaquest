#!/usr/bin/env sh
# Backup do schema `javaquest` do container local (javaquest-pg).
# Uso (Linux/macOS):  sh ferramentas/backup.sh
# O dump é salvo em `backups/javaquest-<data-hora>.dump` (pasta ignorada pelo Git).
set -e

raiz="$(cd "$(dirname "$0")/.." && pwd)"
pasta="$raiz/backups"
mkdir -p "$pasta"

carimbo="$(date +%Y%m%d-%H%M%S)"
nome="javaquest-$carimbo.dump"

docker exec javaquest-pg pg_dump -U postgres -d postgres -n javaquest -Fc -f "/tmp/$nome"
docker cp "javaquest-pg:/tmp/$nome" "$pasta/$nome"
docker exec javaquest-pg rm -f "/tmp/$nome" >/dev/null

echo "Backup salvo em backups/$nome"
echo "Restaurar: docker cp \"backups/$nome\" javaquest-pg:/tmp/bkp.dump && docker exec javaquest-pg pg_restore -U postgres -d postgres --clean --if-exists -n javaquest /tmp/bkp.dump"
