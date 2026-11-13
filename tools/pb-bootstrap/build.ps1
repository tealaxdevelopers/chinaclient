$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$out = Join-Path $root "out"
$jar = Join-Path $root "server.jar"
$javaHome = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "F:\ENVER\Java\25" }
$javac = Join-Path $javaHome "bin\javac.exe"
$jarTool = Join-Path $javaHome "bin\jar.exe"

if (!(Test-Path $javac)) {
   throw "javac bulunamadi: $javac (JAVA_HOME ayarla)"
}

if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force -Path $out | Out-Null

$sources = Get-ChildItem -Recurse -File (Join-Path $root "src") -Filter "*.java" | ForEach-Object { $_.FullName }
& $javac --release 17 -encoding UTF-8 -d $out $sources
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

& $jarTool --create --file $jar --main-class dev.tealaxdev.pb.bootstrap.Bootstrap -C $out .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

Write-Output "Built: $jar"
