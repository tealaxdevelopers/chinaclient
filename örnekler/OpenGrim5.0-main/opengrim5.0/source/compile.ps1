$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$jdkCandidates = @(
    "C:\Program Files\Java\jdk-22\bin\javac.exe",
    "C:\Program Files\Java\jdk-21.0.11.10-hotspot\bin\javac.exe",
    "C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot\bin\javac.exe"
)
$javac = $jdkCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
if (-not $javac) {
    $cmd = Get-Command javac -ErrorAction SilentlyContinue
    if ($cmd) { $javac = $cmd.Source }
}
if (-not $javac) { throw "javac not found; install JDK 21+ or put javac on PATH." }

$sourceRoot = Join-Path $root "src\main\java"
$classes = Join-Path $root "build\classes"
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$argfile = Join-Path $root "sources.txt"
Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter *.java |
    ForEach-Object { $_.FullName } |
    Set-Content -LiteralPath $argfile -Encoding ASCII

& $javac -Xlint:all -d $classes "@$argfile"
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }
$count = (Get-ChildItem -LiteralPath $classes -Recurse -File -Filter *.class | Measure-Object).Count
Write-Host "Compiled $count class files into $classes"
