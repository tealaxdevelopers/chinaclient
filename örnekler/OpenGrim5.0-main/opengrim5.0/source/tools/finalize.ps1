$ErrorActionPreference = "Stop"
$root = "C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build"
$source = Join-Path $root "source"
$all = Join-Path $source "src\main\java"

Write-Host "Removing generated clean-module artifacts..."
Remove-Item -Recurse -Force (Join-Path $source "build") -ErrorAction SilentlyContinue
Remove-Item -Force (Join-Path $source "sources.txt"), (Join-Path $source "compile-src.log") -ErrorAction SilentlyContinue

Write-Host "Compiling all clean modules..."
$jdk = "C:\Program Files\Java\jdk-22\bin\javac.exe"
$classes = Join-Path $source "build\classes"
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$sources = Get-ChildItem $all -Recurse -File -Filter *.java | ForEach-Object { $_.FullName }
$argfile = Join-Path $source "sources.txt"
$sources | Set-Content $argfile -Encoding ASCII
& $jdk -Xlint:all -d $classes "@$argfile"
if ($LASTEXITCODE -ne 0) { throw "clean module javac failed" }
Write-Host "Clean module compile PASS: $((Get-ChildItem $classes -Recurse -File -Filter *.class | Measure-Object).Count) classes"

Write-Host "Running Gradle build..."
Push-Location $root
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
try {
    .\gradlew.bat build --no-daemon
    if ($LASTEXITCODE -ne 0) { throw "gradle build failed" }
} finally {
    Pop-Location
}

Write-Host "Preparing source-surface archive..."
Remove-Item -Recurse -Force (Join-Path $source "build") -ErrorAction SilentlyContinue
Remove-Item -Force (Join-Path $source "sources.txt"), (Join-Path $source "compile-src.log") -ErrorAction SilentlyContinue
$stageRoot = "C:\Users\dogst\AppData\Local\Temp\opencode\grim_pack"
$stage = Join-Path $stageRoot "grim-client-5.0-clean-buildable"
robocopy $source $stage\source /MIR /NFL /NDL /NJH /NJS /NP | Out-Null
Copy-Item (Join-Path $root "README.md"), (Join-Path $root "FINAL_HANDOFF.md"), (Join-Path $root "PRISM_LAUNCH_TEST.md"), (Join-Path $root "run_prism.ps1") $stage -Force
$out = "C:\Users\dogst\Downloads\grim-client-5.0-clean-buildable-IMPROVED.zip"
if (Test-Path $out) { Remove-Item -Force $out }
tar.exe -a -c -f $out -C $stageRoot "grim-client-5.0-clean-buildable"
if ($LASTEXITCODE -ne 0) { throw "zip creation failed" }
Get-Item $out | Select-Object FullName, Length, LastWriteTime | Format-List
Write-Host "Done."
