@echo off
setlocal
cd /d "%~dp0"
java -jar target\alumni-platform-backend-1.0.0.jar %*
