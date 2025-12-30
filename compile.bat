@echo off
echo ========================================
echo Compilando proyecto (sin Docker)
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
echo.

REM Mostrar versión de Java
echo [INFO] Version de Java:
java -version
echo.

REM Compilar proyecto
echo [INFO] Compilando proyecto...
call mvnw.cmd clean compile -DskipTests

if %errorlevel% equ 0 (
    echo.
    echo [SUCCESS] Compilacion exitosa!
    echo.
    echo Ahora puedes ejecutar:
    echo   .\mvnw.cmd spring-boot:run
    echo.
    echo O usar el script start.bat para iniciar todo
) else (
    echo.
    echo [ERROR] Fallo en la compilacion
)

pause

