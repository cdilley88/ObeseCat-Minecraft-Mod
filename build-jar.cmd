@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-jar.ps1" %*
exit /b %ERRORLEVEL%
