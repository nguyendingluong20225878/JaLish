param([string]$BaseUrl = 'http://127.0.0.1:5173')

$ErrorActionPreference = 'Stop'
$dockerCommand = (Get-Command docker -ErrorAction SilentlyContinue | Select-Object -First 1).Source
if (-not $dockerCommand -and $env:LOCALAPPDATA) {
    $fallback = Join-Path $env:LOCALAPPDATA 'Programs\DockerDesktop\resources\bin\docker.exe'
    if (Test-Path -LiteralPath $fallback) { $dockerCommand = $fallback }
}
if (-not $dockerCommand) { throw 'Migration restart gate: Docker Compose CLI was not found.' }
$composeFile = Join-Path $PSScriptRoot '..\infra\compose.yaml'

function Get-DbCount([string]$query, [string]$label) {
    $value = & $dockerCommand compose -f $composeFile exec -T db psql -X -q -t -A -v ON_ERROR_STOP=1 -U jalish -d jalish -c $query 2>$null
    if ($LASTEXITCODE -ne 0 -or $value -notmatch '^\d+$') {
        throw "Migration restart gate: cannot read $label from the CI PostgreSQL container."
    }
    return [int]$value
}

function Wait-Ready {
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        try {
            $response = Invoke-WebRequest -Uri "$BaseUrl/health/ready" -TimeoutSec 2 -SkipHttpErrorCheck
            if ($response.StatusCode -eq 200 -and ($response.Content | ConvertFrom-Json).status -eq 'ready') { return }
        } catch { }
        Start-Sleep -Seconds 2
    }
    throw 'Migration restart gate: API readiness did not return 200 after restart; inspect API migration logs.'
}

$historyBefore = Get-DbCount 'SELECT count(*) FROM flyway_schema_history WHERE success' 'successful migration history'
$failedBefore = Get-DbCount 'SELECT count(*) FROM flyway_schema_history WHERE NOT success' 'failed migration history'
$unitsBefore = Get-DbCount 'SELECT count(*) FROM demo_units' 'demo unit fixture'
if ($historyBefore -lt 1 -or $failedBefore -ne 0 -or $unitsBefore -lt 1) {
    throw 'Migration restart gate: first startup has missing/failed migration or missing demo fixture.'
}

& $dockerCommand compose -f $composeFile restart api | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Migration restart gate: docker compose restart api failed.' }
Wait-Ready

$historyAfter = Get-DbCount 'SELECT count(*) FROM flyway_schema_history WHERE success' 'migration history after restart'
$failedAfter = Get-DbCount 'SELECT count(*) FROM flyway_schema_history WHERE NOT success' 'failed migration history after restart'
$unitsAfter = Get-DbCount 'SELECT count(*) FROM demo_units' 'demo unit fixture after restart'
if ($historyAfter -ne $historyBefore -or $failedAfter -ne 0) {
    throw 'Migration restart gate: Flyway history changed or contains a failed migration after API restart.'
}
if ($unitsAfter -ne $unitsBefore) {
    throw 'Migration restart gate: demo unit fixture changed after API restart.'
}
Write-Output "PASS migration restart: $historyAfter successful migrations, $unitsAfter demo units, readiness 200."
