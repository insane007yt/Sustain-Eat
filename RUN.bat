@echo off
setlocal
cd /d "%~dp0"

where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven is required. Install Maven 3.8 or later and try again.
    exit /b 1
)

call mvn compile exec:exec
exit /b %errorlevel%
