@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out Group10Scheduler.java Scheduling.java FCFSDiskScheduler.java FCFSDiskScheduleResult.java
if errorlevel 1 (echo Build failed.& pause & exit /b 1)
jar cfe Group10Scheduler.jar Group10Scheduler -C out .
if errorlevel 1 (echo JAR build failed.& pause & exit /b 1)
echo Build successful. Run Run.bat to open the GUI.
pause
