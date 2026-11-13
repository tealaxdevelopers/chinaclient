[CmdletBinding()]
param(
    [string]$Instance = "Grim-Recovered-5.0",
    [string]$OfflineName = "Dev",
    [switch]$ShowWindow
)

$ErrorActionPreference = "Stop"

$candidates = @(
    (Join-Path $env:LOCALAPPDATA "Programs\PrismLauncher\prismlauncher.exe"),
    (Join-Path $env:ProgramFiles "PrismLauncher\prismlauncher.exe"),
    (Join-Path ${env:ProgramFiles(x86)} "PrismLauncher\prismlauncher.exe")
)
$prism = $candidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
if (-not $prism) {
    throw "PrismLauncher.exe not found. Install Prism Launcher or pass the path explicitly."
}

$args = @("--launch", $Instance, "--offline", $OfflineName)
if ($ShowWindow) { $args += "--show-window" }

Write-Host "Prism   : $prism"
Write-Host "Instance: $Instance"
Write-Host "Account : offline / $OfflineName"
Write-Host "Command : $prism $($args -join ' ')"

Start-Process -FilePath $prism -ArgumentList $args
Write-Host "Prism launch requested. Watch the instance log at:"
Write-Host "  $env:APPDATA\PrismLauncher\instances\$Instance\minecraft\logs\latest.log"
