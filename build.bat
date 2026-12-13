@echo off
setlocal
cd /d "%~dp0"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
where jar >nul 2>nul
if errorlevel 1 (
    for /d %%J in ("%ProgramFiles%\Java\jdk*") do if exist "%%~fJ\bin\jar.exe" set "PATH=%%~fJ\bin;%PATH%"
)
where javac >nul 2>nul
if errorlevel 1 (
    echo A JDK 8 or newer is required to rebuild. The included app runs with Java 8 or newer using run.bat.
    pause
    exit /b 1
)
if not exist bin mkdir bin
javac -encoding UTF-8 -source 8 -target 8 -d bin src\*.java
if errorlevel 1 exit /b 1
jar cfm GameCollection.jar manifest.mf -C bin .
if errorlevel 1 exit /b 1
echo Build complete. Start run.bat.
