@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out Group10Scheduler.java Scheduling.java FCFSDiskScheduler.java FCFSDiskScheduleResult.java tests\FCFSTest.java tests\FCFSIntegrationTest.java
if errorlevel 1 (echo Test compilation failed.& pause & exit /b 1)
echo === Individual FCFS tests ===
java -cp out FCFSTest
if errorlevel 1 (pause & exit /b 1)
echo === FCFS integration tests ===
java -cp out FCFSIntegrationTest
if errorlevel 1 (pause & exit /b 1)
echo === Shared scheduler regression tests ===
java -cp out Scheduling
if errorlevel 1 (pause & exit /b 1)
echo All tests passed.
pause
