@echo off
cls
echo ========================================
echo Inventory Management System - LAUNCHER
echo ========================================
echo.
echo This will:
echo 1. Build your project (2-3 minutes first time)
echo 2. Launch the application
echo.
echo Please wait...
echo.

cd /d "d:\Talha\SCD\SCD Project\inventory antigravity"

"C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd" clean install -DskipTests javafx:run

echo.
echo.
if %ERRORLEVEL% EQU 0 (
    echo Application closed.
) else (
    echo.
    echo ========================================
    echo ERROR OCCURRED!
    echo ========================================
    echo.
    echo Please check the error messages above.
    echo.
)

pause
