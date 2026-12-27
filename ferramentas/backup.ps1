# Backup do schema `javaquest` do container local (javaquest-pg).
# Uso (Windows PowerShell):  .\ferramentas\backup.ps1
# O dump é salvo em `backups/javaquest-<data-hora>.dump` (pasta ignorada pelo Git).
$ErrorActionPreference = 'Stop'

$raiz = Split-Path -Parent $PSScriptRoot
$pasta = Join-Path $raiz 'backups'
New-Item -ItemType Directory -Force -Path $pasta | Out-Null

$carimbo = Get-Date -Format 'yyyyMMdd-HHmmss'
$nome = "javaquest-$carimbo.dump"

docker exec javaquest-pg pg_dump -U postgres -d postgres -n javaquest -Fc -f "/tmp/$nome"
if ($LASTEXITCODE -ne 0) { throw 'pg_dump falhou.' }

docker cp "javaquest-pg:/tmp/$nome" (Join-Path $pasta $nome)
if ($LASTEXITCODE -ne 0) { throw 'docker cp falhou.' }

docker exec javaquest-pg rm -f "/tmp/$nome" | Out-Null

Write-Host "Backup salvo em backups\$nome"
Write-Host "Restaurar: docker cp `"backups\$nome`" javaquest-pg:/tmp/bkp.dump; docker exec javaquest-pg pg_restore -U postgres -d postgres --clean --if-exists -n javaquest /tmp/bkp.dump"
