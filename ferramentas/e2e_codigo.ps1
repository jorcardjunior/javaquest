<#
.SYNOPSIS
    Harness do E2E do Monaco com exercicio CODIGO real — EVOLUCAO-3, passo E3-1.

.DESCRIPTION
    Sobe um ambiente de teste ISOLADO do progresso real do Jorge e roda
    ferramentas/verificar_codigo.py contra ele:

      1. recria o banco javaquest_test (vazio) no container Postgres;
      2. sobe o backend na porta 8081 com DB_URL apontando para o banco de
         teste (o Flyway cria o esquema e o importador carrega o conteudo);
      3. semeia tentativas corretas de N1-M01-001..015 para que o seletor
         sirva o unico restante — o CODIGO N1-M01-016;
      4. sobe o frontend na porta 5174 com VITE_API_TARGET para o backend de
         teste;
      5. roda o E2E (Playwright) e repassa o codigo de saida dele.

    O banco real (schema javaquest dentro do banco "postgres") NUNCA e
    tocado: todo SQL mira javaquest_test, e o descarte no final tambem.

    Os containers de IA/Judge0 do Jorge nao sao parados nem reiniciados.

.NOTES
    Windows PowerShell 5.1 + $ErrorActionPreference=Stop transformam cada
    linha de stderr de comandos nativos (docker/psql/taskkill) em erro
    terminal — por isso todos passam pelo Exec-Native, que captura stderr
    com seguranca. O arquivo precisa ser UTF-8 COM BOM para os acentos.

.PARAMETER Manter
    Nao desliga o ambiente no final (util para depurar falhas do E2E).

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File ferramentas/e2e_codigo.ps1
    powershell -ExecutionPolicy Bypass -File ferramentas/e2e_codigo.ps1 -Manter
#>
param(
    [switch]$Manter,
    [int]$PortaBackend = 8081,
    [int]$PortaFrontend = 5174,
    [string]$Container = 'javaquest-pg',
    [string]$BancoTeste = 'javaquest_test'
)

$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
$modulo = 'N1-M01'
$codigoAlvo = 'N1-M01-016'
$logBackend = Join-Path $env:TEMP 'javaquest-e31-backend.log'
$logBackendErr = "$logBackend.err"
$logFrontend = Join-Path $env:TEMP 'javaquest-e31-frontend.log'
$logFrontendErr = "$logFrontend.err"
$errE2E = Join-Path $env:TEMP 'javaquest-e31-e2e-stderr.log'

$script:procBackend = $null
$script:procFrontend = $null
$script:saida = 1

function Write-Ok([string]$m) { Write-Host "[OK] $m" }
function Write-Fail([string]$m) { Write-Host "[FALHA] $m" }

# Executa um comando nativo capturando stdout+stderr sem deixar o
# $ErrorActionPreference=Stop do harness transformar stderr em erro
# terminal (psql/docker/taskkill escrevem avisos no stderr).
function Exec-Native([string]$exe, [string[]]$exeArgs) {
    $pref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $texto = & $exe @exeArgs 2>&1 | Out-String
        $exit = $LASTEXITCODE
    }
    finally {
        $ErrorActionPreference = $pref
    }
    return @{ Saida = $texto.Trim(); Exit = $exit }
}

# psql no banco de teste; o SQL entra por stdin (evita aspas do PowerShell
# x docker x psql). Nunca imprime segredo: o container usa trust local com
# o superuser padrao. -Tela devolve a primeira linha sem cabecalho.
function Psql([string]$sql, [switch]$Tela) {
    $pref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $argsPsql = @('exec', '-i', $Container, 'psql', '-U', 'postgres', '-d', $BancoTeste, '-v', 'ON_ERROR_STOP=1')
        if ($Tela) { $argsPsql += '-tA' }
        $texto = $sql | & docker @argsPsql 2>&1 | Out-String
        $exit = $LASTEXITCODE
    }
    finally {
        $ErrorActionPreference = $pref
    }
    if ($exit -ne 0) { throw "psql falhou (exit $exit): $texto" }
    if ($Tela) {
        foreach ($linha in ($texto -split "`r?`n")) { if ($linha.Trim()) { return $linha.Trim() } }
        return ''
    }
    return $texto
}

