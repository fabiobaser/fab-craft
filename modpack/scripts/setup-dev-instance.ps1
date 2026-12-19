# Creates the Prism Launcher instance for developing the pack.
# - Before each start, packwiz-installer brings the instance to the state of this pack (prelaunch.ps1).
# - config, defaultconfigs and kubejs of the instance are junctions to this folder, so changes made in the game
#   (FTB Quests editor, KubeJS scripts, configs) land directly in the repository.
# - Our own mods are not in the pack: "gradlew :<mod>:deploy" copies them into the mods folder of the instance.
#
# Usage: .\setup-dev-instance.ps1 [-CopyFrom <game folder of an old instance>]
#   -CopyFrom copies saves, ldlib2, schematics, recipe-dumps, options.txt and all mod jars from there once.
param(
    [string]$CopyFrom,
    [string]$Name = 'Fab Modpack Dev',
    [string]$Folder = 'fab-modpack-dev',
    [int]$MaxMemory = 8192
)
$ErrorActionPreference = 'Stop'

$packDir = Split-Path $PSScriptRoot -Parent
$pack = Get-Content (Join-Path $packDir 'pack.toml') -Raw
$mcVersion = [regex]::Match($pack, 'minecraft = "([^"]+)"').Groups[1].Value
$neoforgeVersion = [regex]::Match($pack, 'neoforge = "([^"]+)"').Groups[1].Value

$instance = Join-Path $env:APPDATA "PrismLauncher\instances\$Folder"
if (Test-Path $instance) { throw "$instance already exists" }
$gameDir = Join-Path $instance 'minecraft'
New-Item -ItemType Directory -Force $gameDir | Out-Null

$java = (Get-Command java -ErrorAction SilentlyContinue).Source
$prelaunch = "powershell -NoProfile -ExecutionPolicy Bypass -File `"$(Join-Path $PSScriptRoot 'prelaunch.ps1')`""

$cfg = @"
[General]
ConfigVersion=1.2
InstanceType=OneSix
name=$Name
iconKey=default
OverrideCommands=true
PreLaunchCommand=$($prelaunch -replace '\\', '/')
OverrideMemory=true
MinMemAlloc=1024
MaxMemAlloc=$MaxMemory
"@
if ($java) {
    $cfg += "`nOverrideJavaLocation=true`nJavaPath=$(($java -replace 'java\.exe$', 'javaw.exe') -replace '\\', '/')`n"
}
Set-Content (Join-Path $instance 'instance.cfg') $cfg -Encoding ASCII

@"
{
    "components": [
        { "uid": "net.minecraft", "version": "$mcVersion", "important": true },
        { "uid": "net.neoforged", "version": "$neoforgeVersion" }
    ],
    "formatVersion": 1
}
"@ | Set-Content (Join-Path $instance 'mmc-pack.json') -Encoding ASCII

foreach ($dir in 'config', 'defaultconfigs', 'kubejs') {
    New-Item -ItemType Junction -Path (Join-Path $gameDir $dir) -Target (Join-Path $packDir $dir) | Out-Null
}

Invoke-WebRequest 'https://github.com/packwiz/packwiz-installer-bootstrap/releases/latest/download/packwiz-installer-bootstrap.jar' `
    -OutFile (Join-Path $gameDir 'packwiz-installer-bootstrap.jar') -UseBasicParsing

if ($CopyFrom) {
    foreach ($item in 'saves', 'ldlib2', 'schematics', 'recipe-dumps', 'options.txt') {
        $src = Join-Path $CopyFrom $item
        if (Test-Path $src) { Copy-Item $src -Destination $gameDir -Recurse }
    }
    $mods = New-Item -ItemType Directory -Force (Join-Path $gameDir 'mods')
    # All jars: our own mods, and the mods that the CurseForge API does not hand out (packwiz-installer accepts
    # an existing file if its hash matches the pack, so it does not need to download it).
    Get-ChildItem (Join-Path $CopyFrom 'mods') -Filter '*.jar' | Copy-Item -Destination $mods
}

Write-Host "Created $instance"
Write-Host "Set playground_mods_dir=$((Join-Path $gameDir 'mods') -replace '\\', '/') in local.properties for gradlew deploy."
