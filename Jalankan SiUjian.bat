@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib\mysql-connector-j-26.10.0.jar" -d bin src\Main.java src\config\*.java src\model\*.java src\dao\*.java src\service\*.java src\view\*.java
if errorlevel 1 (
    echo.
    echo Gagal compile. Periksa pesan error di atas.
    pause
    exit /b 1
)
java -cp "bin;lib\mysql-connector-j-26.10.0.jar" Main
pause
