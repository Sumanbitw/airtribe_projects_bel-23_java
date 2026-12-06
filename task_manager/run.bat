@echo off
rem Usage: run.bat          -> compile and run Main
rem        run.bat test     -> compile and run TestRunner
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b *.java > out\sources.txt
javac --release 17 -d out @out\sources.txt
if errorlevel 1 exit /b 1
if "%1"=="test" (
    java -cp out airtribe.projects.task_manager.app.TestRunner
) else (
    java -cp out airtribe.projects.task_manager.app.Main
)
