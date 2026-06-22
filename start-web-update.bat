@echo off
cd /d "%~dp0WebClientUpdate"
if not exist node_modules (
  echo Instalare dependente npm...
  call npm install
)
call npm run dev
