@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
echo Compilation en cours...
javac -encoding UTF-8 -d bin src\Models.java src\Theme.java src\Components.java src\LoginFrame.java src\MainFrame.java src\Pages.java src\Main.java
if errorlevel 1 (
    echo ERREUR de compilation. Copiez le message ci-dessus.
    pause
    exit /b 1
)
echo Compilation OK. Lancement de l application...
java -Dfile.encoding=UTF-8 -cp bin Main
pause