function Encerrar-Ambiente {
    foreach ($p in @($script:procBackend, $script:procFrontend)) {
        if ($p -and -not $p.HasExited) {
            Exec-Native 'taskkill' @('/T', '/F', '/PID', "$($p.Id)") | Out-Null
        }
    }
    Start-Sleep -Seconds 2
    # So o banco de teste; o banco real "postgres" nunca entra aqui.
    $r = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-tA', '-c', "SELECT count(*) FROM pg_database WHERE datname = '$BancoTeste'")
    if ($r.Exit -eq 0 -and $r.Saida.Trim() -eq '1') {
        $d = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "DROP DATABASE $BancoTeste")
        if ($d.Exit -ne 0) {
            Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '$BancoTeste'") | Out-Null
            $d = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "DROP DATABASE $BancoTeste")
        }
        if ($d.Exit -eq 0) { Write-Ok "banco $BancoTeste descartado" }
        else { Write-Fail "nao consegui descartar $BancoTeste" }
    }
    Write-Ok "processos de teste encerrados"
}

try {
    # Logs desta rodada (o catch imprime a cauda deles — sem lixo de rodada anterior).
    Remove-Item $logBackend, $logBackendErr, $logFrontend, $logFrontendErr, $errE2E -ErrorAction SilentlyContinue

    # 0. Pre-condicoes: container de pé (do Jorge — só inspeciono) e portas livres.
    $r = Exec-Native 'docker' @('inspect', '-f', '{{.State.Running}}', $Container)
    if ($r.Exit -ne 0 -or $r.Saida -ne 'true') { throw "container $Container nao esta de pé" }
    foreach ($porta in @($PortaBackend, $PortaFrontend)) {
        if (Get-NetTCPConnection -LocalPort $porta -State Listen -ErrorAction SilentlyContinue) {
            throw "porta $porta ja esta ocupada"
        }
    }
    Write-Ok "container $Container de pé; portas $PortaBackend/$PortaFrontend livres"

    # 1. Banco de teste vazio (descarta e recria se sobrou de rodada anterior).
    $r = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-tA', '-c', "SELECT count(*) FROM pg_database WHERE datname = '$BancoTeste'")
    if ($r.Exit -eq 0 -and $r.Saida.Trim() -eq '1') {
        $d = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "DROP DATABASE $BancoTeste")
        if ($d.Exit -ne 0) {
            Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '$BancoTeste'") | Out-Null
            $d = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "DROP DATABASE $BancoTeste")
        }
        if ($d.Exit -ne 0) { throw "nao consegui descartar o $BancoTeste anterior: $($d.Saida)" }
        Write-Ok "banco $BancoTeste anterior descartado"
    }
    $r = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-c', "CREATE DATABASE $BancoTeste")
    if ($r.Exit -ne 0) { throw "CREATE DATABASE falhou: $($r.Saida)" }
    $r = Exec-Native 'docker' @('exec', $Container, 'psql', '-U', 'postgres', '-d', $BancoTeste, '-c', "GRANT CREATE ON DATABASE $BancoTeste TO PUBLIC")
    if ($r.Exit -ne 0) { throw "GRANT falhou: $($r.Saida)" }
    Write-Ok "banco $BancoTeste criado vazio"

    # 2. Backend de teste sobre o banco de teste.
    $env:SERVER_PORT = "$PortaBackend"
    $env:DB_URL = "jdbc:postgresql://localhost:5432/$BancoTeste"
    $script:procBackend = Start-Process -FilePath 'cmd.exe' `
        -ArgumentList '/c', 'mvnw.cmd', 'spring-boot:run' `
        -WorkingDirectory (Join-Path $raiz 'backend') `
        -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput $logBackend -RedirectStandardError $logBackendErr
    Write-Ok "backend iniciado (PID $($script:procBackend.Id)); aguardando /api/saude (ate 240s)..."
    $deadline = (Get-Date).AddSeconds(240)
    $saude = $false
    while ((Get-Date) -lt $deadline) {
        try {
            $r = Invoke-WebRequest "http://localhost:$PortaBackend/api/saude" -UseBasicParsing -TimeoutSec 5
            if ($r.StatusCode -eq 200) { $saude = $true; break }
        }
        catch { Start-Sleep -Milliseconds 1500 }
    }
    if (-not $saude) { throw "backend nao respondeu /api/saude em 240s (veja $logBackend)" }
    Write-Ok "/api/saude respondeu"

    # 3. Espera a importacao do conteudo terminar (marcador no log do backend).
    $deadline = (Get-Date).AddSeconds(300)
    $importado = $false
    while ((Get-Date) -lt $deadline) {
        if (Select-String -Path $logBackend -Pattern 'Conteudo importado de' -SimpleMatch -Quiet -ErrorAction SilentlyContinue) {
            $importado = $true
            break
        }
        Start-Sleep -Milliseconds 1500
    }
    if (-not $importado) { throw "importacao do conteudo nao terminou em 300s (veja $logBackend)" }
    $linha = Select-String -Path $logBackend -Pattern 'Conteudo importado de' -SimpleMatch | Select-Object -First 1
    Write-Ok ($linha.Line.Trim())

    # 4. Seed: marca N1-M01-001..015 como respondidos/corretos; sobra o 016
    #    (unico CODIGO do modulo) como unico candidato do seletor.
    $sql = @"
INSERT INTO javaquest.tentativa (usuario_id, exercicio_codigo, correto, resposta, primeira_tentativa)
SELECT 1, '$modulo-' || lpad(i::text, 3, '0'), true, '{}'::jsonb, true
FROM generate_series(1, 15) i;
"@
    Psql $sql | Out-Null
    $semejados = Psql "SELECT count(*) FROM javaquest.tentativa WHERE correto AND exercicio_codigo LIKE '$modulo-%';" -Tela
    if ("$semejados" -ne '15') { throw "seed esperado 15, encontrei $semejados" }
    Write-Ok "seed aplicado: 15 tentativas corretas de $modulo-001..015"

    # 5. O seletor agora serve o CODIGO?
    $r = Invoke-WebRequest "http://localhost:$PortaBackend/api/modulos/$modulo/proximo" -UseBasicParsing -TimeoutSec 10
    $proximo = ($r.Content | ConvertFrom-Json).codigo
    if ($proximo -ne $codigoAlvo) { throw "API serve $proximo como proximo; esperado $codigoAlvo" }
    Write-Ok "API serve $codigoAlvo como proximo do $modulo"

    # 6. Frontend de teste apontando para o backend de teste.
    #    --bypass-lock: o Vite tem um plugin (vite:command-lock) que recusa um
    #    segundo dev server do mesmo projeto enquanto o dev server do Jorge
    #    (porta 5173) estiver de pé — e ele NÃO pode ser parado. A flag só
    #    afeta este processo de teste.
    $env:VITE_API_TARGET = "http://localhost:$PortaBackend"
    $script:procFrontend = Start-Process -FilePath 'cmd.exe' `
        -ArgumentList '/c', "npm run dev -- --port $PortaFrontend --strictPort --bypass-lock" `
        -WorkingDirectory (Join-Path $raiz 'frontend') `
        -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput $logFrontend -RedirectStandardError $logFrontendErr
    $deadline = (Get-Date).AddSeconds(90)
    $pronto = $false
    while ((Get-Date) -lt $deadline) {
        try {
            $r = Invoke-WebRequest "http://localhost:$PortaFrontend/" -UseBasicParsing -TimeoutSec 5
            if ($r.StatusCode -eq 200) { $pronto = $true; break }
        }
        catch { Start-Sleep -Milliseconds 1000 }
    }
    if (-not $pronto) { throw "frontend nao respondeu em 90s (veja $logFrontend e $logFrontendErr)" }
    Write-Ok "frontend de pé em http://localhost:$PortaFrontend (API -> $PortaBackend)"

    # 7. O E2E em si: a saída dele (stdout) flui direto — é a evidência R4.
    #    O stderr vai para arquivo para não derrubar o harness em um traceback.
    $pref = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        python (Join-Path $raiz 'ferramentas\verificar_codigo.py') "http://localhost:$PortaFrontend/" "http://localhost:$PortaBackend" 2>$errE2E
        $script:saida = $LASTEXITCODE
    }
    finally {
        $ErrorActionPreference = $pref
    }
    if ($script:saida -ne 0 -and (Test-Path $errE2E) -and (Get-Item $errE2E).Length -gt 0) {
        Write-Host '--- stderr do python (E2E) ---'
        Get-Content $errE2E -Tail 20 | ForEach-Object { Write-Host $_ }
    }
}
catch {
    Write-Fail $_.Exception.Message
    foreach ($arquivo in @($logBackend, $logFrontend, $logFrontendErr)) {
        if (Test-Path $arquivo) {
            Write-Host "--- ultimas linhas de $arquivo ---"
            Get-Content $arquivo -Tail 15 | ForEach-Object { Write-Host $_ }
        }
    }
    $script:saida = 1
}
finally {
    if ($Manter) {
        Write-Ok "ambiente MANTIDO de pé (-Manter): backend $PortaBackend, frontend $PortaFrontend, banco $BancoTeste"
    }
    else {
        Encerrar-Ambiente
    }
}

if ($script:saida -eq 0) {
    Write-Host ''
    Write-Host 'HARNESS: APROVADO'
}
else {
    Write-Host ''
    Write-Host 'HARNESS: REPROVADO'
}
exit $script:saida
