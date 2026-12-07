param([switch]$Build)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$envPath = Join-Path $PSScriptRoot '.env'
if (-not (Test-Path -LiteralPath $envPath)) { throw 'Create .env and set OPENAI_API_KEY.' }
$settings = @{}
foreach ($line in [IO.File]::ReadAllLines($envPath)) {
    if ($line -match '^\s*(OPENAI_API_KEY|OPENAI_MODEL|OPENAI_IMAGE_MODEL)\s*=\s*(.*?)\s*$') {
        $name = $Matches[1]; $value = $Matches[2]
        if ($value.Length -ge 2 -and (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'")))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        if (-not [string]::IsNullOrWhiteSpace($value)) { $settings[$name] = $value }
    }
}
if (-not $settings.ContainsKey('OPENAI_API_KEY')) { throw 'Set OPENAI_API_KEY in .env.' }
$previous = @{}
$ownedPython = $null
function Image-Health {
    try {
        $health = Invoke-RestMethod -Uri 'http://127.0.0.1:8000/' -TimeoutSec 2
        if ($health.status -eq 'running' -and $health.device -in @('cpu','cuda')) { return $health }
    } catch { }
    return $null
}
function Has-EmbeddingRoute {
    try {
        $api = Invoke-RestMethod -Uri 'http://127.0.0.1:8000/openapi.json' -TimeoutSec 3
        return ($null -ne $api.paths.'/embedding'.post)
    } catch { return $false }
}
function Port-Open {
    $socket = New-Object System.Net.Sockets.TcpClient
    try { return ($socket.ConnectAsync('127.0.0.1',8000).Wait(400) -and $socket.Connected) }
    catch { return $false }
    finally { $socket.Dispose() }
}
try {
    if ($Build) {
        & (Join-Path $PSScriptRoot 'mvnw.cmd') clean package '-Dbnd.skip=true' '-Drewrite.skip=true' '-Dlicense.skip=true'
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot 'target\jpetstore.war'))) {
        throw 'WAR is missing. Run start-local.cmd -Build first.'
    }
    $health = Image-Health
    if ($health) {
        if (-not (Has-EmbeddingRoute)) { throw 'Port 8000 is occupied by a different service.' }
        Write-Host ('Reusing existing image server: ' + $health.device) -ForegroundColor Green
    } else {
        if (Port-Open) { throw 'Port 8000 is occupied or the image server is still starting. Check the existing process.' }
        $pythonRoot = Join-Path $PSScriptRoot 'python-server'
        $python = Join-Path $pythonRoot '.venv\Scripts\python.exe'
        if (-not (Test-Path -LiteralPath $python)) {
            $common = (git rev-parse --path-format=absolute --git-common-dir | Select-Object -First 1)
            if ($LASTEXITCODE -eq 0 -and $common) {
                $originalRoot = Split-Path -Parent $common
                $python = Join-Path $originalRoot 'python-server\.venv\Scripts\python.exe'
            }
        }
        if (-not (Test-Path -LiteralPath $python)) { throw 'Python virtual environment not found. Set up python-server/.venv first.' }
        if (-not (Test-Path -LiteralPath (Join-Path $pythonRoot 'main.py'))) { throw 'python-server/main.py is missing.' }
        $stdout = Join-Path $PSScriptRoot 'target\image-server-stdout.log'
        $stderr = Join-Path $PSScriptRoot 'target\image-server-stderr.log'
        Write-Host 'Starting BioCLIP image server...' -ForegroundColor Cyan
        $ownedPython = Start-Process -FilePath $python -ArgumentList @('-m','uvicorn','main:app','--host','127.0.0.1','--port','8000') -WorkingDirectory $pythonRoot -RedirectStandardOutput $stdout -RedirectStandardError $stderr -WindowStyle Hidden -PassThru
        $deadline = (Get-Date).AddSeconds(240)
        do {
            if ($ownedPython.HasExited) { throw "Image server exited. See $stderr" }
            $health = Image-Health
            if ($health) { break }
            Start-Sleep -Seconds 1
        } while ((Get-Date) -lt $deadline)
        if (-not $health -or -not (Has-EmbeddingRoute)) { throw "Image server not ready. See $stderr" }
        Write-Host ('Image server ready: ' + $health.device) -ForegroundColor Green
    }
    foreach ($name in $settings.Keys) {
        $previous[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
        [Environment]::SetEnvironmentVariable($name, $settings[$name], 'Process')
    }
    Write-Host 'Starting JPetStore Java server...' -ForegroundColor Cyan
    & (Join-Path $PSScriptRoot 'mvnw.cmd') cargo:run -P tomcat9
    exit $LASTEXITCODE
} finally {
    foreach ($name in $previous.Keys) { [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process') }
    $settings.Clear()
    if ($null -ne $ownedPython -and -not $ownedPython.HasExited) {
        # Stop only the process tree launched by this invocation, never an existing server.
        & taskkill.exe /PID $ownedPython.Id /T /F 2>$null | Out-Null
    }
}
