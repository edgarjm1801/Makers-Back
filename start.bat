@echo off
echo ========================================
echo Sistema de Gestion de Prestamos Bancarios
echo ========================================
echo.

REM Buscar Java automáticamente
echo [INFO] Buscando instalacion de Java...
for /f "tokens=*" %%i in ('where java 2^>nul') do set JAVA_EXE=%%i

if not defined JAVA_EXE (
    echo [ERROR] Java no encontrado en PATH.
    echo Por favor instale Java 21 o superior.
    echo Descargue desde: https://adoptium.net/
    pause
    exit /b 1
)

echo [OK] Java encontrado: %JAVA_EXE%

REM Obtener JAVA_HOME desde la ubicación de java.exe
for %%i in ("%JAVA_EXE%") do set JAVA_BIN_DIR=%%~dpi
for %%i in ("%JAVA_BIN_DIR:~0,-1%") do set JAVA_HOME=%%~dpi
set JAVA_HOME=%JAVA_HOME:~0,-1%

echo [OK] JAVA_HOME configurado: %JAVA_HOME%

REM Verificar versión de Java
java -version 2>&1 | findstr /i "version" >nul
if %errorlevel% neq 0 (
    echo [ERROR] No se pudo verificar la version de Java
    pause
    exit /b 1
)
echo.

REM Verificar si Docker está corriendo
echo [INFO] Verificando Docker...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker no esta en ejecucion. Por favor inicie Docker Desktop.
    pause
    exit /b 1
)

echo [OK] Docker esta en ejecucion
echo.

REM Levantar PostgreSQL
echo [PASO 1] Levantando PostgreSQL en Docker...
docker-compose up -d
if %errorlevel% neq 0 (
    echo [ERROR] Fallo al levantar PostgreSQL
    pause
    exit /b 1
)
echo [OK] PostgreSQL iniciado correctamente
echo.

REM Esperar a que PostgreSQL esté listo
echo [PASO 2] Esperando a que PostgreSQL este listo...
timeout /t 5 /nobreak >nul
echo [OK] PostgreSQL listo
echo.

REM Compilar y ejecutar la aplicación
echo [PASO 3] Compilando y ejecutando la aplicacion...
echo.
call mvnw.cmd spring-boot:run

pause

