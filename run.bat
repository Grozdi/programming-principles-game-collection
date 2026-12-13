@echo off
setlocal
cd /d "%~dp0"
java -Djava.library.path=lib -jar GameCollection.jar
if errorlevel 1 pause
