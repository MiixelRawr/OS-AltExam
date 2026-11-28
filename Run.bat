@echo off
cd /d "%~dp0"
if not exist Group10Scheduler.jar call Build.bat
java -jar Group10Scheduler.jar
if errorlevel 1 pause
