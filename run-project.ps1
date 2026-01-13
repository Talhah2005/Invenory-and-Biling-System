# Inventory Management System - PowerShell Runner
# This script runs the project using the full Maven path

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Inventory Management System" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set Maven path - adjust if needed
$mavenPath = "C:\Program Files\Apache\apache-maven-3.9.11\bin\mvn.cmd"

# Alternative paths to check
$alternatePaths = @(
    "C:\Users\Muhammad Samee\Downloads\apache-maven-3.9.11\bin\mvn.cmd",
    "C:\Program Files\Apache\maven\bin\mvn.cmd",
    "C:\apache-maven-3.9.11\bin\mvn.cmd"
)

# Check if Maven exists
if (-not (Test-Path $mavenPath)) {
    Write-Host "[ERROR] Maven not found at: $mavenPath" -ForegroundColor Red
    Write-Host ""
    Write-Host "Checking alternative locations..." -ForegroundColor Yellow
    
    $found = $false
    foreach ($path in $alternatePaths) {
        if (Test-Path $path) {
            $mavenPath = $path
            $found = $true
            Write-Host "[OK] Found Maven at: $mavenPath" -ForegroundColor Green
            break
        }
    }
    
    if (-not $found) {
        Write-Host ""
        Write-Host "Maven not found in any common location!" -ForegroundColor Red
        Write-Host "Please install Maven or update the path in this script." -ForegroundColor Yellow
        Write-Host ""
        Read-Host "Press Enter to exit"
        exit 1
    }
} else {
    Write-Host "[OK] Maven found at: $mavenPath" -ForegroundColor Green
}

Write-Host ""

# Check if password is set
$configFile = "src\main\resources\config.properties"
if (Test-Path $configFile) {
    $content = Get-Content $configFile -Raw
    if ($content -match "YOUR_PASSWORD_HERE") {
        Write-Host "[WARNING] MongoDB password not set!" -ForegroundColor Yellow
        Write-Host "Please edit: $configFile" -ForegroundColor Yellow
        Write-Host "Replace YOUR_PASSWORD_HERE with your actual password" -ForegroundColor Yellow
        Write-Host ""
        $continue = Read-Host "Continue anyway? (y/n)"
        if ($continue -ne "y") {
            exit 1
        }
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Step 1: Cleaning previous build..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

& $mavenPath clean

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Clean failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Step 2: Building project..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "This may take 2-3 minutes on first run..." -ForegroundColor Yellow
Write-Host ""

& $mavenPath install -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Build failed!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Common issues:" -ForegroundColor Yellow
    Write-Host "1. Internet connection required for downloading dependencies" -ForegroundColor Yellow
    Write-Host "2. JAVA_HOME might not be set correctly" -ForegroundColor Yellow
    Write-Host "3. Check if JDK 17+ is installed" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Step 3: Running application..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

& $mavenPath javafx:run

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Application failed to start!" -ForegroundColor Red
    Write-Host "Check the error messages above." -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

Read-Host "Press Enter to exit"
