# FCFS_REYES — Integrated Group 10 Version

Contributor: Reyes, Ryanne Aaliyah Nicole D. (3ITE)  
Assigned algorithm: First-Come, First-Served (FCFS) Disk Scheduling

## Files
- `Group10Scheduler.java`: latest shared Group 10 GUI with a detailed six-column FCFS movement table.
- `Scheduling.java`: shared algorithm adapter. The FCFS route calls the individual `FCFSDiskScheduler` and transfers its service order, seek path, movements, and total into the shared result model.
- `FCFSDiskScheduler.java`: individual FCFS algorithm.
- `FCFSDiskScheduleResult.java`: result data returned by the FCFS algorithm.
- `tests/FCFSTest.java`: individual FCFS tests.
- `tests/FCFSIntegrationTest.java`: checks the FCFS connection to the shared scheduler and verifies C-LOOK/C-SCAN regression values.
- `Build.bat`, `Run.bat`, `Test.bat`: Windows build, launch, and test scripts.

## FCFS movement table
Only the FCFS module uses: `STEP | FROM | TO | CALCULATION | MOVEMENT | TOTAL`.
Other algorithms retain their existing result table.

## Run in VS Code (Windows)
Open this folder in VS Code, then use Terminal > New Terminal:

```powershell
./Build.bat
./Run.bat
./Test.bat
```

Manual compile and run:

```powershell
New-Item -ItemType Directory -Force -Path out
javac -encoding UTF-8 -d out Group10Scheduler.java Scheduling.java FCFSDiskScheduler.java FCFSDiskScheduleResult.java
java -cp out Group10Scheduler
```

## GitHub note
Copy the files from this package to the root of your fresh FCFS branch and keep the `tests` folder. Do not delete files already inherited from `main` that belong to other group members, including `SJFAlgo.java`. This FCFS package does not replace or claim that file. Keep the shared project files and the other algorithms intact.

The shared GUI's 10–100 request input rule is unchanged. The six-request sample remains covered by the FCFS unit and integration tests.
