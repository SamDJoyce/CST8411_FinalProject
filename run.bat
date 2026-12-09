@echo off
setlocal

title Library Management System

cd /d "%~dp0"

echo ==========================================
echo       Library Management System
echo ==========================================
echo.
echo Starting application...
echo.

if not exist "pom.xml" (
    echo ERROR: pom.xml was not found.
    echo Place this script in the root project directory.
    goto :error
)

where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven was not found.
    echo Please install Maven and add it to PATH.
    goto :error
)

mvn javafx:run

if errorlevel 1 (
    echo.
    echo The application encountered an error.
    goto :error
)

goto :end

:error
echo.
echo Unable to launch the application.

:end
echo.
pause
endlocal