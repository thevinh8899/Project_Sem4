@echo off
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
    echo Java not found. Install JDK 11 or later and set PATH.
    pause
    exit /b 1
)
echo Open http://127.0.0.1:8088/ in your browser.
java tools/PreviewServer.java TechZone-user-war/web
pause
