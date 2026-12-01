@echo off
setlocal
cd /d "%~dp0"
set "JAR=%~dp0target\DentalSoft-Desktop-1.0-SNAPSHOT.jar"
if not exist "%JAR%" set "JAR=%~dp0DentalSoft-Desktop-1.0-SNAPSHOT.jar"
if not exist "%JAR%" goto missing
set "JAVAW=javaw.exe"
if defined JAVA_HOME set "JAVAW=%JAVA_HOME%\bin\javaw.exe"
if exist "%LOCALAPPDATA%\DentalPro\runtime\jdk-27.0.1.1\bin\javaw.exe" set "JAVAW=%LOCALAPPDATA%\DentalPro\runtime\jdk-27.0.1.1\bin\javaw.exe"
if exist "%~dp0application.properties" (
 start "" "%JAVAW%" "-Ddentalpro.config=%~dp0application.properties" -jar "%JAR%"
 exit /b
)
if exist "%LOCALAPPDATA%\DentalPro\classroom.properties" (
 powershell -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0Demarrer-BaseLocale.ps1"
 if errorlevel 1 goto missing
 start "" "%JAVAW%" "-Ddentalpro.config=%LOCALAPPDATA%\DentalPro\classroom.properties" -jar "%JAR%"
 exit /b
)
:missing
echo Verifiez le JAR et la configuration MySQL decrits dans README.md.
pause
exit /b 1
