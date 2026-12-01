$ErrorActionPreference = 'Stop'
$dockerCommand = (Get-Command docker.exe -ErrorAction SilentlyContinue | Select-Object -First 1).Source
if (-not $dockerCommand) {
    $localDocker = Join-Path $env:LOCALAPPDATA 'Programs\DockerDesktop\resources\bin\docker.exe'
    if (Test-Path -LiteralPath $localDocker) { $dockerCommand = $localDocker }
}
if (-not $dockerCommand) { throw 'Docker Desktop CLI was not found. Start Docker Desktop or add docker.exe to PATH.' }

$composeFile = Join-Path $PSScriptRoot 'compose.yaml'
& $dockerCommand compose -f $composeFile up --build -d
exit $LASTEXITCODE
