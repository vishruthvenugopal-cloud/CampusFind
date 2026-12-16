@echo off
setlocal
cd /d "%~dp0"

if not exist "target\classes" mkdir "target\classes"

echo Compiling CampusFind with JDK 17...
dir /s /b src\main\java\*.java > sources.txt
javac --release 17 -d target\classes @sources.txt
set ERR=%ERRORLEVEL%
del sources.txt

if %ERR% neq 0 (
    echo Compilation failed!
    pause
    exit /b %ERR%
)

echo Starting CampusFind Website at http://localhost:8080 ...
start "" http://localhost:8080
java -cp target\classes com.lostfound.web.WebServer
