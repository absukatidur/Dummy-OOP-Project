@echo off
setlocal enabledelayedexpansion
REM Kompilasi semua file .java ke folder out (aman untuk folder yang mengandung spasi)
if exist out rmdir /s /q out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
  set "p=%%f"
  echo "!p:\=/!">> sources.txt
)
javac -encoding UTF-8 -d out @sources.txt
set ERR=%errorlevel%
del sources.txt
if %ERR% neq 0 (echo Kompilasi GAGAL.) else (echo Kompilasi berhasil.)
pause
