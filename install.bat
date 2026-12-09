@echo off
setlocal

title LMS - Installation

echo ==========================================
echo       Library Management System
echo              Installation
echo ==========================================
echo.

REM Change to the directory containing this script
cd /d "%~dp0"

REM Verify that this is the project directory
if not exist "pom.xml" (
    echo ERROR: pom.xml was not found.
    echo Place this script in the root project directory.
    goto :error
)

REM Verify Java compiler is available
where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java JDK was not found.
    echo Please install JDK 21 and configure JAVA_HOME and PATH.
    goto :error
)

REM Verify Java 21
javac -version 2>&1 | findstr /C:"21" >nul
if errorlevel 1 (
    echo ERROR: Java 21 is required.
    echo Please install and configure JDK 21.
    goto :error
)

REM Verify Maven is available
where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven was not found.
    echo Please install Maven and add it to PATH.
    goto :error
)

REM Verify Password Utility JAR exists
set "UTILITY_JAR=%~dp0dependencies\password-utility-1.0.0.jar"

if not exist "%UTILITY_JAR%" (
    echo ERROR: Password Utility JAR was not found:
    echo %UTILITY_JAR%
    goto :error
)

echo Installing Password Utility dependency...
echo.

mvn org.apache.maven.plugins:maven-install-plugin:3.1.3:install-file "-Dfile=%UTILITY_JAR%" -DgroupId=ca.samjoyce -DartifactId=password-utility -Dversion=1.0.0 -Dpackaging=jar

if errorlevel 1 (
    echo.
    echo ERROR: Password Utility installation failed.
    goto :error
)

echo.
echo Password Utility installed successfully.
echo.

echo Compiling Library Management System...
echo.

mvn clean compile

if errorlevel 1 (
    echo.
    echo ERROR: Project compilation failed.
    goto :error
)

echo.
echo ==========================================
echo Installation completed successfully!
echo You can now run run.bat to launch the LMS.
echo ==========================================
goto :end

:error
echo.
echo Installation could not be completed.

:end
echo.
pause
endlocal