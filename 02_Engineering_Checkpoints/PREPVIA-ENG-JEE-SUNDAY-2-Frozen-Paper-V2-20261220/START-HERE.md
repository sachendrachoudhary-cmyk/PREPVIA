# PREPVIA — ENG-JEE-SUNDAY.2 (20 Dec 2026 IST)
**Isolated V2 frozen-paper contract and SQL migration rehearsal completed. Android integration remains pending.**

1. Preserve the ENG-1S accepted recovery checkpoint, ACAD-REVIEW-INTAKE.5 and ENG-JEE-SUNDAY.1 packages.
2. Read Architecture-and-Handover.md, Migration-Plan/ROOM-INTEGRATION.md, Cumulative-Checkpoint.json and Verification/*.txt.
3. Candidate-Delta contains six additive source files: the three byte-identical .1 candidates plus three new .2 files. No existing Android files changed. The three JEE classes/test adapters are not connected to Android code.
4. The 30 new checks and 20 previous host checks were freshly executed with Java 21's compiler API using Java 11 source/target (not --release 11; missing Java 11 release symbols). The 11 SQL checks ran against a synthetic in-memory SQLite schema using the exact three V1 DDL statements extracted from DatabaseMigrations.kt, not a full Room migration or native Kotlin V1 regression.
5. The test blob is explicitly synthetic and contains visible answer keys. Never import it into an app database or share it as academic content. SHA-256 detects modification only when checked against an independently trusted digest. No secure server, approval, actual question, or public release created here.
6. Store this ZIP under D:\PREPVIA\02_Engineering_Checkpoints. No PowerShell execution or installation required now. Do not apply the proposed SQL to the real database.
7. Next ENG-JEE-SUNDAY.3A: isolate typed snapshot persistence plus typed attempt lifecycle and test against actual Room/Gradle on a verified clone. Preserve v15 and V1 interpretation; if Room migration is accepted, stage additive v16 only after migration audit, full backup/restore and migration tests. No activation. .3B wire exact scoped dispatch, UI and timer/submit; .4 result/rank and device validation. Continue practice rotation V1 workstream.
