@echo off
cls
echo ========================================
echo Inventory Management System
echo Build and Run Script
echo ========================================
echo.

cd /d "d:\Talha\SCD\SCD Project\inventory antigravity"

echo [Step 1/3] Cleaning previous build...
call mvn clean
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Clean failed! Check the error above.
    pause
    exit /b 1
)

echo.
echo [Step 2/3] Building project...
echo This will take 2-3 minutes on first run...
echo.
call mvn install -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Build failed! Check the error above.
    echo.
    echo Common issues:
    echo - No internet connection (Maven needs to download dependencies)
    echo - JAVA_HOME not set
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo BUILD SUCCESSFUL!
echo ========================================
echo.
echo [Step 3/3] Starting application...
echo.

call mvn javafx:run

pause
