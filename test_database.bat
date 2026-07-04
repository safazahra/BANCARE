@echo off
REM BANCARE Database Connection Test Script
REM This script tests if MySQL connection is working

echo ========================================
echo BANCARE - Database Connection Test
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install JDK 8 or higher
    pause
    exit /b 1
)

echo [OK] Java is installed
echo.

REM Check if MySQL is running (simple port check)
netstat -an | find ":3306" >nul
if errorlevel 1 (
    echo WARNING: MySQL may not be running on port 3306
    echo Please start MySQL Server
    echo.
)

REM Compile and run database test
echo Compiling DatabaseTest...
cd src
javac -cp .;../dist/lib/* bancare/util/DatabaseTest.java
if errorlevel 1 (
    echo ERROR: Compilation failed
    echo Make sure MySQL JDBC Driver is in lib folder
    pause
    exit /b 1
)

echo.
echo Running Database Connection Test...
echo.
java -cp .;../dist/lib/* bancare.util.DatabaseTest

echo.
echo ========================================
echo Test completed
echo ========================================
pause
