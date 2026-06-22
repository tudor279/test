@echo off
cd /d "%~dp0"
call stop-server.bat >nul 2>&1
call gradlew.bat :Server:run
pause
