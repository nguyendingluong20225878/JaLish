$ErrorActionPreference = 'Stop'
$composeFile = Join-Path $PSScriptRoot '..\infra\compose.yaml'
$lines = & docker compose -f $composeFile logs --no-color --no-log-prefix api 2>$null
if ($LASTEXITCODE -ne 0) { throw 'Structured log gate: cannot read API container logs.' }

$serviceFound = $false
$requestFound = $false
foreach ($line in $lines) {
    try { $record = $line | ConvertFrom-Json -ErrorAction Stop } catch { continue }
    if ($record.'service.name' -eq 'jalish-api' -or $record.service.name -eq 'jalish-api') { $serviceFound = $true }
    if ($record.message -like 'request_complete*' -and
        $record.requestId -match '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$') {
        $requestFound = $true
    }
}
if (-not $serviceFound -or -not $requestFound) {
    throw 'Structured log gate: expected ECS JSON service name and request_complete with UUID requestId; check logging.structured.format.console and MDC.'
}
Write-Output 'PASS structured API log contains service name and requestId; log values were not printed.'
