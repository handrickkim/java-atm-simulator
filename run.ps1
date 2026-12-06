param(
    [switch]$SmokeTest
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$srcDir = Join-Path $projectRoot "src"
$outDir = Join-Path $projectRoot "out"
$jdkRoot = Join-Path $projectRoot ".jdk"
$javaHome = Get-ChildItem $jdkRoot -Directory -ErrorAction SilentlyContinue | Select-Object -First 1

if (-not $javaHome) {
    throw "Local JDK not found. Run .\\setup-local-jdk.ps1 first."
}

$javaExe = Join-Path $javaHome.FullName "bin\java.exe"
$javacExe = Join-Path $javaHome.FullName "bin\javac.exe"

New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$sources = Get-ChildItem $srcDir -Filter "*.java" | Select-Object -ExpandProperty FullName
if (-not $sources) {
    throw "No Java source files were found in $srcDir"
}

& $javacExe -encoding UTF-8 -d $outDir $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

if ($SmokeTest) {
    & $javaExe -cp $outDir ShinhanAtmApp --smoke-test
} else {
    & $javaExe -cp $outDir ShinhanAtmApp
}

exit $LASTEXITCODE
