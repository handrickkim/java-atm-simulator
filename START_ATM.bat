@echo off
setlocal

cd /d "%~dp0"
title Shinhan ATM Launcher

echo ==========================================
echo   Shinhan ATM Simulator Launcher
echo ==========================================
echo.

if not exist ".jdk" (
    echo Local JDK was not found.
    echo Setting up project-local Java first...
    PowerShell -ExecutionPolicy Bypass -File ".\setup-local-jdk.ps1"
    if errorlevel 1 (
        echo.
        echo Failed to set up the local JDK.
        pause
        exit /b 1
    )
)

echo Launching ATM program...
PowerShell -ExecutionPolicy Bypass -File ".\run.ps1"

if errorlevel 1 (
    echo.
    echo The ATM program ended with an error.
    pause
    exit /b 1
)

echo.
echo The ATM program has been closed.
pause
