@echo off
setlocal
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
  echo Java 8 ou plus est requis. Installez un JRE compatible puis relancez l'application.
  pause
  exit /b 1
)
start "MultiService" javaw -jar "%~dp0MultiService.jar"
