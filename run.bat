@echo off
setlocal
cd /d "%~dp0"

if not exist build mkdir build

javac -encoding UTF-8 -d build src\main\java\fuelwise\*.java
if errorlevel 1 (
    echo.
    echo Build failed. Check the compiler messages above.
    pause
    exit /b 1
)

java -cp build fuelwise.Main
