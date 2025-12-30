@echo off
echo Iniciando aplicacion Spring Boot...
cd /d "%~dp0"
call mvnw.cmd spring-boot:run
pause

