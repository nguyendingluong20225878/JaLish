<#
.SYNOPSIS
  Nhập packet N5 Self-introduction vào DB THỬ local để học thử nội bộ (ADR 0008 mục 4).

.DESCRIPTION
  Đọc giá trị trực tiếp từ packet (§1, §3, §4), rồi đi qua CMS thật:
    pair: tạo → gửi duyệt (editor thử) → duyệt + publish (publisher thử)
    unit: tạo → gửi duyệt (editor thử) → duyệt + publish (publisher thử)
  Trước mỗi bước duyệt, script in màn review và hỏi xác nhận. Tài khoản publisher ở đây là
  TÀI KHOẢN THỬ, không phải Publisher thật; kết quả không phải bằng chứng duyệt nội dung.
  Chỉ dùng với stack Compose riêng (project "jalish-trial"), không dùng cho môi trường chung.

.EXAMPLE
  pwsh -File workstreams/011-e3-self-introduction/trial/import-packet-trial.ps1 `
    -EditorEmail trial-editor@example.invalid -PublisherEmail trial-publisher@example.invalid
#>
param(
  [Parameter(Mandatory)] [string] $EditorEmail,
  [Parameter(Mandatory)] [string] $PublisherEmail,
  [string] $BaseUrl = 'http://localhost:5173',
  [string] $Packet = (Join-Path $PSScriptRoot '..\self-introduction-n5-r1-packet.md'),
  # Chỉ đọc packet và in dữ liệu sẽ gửi; không gọi API.
  [switch] $ParseOnly,
  # Tùy chọn: file JSON {editor:{email,password},publisher:{...}} để chạy không hỏi mật khẩu.
  [string] $AccountsFile,
  # Tùy chọn: bỏ qua câu hỏi 'duyet' (chỉ khi người duyệt thử đã đọc màn review theo cách khác).
  [switch] $AssumeReviewed
)
$ErrorActionPreference = 'Stop'
if ($BaseUrl -notmatch '^http://(localhost|127\.0\.0\.1)(:\d+)?$') { throw 'Chỉ chạy với stack local (localhost).' }

# ---------- Đọc packet ----------
$lines = Get-Content -LiteralPath $Packet -Encoding utf8
function Get-Section([string] $number) {
  $start = -1; $end = $lines.Count
  for ($i = 0; $i -lt $lines.Count; $i++) {
    if ($lines[$i].StartsWith("## $number ")) { $start = $i }
    elseif ($start -ge 0 -and $lines[$i].StartsWith('## ')) { $end = $i; break }
  }
  if ($start -lt 0) { throw "Thiếu mục $number trong packet" }
  return $lines[$start..($end - 1)]
}
function Get-Cells([string[]] $section, [string] $key) {
  $rows = @($section | Where-Object { $_.StartsWith("| $key |") })
  if ($rows.Count -ne 1) { throw "Cần đúng một hàng '$key' (thấy $($rows.Count))" }
  $r = $rows[0]
  return $r.Substring(2, $r.Length - 4) -split ' \| '
}
function Get-Row([string[]] $section, [string] $key) { (Get-Cells $section $key)[-1] }
function Get-Code([string] $cell) {
  if ($cell.StartsWith('`')) { return $cell.Substring(1, $cell.IndexOf('`', 1) - 1) }
  return $cell
}
function Get-Quote([string[]] $section, [string] $prefix) {
  $rows = @($section | Where-Object { $_.StartsWith("> $prefix") })
  if ($rows.Count -ne 1) { throw "Cần đúng một trích dẫn bắt đầu '$prefix'" }
  return $rows[0].Substring(2)
}
$learner = Get-Section '1.'; $pairSec = Get-Section '3.'; $prov = Get-Section '4.'

$author = Get-Code (Get-Row $pairSec '`sourceAuthor`')
$titleCells = Get-Cells $prov '`title`'
$attribution = Get-Code $titleCells[4]; $license = Get-Code $titleCells[5]
$rightsBasis = Get-Quote $prov "Content owner $author confirmed"

$pair = [ordered]@{
  englishLemma = Get-Code (Get-Row $pairSec '`englishLemma`')
  japaneseLemma = Get-Code (Get-Row $pairSec '`japaneseLemma`')
  partOfSpeech = Get-Code (Get-Row $pairSec '`partOfSpeech`')
  englishDefinition = Get-Row $pairSec '`englishDefinition`'
  japaneseSenseDefinition = Get-Row $pairSec '`japaneseSenseDefinition`'
  displayEnglish = Get-Row $pairSec '`displayEnglish`'
  displayJapanese = Get-Row $pairSec '`displayJapanese`'
  japaneseReading = Get-Row $pairSec '`japaneseReading`'
  usageNoteEnglish = Get-Row $pairSec '`usageNoteEnglish`'
  contextEnglish = Get-Row $pairSec '`contextEnglish`'
  contextJapanese = Get-Row $pairSec '`contextJapanese`'
  exampleEnglish = Get-Row $pairSec '`exampleEnglish`'
  exampleJapanese = Get-Row $pairSec '`exampleJapanese`'
  sourceKind = Get-Code (Get-Row $pairSec '`sourceKind`')
  sourceUrl = $null
  sourceAuthor = $author
  sourceVersion = Get-Code (Get-Row $pairSec '`sourceVersion`')
  licenseCode = $license
}
$optionText = @(
  (Get-Row $learner 'option thứ tự 0 (A)'),
  (Get-Row $learner 'option thứ tự 1 (B, đúng)'),
  (Get-Row $learner 'option thứ tự 2 (C)'))
$explanation = Get-Quote $learner ('“' + $optionText[1] + '”')
function New-Text([string] $text, [string] $note) {
  [ordered]@{ text = $text; authorName = $author; sourceKind = 'original'; referenceNote = $note
    rightsBasis = $rightsBasis; licenseCode = $license; attribution = $attribution }
}
$optionRows = @($prov | Where-Object { $_.StartsWith('| `option:` ') })
if ($optionRows.Count -ne 3) { throw 'Cần 3 hàng provenance option' }
$options = for ($i = 0; $i -lt 3; $i++) {
  if (-not $optionRows[$i].Contains('`' + $optionText[$i] + '`')) { throw 'Thứ tự option và provenance không khớp' }
  [ordered]@{ content = New-Text $optionText[$i] (($optionRows[$i].Substring(2) -split ' \| ')[2]); correct = ($i -eq 1) }
}

if ($ParseOnly) {
  $preview = [ordered]@{ pair = $pair; options = @($options); explanation = $explanation }
  $preview | ConvertTo-Json -Depth 6
  return
}

# ---------- Gọi API ----------
function Connect-Account([string] $email) {
  $known = if ($AccountsFile) { (Get-Content -LiteralPath $AccountsFile -Raw | ConvertFrom-Json).PSObject.Properties.Value |
    Where-Object email -eq $email | Select-Object -First 1 } else { $null }
  $password = if ($known) { ConvertTo-SecureString $known.password -AsPlainText -Force } else { Read-Host "Mật khẩu của $email" -AsSecureString }
  $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
  $xsrf = Get-Xsrf $session
  $body = @{ email = $email; password = (ConvertFrom-SecureString $password -AsPlainText) } | ConvertTo-Json
  $access = Invoke-RestMethod "$BaseUrl/api/v1/auth/login" -Method Post -WebSession $session `
    -Headers @{ 'X-XSRF-TOKEN' = $xsrf } -ContentType 'application/json; charset=utf-8' `
    -Body ([Text.Encoding]::UTF8.GetBytes($body))
  return @{ Session = $session; Token = $access.accessToken; Email = $email }
}
function Get-Xsrf($session) {
  # The API clears the XSRF cookie on some responses; like the web client, fetch a fresh one before each write.
  $cookie = $session.Cookies.GetCookies($BaseUrl) | Where-Object Name -eq 'XSRF-TOKEN' | Select-Object -First 1
  if (-not $cookie) {
    Invoke-RestMethod "$BaseUrl/api/v1/auth/csrf" -WebSession $session | Out-Null
    $cookie = $session.Cookies.GetCookies($BaseUrl) | Where-Object Name -eq 'XSRF-TOKEN' | Select-Object -First 1
  }
  return $cookie.Value
}
function Invoke-Cms($account, [string] $method, [string] $path, $body = $null) {
  $headers = @{ Authorization = "Bearer $($account.Token)" }
  if ($method -ne 'Get') { $headers['X-XSRF-TOKEN'] = Get-Xsrf $account.Session }
  $request = @{ Uri = "$BaseUrl/api/v1$path"; Method = $method; WebSession = $account.Session; Headers = $headers }
  if ($null -ne $body) {
    $request.ContentType = 'application/json; charset=utf-8'
    $request.Body = [Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 6))
  }
  try { return Invoke-RestMethod @request }
  catch { throw "$method $path thất bại: $($_.ErrorDetails.Message)" }
}
function Confirm-Step([string] $question) {
  if ($AssumeReviewed) { Write-Host "$question -> đã duyệt thử (AssumeReviewed)" -ForegroundColor Yellow; return }
  $answer = Read-Host "$question Gõ 'duyet' để tiếp tục, phím khác để dừng"
  if ($answer -ne 'duyet') { throw 'Dừng theo lựa chọn của người duyệt thử. Revision vẫn ở trạng thái in_review.' }
}

Write-Host "`n== Đăng nhập tài khoản editor thử ==" -ForegroundColor Cyan
$editor = Connect-Account $EditorEmail
Write-Host "`n== Đăng nhập tài khoản publisher thử (KHÔNG phải Publisher thật) ==" -ForegroundColor Cyan
$publisher = Connect-Account $PublisherEmail

