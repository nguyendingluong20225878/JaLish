param(
    [int]$MaxOutageMs = 5000,
    [int]$CurlTimeoutSec = 45
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$compose = Join-Path $PSScriptRoot '../../infra/compose.yaml'
$failures = [System.Collections.Generic.List[string]]::new()
$routes = @{
    api = 'http://api:8080'
    proxy = 'http://127.0.0.1'
}

if ($MaxOutageMs -le 0 -or $CurlTimeoutSec -le 0) { throw 'Timeout arguments must be positive.' }

function Assert-Response([string]$route, [string]$path, [int]$expectedCode, [string]$expectedStatus, [int]$limitMs, [int]$requestTimeoutSec = $CurlTimeoutSec) {
    $url = "$($routes[$route])$path"
    $watch = [System.Diagnostics.Stopwatch]::StartNew()
    $raw = & docker compose -f $compose exec -T web curl --silent --show-error --max-time $requestTimeoutSec --write-out 'STATUS=%{http_code};SECONDS=%{time_total}' $url 2>&1
    $curlExit = $LASTEXITCODE
    $watch.Stop()
    $output = [string]($raw -join '')
    if ($curlExit -ne 0) {
        throw "$route$path curl_exit=$curlExit elapsed_ms=$($watch.ElapsedMilliseconds) output=$output"
    }
    if ($output -notmatch '(?s)^(?<body>.*?)STATUS=(?<code>\d{3});SECONDS=(?<seconds>\d+(?:\.\d+)?)$') {
        throw "$route$path unparseable_response elapsed_ms=$($watch.ElapsedMilliseconds) output=$output"
    }
    $body = $Matches.body
    $status = [int]$Matches.code
    $httpMs = [math]::Round([double]::Parse($Matches.seconds, [cultureinfo]::InvariantCulture) * 1000)
    Write-Output "$route$path http=$status body=$body http_ms=$httpMs total_ms=$($watch.ElapsedMilliseconds) curl_exit=$curlExit"
    $json = $body | ConvertFrom-Json -AsHashtable
    if ($status -ne $expectedCode -or $json.Count -ne 1 -or $json.status -ne $expectedStatus) {
        throw "$route$path expected HTTP $expectedCode with status=$expectedStatus"
    }
    if ($limitMs -gt 0 -and $httpMs -gt $limitMs) {
        throw "$route$path exceeded ${limitMs}ms: ${httpMs}ms"
    }
}

try {
    & docker compose -f $compose up -d | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'compose up failed' }
    foreach ($route in @('api', 'proxy')) {
        Assert-Response $route '/health/ready' 200 'ready' 0
    }

    & docker compose -f $compose stop db | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'db stop failed' }
    $dbContainer = & docker compose -f $compose ps --all -q db
    $dbState = & docker inspect -f '{{.State.Status}}' $dbContainer
    if ($LASTEXITCODE -ne 0 -or $dbState -ne 'exited') { throw "db did not stop: $dbState" }
    Write-Output 'db_state=exited'

    foreach ($route in @('api', 'proxy')) {
        foreach ($path in @('/health/live', '/health/ready')) {
            try {
                if ($path -eq '/health/live') {
                    Assert-Response $route $path 200 'live' $MaxOutageMs
                } else {
                    Assert-Response $route $path 503 'not_ready' $MaxOutageMs
                }
            } catch {
                $failures.Add($_.Exception.Message)
                Write-Output "FAIL $($_.Exception.Message)"
            }
        }
    }
} catch {
    $failures.Add($_.Exception.Message)
    Write-Output "FAIL $($_.Exception.Message)"
} finally {
    try {
        & docker compose -f $compose start db | Out-Null
        if ($LASTEXITCODE -ne 0) { throw 'db restart failed' }
        $healthy = $false
        for ($attempt = 0; $attempt -lt 30; $attempt++) {
            $dbContainer = & docker compose -f $compose ps -q db
            $dbHealth = if ($LASTEXITCODE -eq 0 -and $dbContainer) {
                & docker inspect -f '{{.State.Health.Status}}' $dbContainer 2>$null
            }
            if ($LASTEXITCODE -eq 0 -and $dbHealth -eq 'healthy') { $healthy = $true; break }
            Start-Sleep -Seconds 1
        }
        if (-not $healthy) { throw "db did not become healthy: $dbHealth" }
        Write-Output 'db_state=healthy_after_restart'
        foreach ($route in @('api', 'proxy')) {
            $ready = $false
            $recoveryWatch = [System.Diagnostics.Stopwatch]::StartNew()
            while ($recoveryWatch.Elapsed.TotalSeconds -lt 30) {
                try {
                    Assert-Response $route '/health/ready' 200 'ready' 0 5
                    $ready = $true
                    break
                } catch {
                    $lastRecoveryError = $_.Exception.Message
                    Start-Sleep -Seconds 1
                }
            }
            if (-not $ready) { throw "$route recovery timeout: $lastRecoveryError" }
        }
    } catch {
        $failures.Add("restore: $($_.Exception.Message)")
        Write-Output "FAIL restore: $($_.Exception.Message)"
    }
}

if ($failures.Count -gt 0) {
    Write-Output "FAIL count=$($failures.Count)"
    exit 1
}
Write-Output 'PASS readiness outage and DB recovery'
exit 0
