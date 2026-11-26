@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist "out" mkdir out

echo [1/2] Dang bien dich ma nguon Java...
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\*" -d out @sources.txt
if errorlevel 1 (
    echo [LOI] Bien dich that bai!
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo [2/2] Dang khoi chay ClinicWebServer...
java -Dfile.encoding=UTF-8 -cp "out;lib\*" app.ClinicWebServer
pause