Write-Host "`n== Pair: tạo và gửi duyệt ==" -ForegroundColor Cyan
$draft = Invoke-Cms $editor Post '/cms/pairs' $pair
$draft = Invoke-Cms $editor Post "/cms/revisions/$($draft.revisionId)/submit" @{ version = $draft.version }
$review = Invoke-Cms $publisher Get "/cms/revisions/$($draft.revisionId)"
Write-Host "`n--- Màn review pair (đối chiếu packet §3 và checklist §6) ---" -ForegroundColor Yellow
$review | ConvertTo-Json -Depth 6 | Write-Host
Write-Host "Lemma/partOfSpeech/định nghĩa sense JA không hiện ở đây: đối chiếu trong packet §3." -ForegroundColor Yellow
Confirm-Step 'Pair đúng nghĩa, ví dụ, nguồn và quyền?'
$draft = Invoke-Cms $publisher Post "/cms/revisions/$($draft.revisionId)/approve" @{ version = $draft.version; rightsConfirmed = $true }
$draft = Invoke-Cms $publisher Post "/cms/revisions/$($draft.revisionId)/publish" @{ version = $draft.version }
Write-Host "Pair đã publish trong DB thử: $($draft.pairId)" -ForegroundColor Green

Write-Host "`n== Unit: tạo và gửi duyệt ==" -ForegroundColor Cyan
$notes = @{}
foreach ($k in 'title', 'objective', 'prompt', 'explanation') { $notes[$k] = (Get-Cells $prov ('`' + $k + '`'))[2] }
$unit = [ordered]@{
  titleEn = New-Text (Get-Row $learner '`titleEn`') $notes.title
  objectiveEn = New-Text (Get-Row $learner '`objectiveEn`') $notes.objective
  promptEn = New-Text (Get-Row $learner '`promptEn`') $notes.prompt
  explanationEn = New-Text $explanation $notes.explanation
  pairRevisionId = $draft.revisionId
  options = @($options)
}
$rev = Invoke-Cms $editor Post '/cms/units' $unit
$rev = Invoke-Cms $editor Post "/cms/units/revisions/$($rev.unitRevisionId)/submit" @{ version = $rev.version }
$unitReview = Invoke-Cms $publisher Get "/cms/units/revisions/$($rev.unitRevisionId)"
Write-Host "`n--- Màn review unit (đối chiếu packet §1, §4 và checklist §6) ---" -ForegroundColor Yellow
$unitReview | ConvertTo-Json -Depth 6 | Write-Host
Confirm-Step 'Prompt, đúng một đáp án (B), feedback và provenance đều đúng?'
$rev = Invoke-Cms $publisher Post "/cms/units/revisions/$($rev.unitRevisionId)/approve" @{ version = $rev.version; rightsConfirmed = $true }
$rev = Invoke-Cms $publisher Post "/cms/units/revisions/$($rev.unitRevisionId)/publish" @{ version = $rev.version }
Write-Host "`nUnit đã publish trong DB thử. Đăng nhập tài khoản learner thử rồi mở $BaseUrl/learn" -ForegroundColor Green
