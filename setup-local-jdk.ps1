$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$cacheDir = Join-Path $projectRoot ".cache"
$jdkRoot = Join-Path $projectRoot ".jdk"
$zipPath = Join-Path $cacheDir "microsoft-jdk-21-windows-x64.zip"
$downloadUrl = "https://aka.ms/download-jdk/microsoft-jdk-21-windows-x64.zip"

New-Item -ItemType Directory -Force -Path $cacheDir | Out-Null
New-Item -ItemType Directory -Force -Path $jdkRoot | Out-Null

$existingJdk = Get-ChildItem $jdkRoot -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $existingJdk) {
    Write-Host "Downloading local JDK into project folder..."
    Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath

    Write-Host "Extracting local JDK..."
    Expand-Archive -Path $zipPath -DestinationPath $jdkRoot -Force
    $existingJdk = Get-ChildItem $jdkRoot -Directory | Select-Object -First 1
}

if (-not $existingJdk) {
    throw "Local JDK setup failed. No extracted JDK folder was found."
}

$javaHome = $existingJdk.FullName
$javaExe = Join-Path $javaHome "bin\java.exe"

Write-Host "JAVA_HOME = $javaHome"
& $javaExe -version
