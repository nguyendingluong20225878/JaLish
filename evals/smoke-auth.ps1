$ErrorActionPreference = 'Stop'
$base = 'http://localhost:5173/api/v1'
$mailpit = 'http://localhost:8025/api/v1'
$email = 'smoke-' + [guid]::NewGuid().ToString('N') + '@example.invalid'
$password = 'local-smoke-password-only'
$session = [Microsoft.PowerShell.Commands.WebRequestSession]::new()

function Send-Json($path, $body, $csrf, $webSession) {
    $headers = @{ 'X-XSRF-TOKEN' = $csrf }
    Invoke-WebRequest -Uri "$base$path" -Method Post -Body ($body | ConvertTo-Json -Compress) `
        -ContentType 'application/json' -Headers $headers -WebSession $webSession -SkipHttpErrorCheck
}
function Require-Status($response, $status, $step) {
    if ($response.StatusCode -ne $status) { throw "$step returned $($response.StatusCode), expected $status" }
}

$csrfResponse = Invoke-RestMethod -Uri "$base/auth/csrf" -WebSession $session
$csrf = $csrfResponse.token
if (-not $csrf) { throw 'CSRF token was not issued' }
$register = Send-Json '/auth/register' @{ email = $email; password = $password } $csrf $session
Require-Status $register 202 'register'

$messageId = $null
for ($attempt = 0; $attempt -lt 20; $attempt++) {
    $messages = Invoke-RestMethod -Uri "$mailpit/messages"
    $match = $messages.messages | Where-Object { $_.To -and ($_.To | ConvertTo-Json -Compress) -match [regex]::Escape($email) } | Select-Object -First 1
    if ($match) { $messageId = $match.ID; break }
    Start-Sleep -Milliseconds 750
}
if (-not $messageId) { throw 'Mailpit did not receive the verification email' }
$message = Invoke-RestMethod -Uri "$mailpit/message/$messageId"
if ($message.Text -notmatch '#token=([A-Za-z0-9_-]{43})') { throw 'Verification link was not found' }
$verificationToken = $Matches[1]
$verify = Send-Json '/auth/verify' @{ token = $verificationToken } $csrf $session
Require-Status $verify 200 'verify'
$verifyAgain = Send-Json '/auth/verify' @{ token = $verificationToken } $csrf $session
Require-Status $verifyAgain 200 'idempotent verify'

$login = Send-Json '/auth/login' @{ email = $email; password = $password } $csrf $session
Require-Status $login 200 'login'
$loginBody = $login.Content | ConvertFrom-Json
if (-not $loginBody.accessToken -or $login.Content -match 'refreshToken') { throw 'Invalid login token contract' }
$refreshCookie = $session.Cookies.GetCookies("$base/auth/refresh") | Where-Object Name -eq 'jalish_refresh' | Select-Object -First 1
if (-not $refreshCookie) { throw 'Refresh cookie was not issued' }
$oldRefresh = $refreshCookie.Value
$me = Invoke-WebRequest -Uri "$base/users/me" -Headers @{ Authorization = "Bearer $($loginBody.accessToken)" } -SkipHttpErrorCheck
Require-Status $me 200 'users/me'
$meBody = $me.Content | ConvertFrom-Json
if ($meBody.email -ne $email) { throw 'users/me returned the wrong owner' }

$refresh = Send-Json '/auth/refresh' @{} $csrf $session
Require-Status $refresh 200 'refresh'
$refreshedBody = $refresh.Content | ConvertFrom-Json
if (-not $refreshedBody.accessToken) { throw 'Refresh did not return an access token' }
$reuse = Invoke-WebRequest -Uri "$base/auth/refresh" -Method Post -Headers @{
    'X-XSRF-TOKEN' = $csrf; Cookie = "XSRF-TOKEN=$csrf; jalish_refresh=$oldRefresh"
} -SkipHttpErrorCheck
Require-Status $reuse 401 'refresh reuse'
$logout = Send-Json '/auth/logout' @{} $csrf $session
Require-Status $logout 204 'logout'
Write-Output 'Auth + Mailpit smoke passed (register, verify, login, me, refresh, reuse, logout).'
