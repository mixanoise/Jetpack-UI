param([string]$Destination = (Join-Path $PSScriptRoot 'rendered'))
$ErrorActionPreference='Stop'
$dest=(New-Item -ItemType Directory -Path $Destination -Force).FullName
$fqns = Get-ChildItem -LiteralPath "$PSScriptRoot\app\src\main\java" -Recurse -Filter 'Frames.kt' | ForEach-Object {
    $package = $_.Directory.Name
    Get-Content -LiteralPath $_.FullName | ForEach-Object {
        if ($_ -match '^fun (\w+)\(') { "--fqn=lab.duet.$package.FramesKt.$($Matches[1])" }
    }
}
if ($fqns.Count -ne 40) { throw '40 previews expected' }
Push-Location -LiteralPath "$PSScriptRoot\app"
try {
    android preview render @fqns --component-tree --output="$dest" --format=json
    if ($LASTEXITCODE -ne 0) {throw 'Compose Preview generation failed'}
} finally {Pop-Location}
