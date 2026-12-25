# PREPVIA — ENG-RESUME-PREFLIGHT.1E
1D accepted: 54/54 across four revised test classes, exit 0; all twelve targeted original failures pass. Across 1B–1D, 19 original test IDs now pass and two JUnit initialization errors are removed. 24 original failure IDs remain plus one newly exposed Chemistry default-assessment failure. No fresh full-suite total yet. All active source hashes remain unchanged.

## What this kit does
Adds exactly one diagnostic test to the already verified isolated 1B/1C/1D project. Creates fresh synthetic in-memory Room database and reports source record identifiers and counts only, no learner data, no real question text or actual learner database. Observes raw/published/structurally eligible inventory by canonical subject; default assessment definition/link presence; NEET/JEE scope routing; legacy classifier subject collisions; actual vs expected chapter IDs for Physics readiness; PYQ rows vs distinct question IDs (not verification); and readiness after six or fewer correct synthetic attempts in only one subject at a time. This is an observational probe, not an academic or full regression acceptance test.

Source review indicates the global default-assessment seed guard fires after Physics has been seeded. It can skip Biology and Chemistry defaults. The current NEET Biology readiness implementation excludes only some legacy prefixes and may include unrelated JEE/Math concepts, while older test fixtures select questions using broad name classifiers. Both must be distinguished using observed evidence. No production change or academic approval is being made.

## Execute
Extract the ZIP into a new folder under D:\PREPVIA\02_Engineering_Checkpoints; open PowerShell inside the extracted folder. Open COPY-INTO-POWERSHELL-1E-SCOPE.txt; paste the entire content into that same PowerShell window. No administrator and no mobile. The script verifies 398 original project files, revised clone hashes and the 1C probe; adds the scope diagnostic only. Runs the single observational unit test offline. Review and upload only PREPVIA-ENG-1E-Scope-*.json (observations should contain a probe.complete line). If it fails or no observations appear, share the receipt regardless. No live DB or raw logs.

The diagnostic Kotlin and PowerShell were statically checked, not executed on Windows. Full engineering and academic release gates remain open.
