@echo off
cd /d "%~dp0"
call gradlew.bat :Client:run
pause
