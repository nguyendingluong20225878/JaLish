param([string]$BaseUrl = 'http://127.0.0.1:5173')

$ErrorActionPreference = 'Stop'
$headers = @{ 'X-JaLish-Demo' = '1' }
$webSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession

$homeResponse = $null
$live = $null
$ready = $null
for ($attemptNo = 0; $attemptNo -lt 30; $attemptNo++) {
    try {
        $homeResponse = Invoke-WebRequest -Uri "$BaseUrl/" -UseBasicParsing -TimeoutSec 2
        $live = Invoke-RestMethod -Uri "$BaseUrl/health/live" -TimeoutSec 2
        $ready = Invoke-RestMethod -Uri "$BaseUrl/health/ready" -TimeoutSec 2
        if ($homeResponse.StatusCode -eq 200 -and $live.status -eq 'live' -and $ready.status -eq 'ready') { break }
    } catch { }
    Start-Sleep -Seconds 2
}
$openApi = Invoke-WebRequest -Uri "$BaseUrl/v3/api-docs" -UseBasicParsing
if ($homeResponse.StatusCode -ne 200 -or $live.status -ne 'live' -or $ready.status -ne 'ready' -or
    $openApi.Headers['Content-Type'] -notlike 'application/json*' -or
    $openApi.Content -notlike '*/api/v1/demo/reviews*') {
    throw 'Web, health, or OpenAPI smoke check failed.'
}

$null = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/sessions" -Method Post -Headers $headers `
    -ContentType 'application/json' -Body '{}' -WebSession $webSession
$profile = @{ knownLanguage = 'en'; targetLanguage = 'ja'; knownLevel = 'A2'; targetLevel = 'N5' } | ConvertTo-Json -Compress
$null = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/profile" -Method Put -Headers $headers `
    -ContentType 'application/json' -Body $profile -WebSession $webSession

$lesson = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/unit" -WebSession $webSession
if ($lesson.unit.title -ne 'Self-introduction' -or $lesson.unit.pairs.Count -ne 2 -or
    $lesson.unit.question.options.Count -ne 3 -or
    $lesson.unit.question.PSObject.Properties.Name -contains 'correctOptionId') {
    throw 'Unit contract smoke check failed.'
}

$attempt = @{
    attemptId = [guid]::NewGuid().ToString()
    unitRevisionId = $lesson.unit.revisionId
    questionId = $lesson.unit.question.id
    optionId = $lesson.unit.question.options[0].id
} | ConvertTo-Json -Compress
$result = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/attempts" -Method Post -Headers $headers `
    -ContentType 'application/json' -Body $attempt -WebSession $webSession
if (-not $result.correct -or -not $result.reviewReady) { throw 'Attempt smoke check failed.' }

$cards = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/reviews?direction=en_to_ja" -WebSession $webSession
if ($cards.cards.Count -ne 2) { throw 'Due cards smoke check failed.' }
$card = $cards.cards[0]
$reviewObject = @{
    eventId = [guid]::NewGuid().ToString()
    pairId = $card.pairId
    pairRevisionId = $card.pairRevisionId
    direction = 'en_to_ja'
    baseVersion = $card.version
    rating = 3
}
$review = $reviewObject | ConvertTo-Json -Compress
$saved = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/reviews" -Method Post -Headers $headers `
    -ContentType 'application/json' -Body $review -WebSession $webSession
$retry = Invoke-RestMethod -Uri "$BaseUrl/api/v1/demo/reviews" -Method Post -Headers $headers `
    -ContentType 'application/json' -Body $review -WebSession $webSession
if (-not $saved.accepted -or $saved.scheduleVersion -ne 1 -or
    $retry.scheduleVersion -ne $saved.scheduleVersion -or $retry.dueAt -ne $saved.dueAt) {
    throw 'Review retry smoke check failed.'
}

$reviewObject.eventId = [guid]::NewGuid().ToString()
$staleBody = $reviewObject | ConvertTo-Json -Compress
$stale = Invoke-WebRequest -Uri "$BaseUrl/api/v1/demo/reviews" -Method Post -Headers $headers `
    -ContentType 'application/json' -Body $staleBody -WebSession $webSession -SkipHttpErrorCheck
if ($stale.StatusCode -ne 409 -or ($stale.Content | ConvertFrom-Json).code -ne 'STALE_REVIEW') {
    throw 'Stale baseVersion smoke check failed.'
}

Write-Output 'PASS: web, health, OpenAPI, session, profile, unit, attempt, review retry, stale baseVersion'
