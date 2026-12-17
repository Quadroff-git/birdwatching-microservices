$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
function New-DemoSecret {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    [BitConverter]::ToString($bytes).Replace('-', '')
}
if (-not (Test-Path secret.env)) {
    @("POSTGRES_PASSWORD=$(New-DemoSecret)", "RABBITMQ_DEFAULT_PASS=$(New-DemoSecret)", "JWT_SECRET=$(New-DemoSecret)") |
        Set-Content secret.env -Encoding ascii
}
.\gradlew.bat -I gradle/demo.gradle --max-workers=2 bootJar
if ($LASTEXITCODE) { exit $LASTEXITCODE }
docker compose -f compose.demo.yaml up -d --build
if ($LASTEXITCODE) { exit $LASTEXITCODE }
Write-Output 'App: http://localhost:8080/api/   Demo mail: http://localhost:8025/'
