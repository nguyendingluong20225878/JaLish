param([string]$BaseUrl = 'http://127.0.0.1:5173')

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$compose = Join-Path $PSScriptRoot '../../infra/compose.yaml'
$session = [Microsoft.PowerShell.Commands.WebRequestSession]::new()
$headers = @{ 'X-JaLish-Demo' = '1' }
$failed = $false
$dbStopped = $false

function Assert-DependencyUnavailable([string]$path, [string]$method, [string]$body = '') {
    $request = @{ Uri = "$BaseUrl$path"; Method = $method; WebSession = $session;
        SkipHttpErrorCheck = $true; TimeoutSec = 10 }
    if ($method -eq 'Post') {
        $request.Headers = $headers
        $request.ContentType = 'application/json'
        $request.Body = $body
    }
    $watch = [System.Diagnostics.Stopwatch]::StartNew()
    $response = Invoke-WebRequest @request
    $watch.Stop()
    $errorBody = $response.Content | ConvertFrom-Json
    $fields = @($errorBody.PSObject.Properties.Name | Sort-Object)
    $expectedFields = @('code', 'message', 'requestId')
    $requestId = [guid]::Empty
    $validId = [guid]::TryParse([string]$errorBody.requestId, [ref]$requestId)
    Write-Output "$method $path db_stopped http=$($response.StatusCode) code=$($errorBody.code) elapsed_ms=$($watch.ElapsedMilliseconds)"
    if ($response.StatusCode -ne 503 -or $watch.ElapsedMilliseconds -gt 5000 -or
        $errorBody.code -ne 'DEPENDENCY_UNAVAILABLE' -or
        $errorBody.message -ne 'The connected demo is temporarily unavailable. Retry the same request.' -or
        -not $validId -or (Compare-Object $fields $expectedFields)) {
        throw "$method $path did not return the agreed 503 contract within 5000ms"
    }
}

try {
    $null = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/sessions" -Method Post -Headers $headers `
        -ContentType 'application/json' -Body '{}' -WebSession $session
    $profile = '{"knownLanguage":"en","targetLanguage":"ja","knownLevel":"A2","targetLevel":"N5"}'
    $null = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/profile" -Method Put -Headers $headers `
        -ContentType 'application/json' -Body $profile -WebSession $session
    $unit = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/unit" -WebSession $session
    $attempt = @{
        attemptId = [guid]::NewGuid().ToString()
        unitRevisionId = $unit.unit.revisionId
        questionId = $unit.unit.question.id
        optionId = $unit.unit.question.options[0].id
    } | ConvertTo-Json -Compress
    $result = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/attempts" -Method Post -Headers $headers `
        -ContentType 'application/json' -Body $attempt -WebSession $session
    if (-not $result.reviewReady) { throw 'attempt setup failed' }
    $cards = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/reviews?direction=en_to_ja" -WebSession $session
    $card = $cards.cards[0]
    $review = @{
        eventId = [guid]::NewGuid().ToString()
        pairId = $card.pairId
        pairRevisionId = $card.pairRevisionId
        direction = 'en_to_ja'
        baseVersion = $card.version
        rating = 3
    } | ConvertTo-Json -Compress
    Write-Output 'setup: unit, attempt and due review available'

    & docker compose -f $compose stop db | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'db stop failed' }
    $dbStopped = $true
    Assert-DependencyUnavailable '/api/v1/demo/unit' 'Get'
    Assert-DependencyUnavailable '/api/v1/demo/reviews?direction=en_to_ja' 'Get'
    Assert-DependencyUnavailable '/api/v1/demo/reviews' 'Post' $review
    Assert-DependencyUnavailable '/api/v1/demo/sessions' 'Post' '{}'
} catch {
    Write-Output "FAIL $($_.Exception.Message)"
    $failed = $true
} finally {
    & docker compose -f $compose start db | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Output 'FAIL db restart failed'
        $failed = $true
    } else {
        $healthy = $false
        for ($i = 0; $i -lt 30; $i++) {
            $dbContainer = & docker compose -f $compose ps -q db
            $dbHealth = if ($LASTEXITCODE -eq 0 -and $dbContainer) {
                & docker inspect -f '{{.State.Health.Status}}' $dbContainer 2>$null
            }
            if ($LASTEXITCODE -eq 0 -and $dbHealth -eq 'healthy') { $healthy = $true; break }
            Start-Sleep -Seconds 1
        }
        if (-not $healthy) { Write-Output 'FAIL db not healthy after restart'; $failed = $true }
        else {
            Write-Output 'db_state=healthy_after_restart'
            $ready = $false
            for ($i = 0; $i -lt 30; $i++) {
                try {
                    $response = Invoke-WebRequest -Uri "$BaseUrl/health/ready" -SkipHttpErrorCheck -TimeoutSec 5
                    if ($response.StatusCode -eq 200 -and ($response.Content | ConvertFrom-Json).status -eq 'ready') {
                        $ready = $true
                        break
                    }
                } catch { }
                Start-Sleep -Seconds 1
            }
            if (-not $ready) { Write-Output 'FAIL API readiness did not recover'; $failed = $true }
            else { Write-Output 'api_state=ready_after_restart' }
        }
    }
}

if (-not $failed -and $dbStopped) {
    try {
        $unit = Invoke-WebRequest -Uri "$BaseUrl/api/v1/demo/unit" -WebSession $session
        $saved = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/reviews" -Method Post -Headers $headers `
            -ContentType 'application/json' -Body $review -WebSession $session
        $retry = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/reviews" -Method Post -Headers $headers `
            -ContentType 'application/json' -Body $review -WebSession $session
        if ($unit.StatusCode -ne 200 -or -not $saved.accepted -or $saved.scheduleVersion -ne 1 -or
            $retry.scheduleVersion -ne $saved.scheduleVersion -or $retry.dueAt -ne $saved.dueAt) {
            throw 'unit or review retry failed after DB restart'
        }
        Write-Output 'recovery: unit HTTP 200; review accepted once; same event retry preserved version/dueAt'
    } catch {
        Write-Output "FAIL recovery: $($_.Exception.Message)"
        $failed = $true
    }
}

if ($failed) { exit 1 }
Write-Output 'PASS DB outage contract check'
exit 0
