param([switch]$Build)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$envPath = Join-Path $PSScriptRoot '.env'
if (-not (Test-Path -LiteralPath $envPath)) { throw 'Create .env in the project folder and set OPENAI_API_KEY.' }
$apiKey = $null
foreach ($line in [System.IO.File]::ReadAllLines($envPath)) {
    if ($line -match '^\s*OPENAI_API_KEY\s*=\s*(.*?)\s*$') {
        $apiKey = $Matches[1]
        if ($apiKey.Length -ge 2 -and (($apiKey.StartsWith('"') -and $apiKey.EndsWith('"')) -or ($apiKey.StartsWith("'") -and $apiKey.EndsWith("'")))) {
            $apiKey = $apiKey.Substring(1, $apiKey.Length - 2)
        }
    }
}
if ([string]::IsNullOrWhiteSpace($apiKey)) { throw 'Set OPENAI_API_KEY in .env before starting the server.' }
$previousKey = [Environment]::GetEnvironmentVariable('OPENAI_API_KEY', 'Process')
try {
    [Environment]::SetEnvironmentVariable('OPENAI_API_KEY', $apiKey, 'Process')
    $apiKey = $null
    if ($Build) {
        & (Join-Path $PSScriptRoot 'mvnw.cmd') clean package '-Dbnd.skip=true' '-Drewrite.skip=true'
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot 'target\jpetstore.war'))) {
        throw 'WAR is missing. Run start-local.cmd -Build first.'
    }
    & (Join-Path $PSScriptRoot 'mvnw.cmd') cargo:run -P tomcat9
    exit $LASTEXITCODE
} finally {
    [Environment]::SetEnvironmentVariable('OPENAI_API_KEY', $previousKey, 'Process')
    $apiKey = $null
}