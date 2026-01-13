@echo off
echo ========================================
echo Inventory Management System
echo Running with Full Maven Path
echo ========================================
echo.

REM Set the full path to Maven (adjust if your path is different)
set MAVEN_PATH=C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd

REM Check if Maven exists at this path
if not exist "%MAVEN_PATH%" (
    echo [ERROR] Maven not found at: %MAVEN_PATH%
    echo.
    echo Please check if Maven is installed at this location.
    echo If it's in a different location, edit this file and update MAVEN_PATH
    echo.
    echo Your Maven might be at:
    echo   - C:\Users\Muhammad Samee\Downloads\apache-maven-3.9.11\bin\mvn.cmd
    echo   - C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd
    echo.
    pause
    exit /b 1
)

echo [OK] Maven found at: %MAVEN_PATH%
echo.

REM Check if password is set
findstr /C:"YOUR_PASSWORD_HERE" "src\main\resources\config.properties" >nul
if %ERRORLEVEL% EQU 0 (
    echo [WARNING] MongoDB password not set!
    echo Please edit: src\main\resources\config.properties
    echo Replace YOUR_PASSWORD_HERE with your actual MongoDB Atlas password
    echo.
    set /p CONTINUE="Continue anyway? (y/n): "
    if /i not "%CONTINUE%"=="y" exit /b 1
)

echo.
echo ========================================
echo Step 1: Cleaning previous build...
echo ========================================
echo.

"%MAVEN_PATH%" clean
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Clean failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Step 2: Building project...
echo ========================================
echo This may take 2-3 minutes on first run...
echo.

"%MAVEN_PATH%" install -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Build failed!
    echo.
    echo Common issues:
    echo 1. Internet connection required for downloading dependencies
    echo 2. JAVA_HOME might not be set correctly
    echo 3. Check if JDK 17+ is installed
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Step 3: Running application...
echo ========================================
echo.

"%MAVEN_PATH%" javafx:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application failed to start!
    echo Check the error messages above.
    pause
    exit /b 1
)

pause
