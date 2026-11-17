@echo off
setlocal
cd /d "%~dp0"
call mvn spring-boot:run
