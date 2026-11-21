param(
    [Parameter(Mandatory=$true, Position=0)]
    [ValidateSet("1.21.11", "26.1.2")]
    [string]$Version
)

$ErrorActionPreference = "Stop"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host " Building cnclient for Minecraft $Version" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# 1. Switch workspace files
python tools/multiversion/switch.py $Version
if ($LASTEXITCODE -ne 0) {
    Write-Error "Failed to switch workspace to $Version"
}

# 2. Configure Java environment
$deltaJava = "C:\Users\UZMAN\AppData\Roaming\FreesmLauncher\java\java-runtime-delta"
$epsilonJava = "C:\Users\UZMAN\AppData\Roaming\FreesmLauncher\java\java-runtime-epsilon"

if ($Version -eq "1.21.11") {
    if (Test-Path $deltaJava) {
        $env:JAVA_HOME = $deltaJava
        Write-Host "Using Java 21 for 1.21.11 ($deltaJava)" -ForegroundColor Yellow
    }
} elseif ($Version -eq "26.1.2") {
    if (Test-Path $epsilonJava) {
        $env:JAVA_HOME = $epsilonJava
        Write-Host "Using Java 25 for 26.1.2 ($epsilonJava)" -ForegroundColor Yellow
    }
}

# 3. Build with Gradle
Write-Host "Starting Gradle build..." -ForegroundColor Green
.\gradlew build -x test
if ($LASTEXITCODE -ne 0) {
    Write-Error "Gradle build failed for Minecraft $Version"
}

# 4. Copy to release folder
$releaseDir = Join-Path $PSScriptRoot "release"
if (-not (Test-Path $releaseDir)) {
    New-Item -ItemType Directory -Path $releaseDir | Out-Null
}

if ($Version -eq "1.21.11") {
    $expectedJar = Join-Path $PSScriptRoot "build\libs\cnclient-fabric-2.4.5-1.21.11.jar"
    $targetJar = Join-Path $releaseDir "cnclient-fabric-2.4.5-1.21.11.jar"
} else {
    $expectedJar = Join-Path $PSScriptRoot "build\libs\cnclient-fabric-2.4.5.jar"
    $targetJar = Join-Path $releaseDir "cnclient-fabric-2.4.5.jar"
}

if (Test-Path $expectedJar) {
    Copy-Item -Path $expectedJar -Destination $targetJar -Force
    $sizeMb = [math]::Round(((Get-Item $targetJar).Length / 1MB), 2)
    Write-Host "[✔] Successfully built $Version artifact: $targetJar ($sizeMb MB)" -ForegroundColor Green
} else {
    Write-Error "Expected build artifact was not found: $expectedJar"
}
