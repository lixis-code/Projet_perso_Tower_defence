@echo off
rem Lance le jeu d'un double-clic.
rem Recompile d'abord le jeu (quelques secondes si rien n'a change),
rem puis l'ouvre dans sa propre fenetre et ferme cette console.

cd /d "%~dp0"
title Tower Defence
echo Preparation du jeu...

call "%~dp0gradlew.bat" lwjgl3:jar
if errorlevel 1 (
    echo.
    echo La compilation a echoue : voir les messages ci-dessus.
    pause
    exit /b 1
)

rem Prend le jar le plus recent, quel que soit le numero de version.
set "JAR="
for /f "delims=" %%f in ('dir /b /o:d "lwjgl3\build\libs\tower-defense-*.jar" 2^>nul') do set "JAR=lwjgl3\build\libs\%%f"
if not defined JAR (
    echo Jar introuvable dans lwjgl3\build\libs.
    pause
    exit /b 1
)

rem javaw ouvre le jeu sans console ; JAVA_HOME en priorite s'il est defini.
set "JAVAW=javaw"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" set "JAVAW=%JAVA_HOME%\bin\javaw.exe"

start "" "%JAVAW%" -jar "%JAR%"
