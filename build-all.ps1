param(
    [switch]$KeepVersion
)

$ErrorActionPreference = "Stop"

Write-Host "==========================================" -ForegroundColor Magenta
Write-Host "  CNClient Multi-Version Build Pipeline   " -ForegroundColor Magenta
Write-Host "==========================================" -ForegroundColor Magenta

# 1. Build 26.1.2
& "$PSScriptRoot\build-version.ps1" "26.1.2"
if ($LASTEXITCODE -ne 0) {
    Write-Error "Build failed during 26.1.2 stage."
}

# 2. Build 1.21.11
& "$PSScriptRoot\build-version.ps1" "1.21.11"
if ($LASTEXITCODE -ne 0) {
    Write-Error "Build failed during 1.21.11 stage."
}

# 3. Reset workspace back to 26.1.2 default
if (-not $KeepVersion) {
    Write-Host "`nRestoring workspace to 26.1.2 (default)..." -ForegroundColor Cyan
    python tools/multiversion/switch.py "26.1.2"
}

Write-Host "`n==========================================" -ForegroundColor Green
Write-Host "  ALL BUILDS COMPLETED SUCCESSFULLY!      " -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green
Get-ChildItem -Path (Join-Path $PSScriptRoot "release\*.jar") | ForEach-Object {
    $sizeMb = [math]::Round(($_.Length / 1MB), 2)
    Write-Host " [✔] $($_.Name) ($sizeMb MB)" -ForegroundColor White
}
