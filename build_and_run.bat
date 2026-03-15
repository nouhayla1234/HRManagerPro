@echo off
echo ╔══════════════════════════════════════╗
echo ║     HR Manager Pro — Build & Run     ║
echo ╚══════════════════════════════════════╝

cd /d "%~dp0"
if not exist bin mkdir bin

echo [1/2] Compilation...
javac -encoding UTF-8 -d bin src\*.java
if errorlevel 1 (
    echo ERREUR : Compilation echouee.
    pause & exit /b 1
)

echo [2/2] Lancement...
java -Dfile.encoding=UTF-8 -cp bin Main
pause
