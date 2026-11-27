@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out -cp "lib\*" @sources.txt && echo Build successful.
del sources.txt
