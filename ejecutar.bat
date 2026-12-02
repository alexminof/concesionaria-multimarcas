@echo off
REM Arranca la aplicacion en Windows con la consola en UTF-8.
chcp 65001 >nul
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0ejecutar.ps1" %*
