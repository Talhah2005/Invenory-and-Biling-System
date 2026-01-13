@echo off
echo ========================================
echo Inventory Management System - Setup
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven is not installed!
    echo.
    echo Please install Maven to run this project:
    echo 1. Download from: https://maven.apache.org/download.cgi
    echo 2. Extract to C:\Program Files\Apache\maven
    echo 3. Add to PATH: C:\Program Files\Apache\maven\bin
    echo 4. Restart your terminal
    echo.
    echo OR use the quick installer:
    echo   winget install Apache.Maven
    echo.
    pause
    exit /b 1
)

echo [OK] Maven is installed
echo.

REM Check Java version
java -version 2>&1 | findstr /i "version" >nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java is not installed!
    pause
    exit /b 1
)

echo [OK] Java is installed
echo.

REM Check if config file exists
if not exist "src\main\resources\config.properties" (
    echo [ERROR] Configuration file not found!
    pause
    exit /b 1
)

echo [OK] Configuration file found
echo.

REM Check if password is set
findstr /C:"YOUR_PASSWORD_HERE" "src\main\resources\config.properties" >nul
if %ERRORLEVEL% EQU 0 (
    echo [WARNING] MongoDB password not set!
    echo Please edit: src\main\resources\config.properties
    echo Replace YOUR_PASSWORD_HERE with your actual MongoDB Atlas password
    echo.
    set /p CONTINUE="Do you want to continue anyway? (y/n): "
    if /i not "%CONTINUE%"=="y" (
        exit /b 1
    )
)

echo.
echo ========================================
echo Building Project...
echo ========================================
echo.

call mvn clean install -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Build failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build Successful!
echo ========================================
echo.
echo Starting application...
echo.

call mvn javafx:run

pause
