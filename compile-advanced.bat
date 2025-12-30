@echo off
setlocal enabledelayedexpansion

echo ========================================
echo Compilando proyecto (Busqueda avanzada de Java)
echo ========================================
echo.

REM Buscar Java en PATH primero
echo [INFO] Buscando Java en PATH...
where java >nul 2>&1
if %errorlevel% equ 0 (
    for /f "tokens=*" %%i in ('where java') do set JAVA_EXE=%%i
    goto :found_java
)

REM Buscar en ubicaciones comunes
echo [INFO] Buscando Java en ubicaciones comunes...

REM Buscar en Program Files
for /d %%d in ("C:\Program Files\Java\*") do (
    if exist "%%d\bin\java.exe" (
        set "JAVA_EXE=%%d\bin\java.exe"
        set "JAVA_HOME=%%d"
        goto :found_java
    )
)

REM Buscar en Program Files (x86)
for /d %%d in ("C:\Program Files (x86)\Java\*") do (
    if exist "%%d\bin\java.exe" (
        set "JAVA_EXE=%%d\bin\java.exe"
        set "JAVA_HOME=%%d"
        goto :found_java
    )
)

REM Buscar en Eclipse Temurin (AdoptOpenJDK)
for /d %%d in ("C:\Program Files\Eclipse Adoptium\*") do (
    if exist "%%d\bin\java.exe" (
        set "JAVA_EXE=%%d\bin\java.exe"
        set "JAVA_HOME=%%d"
        goto :found_java
    )
)

REM Buscar en OpenJDK
for /d %%d in ("C:\Program Files\OpenJDK\*") do (
    if exist "%%d\bin\java.exe" (
        set "JAVA_EXE=%%d\bin\java.exe"
        set "JAVA_HOME=%%d"
        goto :found_java
    )
)

REM Buscar en Microsoft Build of OpenJDK
for /d %%d in ("C:\Program Files\Microsoft\*jdk*") do (
    if exist "%%d\bin\java.exe" (
        set "JAVA_EXE=%%d\bin\java.exe"
        set "JAVA_HOME=%%d"
        goto :found_java
    )
)

:java_not_found
echo [ERROR] Java no encontrado.
echo.
echo Por favor instale Java 21 o superior:
echo   - Eclipse Temurin (recomendado): https://adoptium.net/
echo   - Oracle JDK: https://www.oracle.com/java/technologies/downloads/
echo   - Microsoft OpenJDK: https://learn.microsoft.com/en-us/java/openjdk/download
echo.
echo Despues de instalarlo, asegurese de agregarlo al PATH del sistema
echo o ejecute este script nuevamente.
pause
exit /b 1

:found_java
echo [OK] Java encontrado: !JAVA_EXE!
if defined JAVA_HOME (
    echo [OK] JAVA_HOME: !JAVA_HOME!
) else (
    REM Derivar JAVA_HOME de JAVA_EXE
    for %%i in ("!JAVA_EXE!") do set JAVA_BIN_DIR=%%~dpi
    for %%i in ("!JAVA_BIN_DIR:~0,-1!") do set JAVA_HOME=%%~dpi
    set JAVA_HOME=!JAVA_HOME:~0,-1!
    echo [OK] JAVA_HOME derivado: !JAVA_HOME!
)
echo.

REM Agregar Java al PATH para esta sesión
set "PATH=!JAVA_HOME!\bin;%PATH%"

REM Mostrar versión de Java
echo [INFO] Version de Java:
"!JAVA_EXE!" -version 2>&1
echo.

REM Compilar proyecto
echo [INFO] Compilando proyecto con Maven Wrapper...
echo.

REM Configurar JAVA_HOME para Maven
set "JAVA_HOME=!JAVA_HOME!"

call mvnw.cmd clean compile -DskipTests

if %errorlevel% equ 0 (
    echo.
    echo ============================================
    echo [SUCCESS] Compilacion exitosa!
    echo ============================================
    echo.
    echo El proyecto se compilo correctamente.
    echo.
    echo Proximos pasos:
    echo   1. Levantar PostgreSQL: docker-compose up -d
    echo   2. Ejecutar la app: .\mvnw.cmd spring-boot:run
    echo   3. O usar: .\start.bat (hace todo automaticamente)
    echo.
) else (
    echo.
    echo [ERROR] Fallo en la compilacion
    echo Revise los errores anteriores.
)

pause

