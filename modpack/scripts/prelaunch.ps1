# Pre-launch command of the Prism development instance (see setup-dev-instance.ps1).
# Serves this pack with "packwiz serve" and lets packwiz-installer bring the instance to the state of the repo.
# Prism sets INST_MC_DIR (game folder) and INST_JAVA (Java of the instance).
# -NoGui runs packwiz-installer without its window and prints everything to the console.
param([switch]$NoGui)
$ErrorActionPreference = 'Stop'

$packDir = Split-Path $PSScriptRoot -Parent
$packwiz = (Get-Command packwiz -ErrorAction SilentlyContinue).Source
if (-not $packwiz) { $packwiz = Join-Path $env:USERPROFILE 'go\bin\packwiz.exe' }
$port = 8099
$java = $env:INST_JAVA -replace 'javaw\.exe$', 'java.exe'

$server = Start-Process $packwiz -ArgumentList 'serve', '--port', $port -WorkingDirectory $packDir -WindowStyle Hidden -PassThru
try {
    # Wait until the server answers.
    $deadline = (Get-Date).AddSeconds(30)
    while ($true) {
        try { Invoke-WebRequest "http://localhost:$port/pack.toml" -UseBasicParsing -TimeoutSec 2 | Out-Null; break }
        catch { if ((Get-Date) -gt $deadline) { throw "packwiz serve did not start on port $port" }; Start-Sleep -Milliseconds 300 }
    }
    # packwiz-installer installs into the current folder.
    Set-Location $env:INST_MC_DIR
    $installerArgs = @('-jar', (Join-Path $env:INST_MC_DIR 'packwiz-installer-bootstrap.jar'))
    if ($NoGui) { $installerArgs += '-g' }
    & $java @installerArgs "http://localhost:$port/pack.toml"
    exit $LASTEXITCODE
}
finally {
    Stop-Process -Id $server.Id -ErrorAction SilentlyContinue
}
