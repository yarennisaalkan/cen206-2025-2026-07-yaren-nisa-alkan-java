@echo off
@setlocal enableextensions
@cd /d "%~dp0"

echo Running Application
java -jar ctracker-app/target/ctracker-app-1.0.0-jar-with-dependencies.jar

echo Operation Completed!
pause
