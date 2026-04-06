@echo off
echo Starting Travel App Backend...
echo.

cd /d "%~dp0"

echo Checking if Maven is installed...
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven is not installed or not in PATH!
    echo Please install Maven first.
    pause
    exit /b 1
)

echo.
echo Building and starting the application...
mvn clean spring-boot:run

pause
