@echo off
REM ====================================================================
REM  Online Complaint Management System - Build & Run Script (Windows)
REM ====================================================================

echo [INFO] Starting build process...

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java Development Kit (JDK) is not installed or not in PATH.
    echo Please install JDK 8 or higher to run this application.
    pause
    exit /b 1
)

REM Create bin directory if it doesn't exist
if not exist bin (
    mkdir bin
) else (
    echo [INFO] Cleaning previous compilation...
    del /s /q bin\* >nul 2>&1
)

REM Create data directory if it doesn't exist (for CSV files)
if not exist data (
    mkdir data
)

echo [INFO] Compiling source code...
javac -d bin -sourcepath src src\com\enterprise\cms\Main.java

if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo [INFO] Compilation successful!
echo [INFO] Launching Online Complaint Management System...
echo --------------------------------------------------
java -cp bin com.enterprise.cms.Main
echo --------------------------------------------------
echo [INFO] Application exited.
pause
