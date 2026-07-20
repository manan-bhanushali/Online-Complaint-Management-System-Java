@echo off
REM ====================================================================
REM  Online Complaint Management System - Run Automated Tests (Windows)
REM ====================================================================

echo [INFO] Building test harness...

if not exist bin (
    mkdir bin
)

echo [INFO] Compiling SystemTest suite...
javac -d bin -sourcepath src src\com\enterprise\cms\SystemTest.java

if %errorlevel% neq 0 (
    echo [ERROR] Test suite compilation failed.
    pause
    exit /b 1
)

echo [INFO] Running Automated Integration Tests...
echo ==================================================
java -cp bin com.enterprise.cms.SystemTest
echo ==================================================
echo [INFO] Test process finished.
pause
