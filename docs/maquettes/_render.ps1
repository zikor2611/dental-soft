# Rendu PNG d'une maquette via Chrome headless.
#   Usage : powershell -File _render.ps1 <page.html> <sortie.png> <largeur> <hauteur>
param(
  [Parameter(Mandatory=$true)][string]$Page,
  [Parameter(Mandatory=$true)][string]$Out,
  [int]$Width  = 1440,
  [int]$Height = 1100
)

$chrome = "C:\Program Files\Google\Chrome\Application\chrome.exe"
$root   = Split-Path -Parent $MyInvocation.MyCommand.Path
$prof   = Join-Path $env:TEMP "opencode\chr-maq"

$outFull = if ([System.IO.Path]::IsPathRooted($Out)) { $Out } else { Join-Path $root $Out }
$dir = Split-Path -Parent $outFull
if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }

$url = "http://localhost:8899/$Page"

& $chrome --headless=new --disable-gpu --hide-scrollbars --no-first-run `
  --user-data-dir="$prof" --force-device-scale-factor=2 `
  --virtual-time-budget=4000 --window-size=$Width,$Height `
  --screenshot="$outFull" "$url" 2>&1 | Out-Null

if (Test-Path $outFull) {
  $f = Get-Item $outFull
  $bytes = [System.Drawing.Image]::FromFile($outFull)
  Write-Output "OK  $Page -> $($f.Name)  $($bytes.Width)x$($bytes.Height)  $($f.Length) bytes"
  $bytes.Dispose()
} else {
  Write-Output "ECHEC $Page"
  exit 1
}
