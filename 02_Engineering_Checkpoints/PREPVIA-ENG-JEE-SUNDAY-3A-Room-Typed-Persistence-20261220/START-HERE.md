# START HERE — PREPVIA ENG-JEE-SUNDAY.3A
Date: 20 December 2026 (IST)

**Status: candidate prepared; host checks passed; actual Room/Android tests pending. NOT approved for promotion.**

This kit is cumulative for JEE Sunday .1–.3A against the accepted ENG-1S source-only seal. Do NOT apply it to your active Android Studio repo. Do NOT copy it over a previous candidate. No APK, installation, content import, publication, or production migration is authorized.

1. Save the ZIP in `D:\PREPVIA\02_Engineering_Checkpoints`.
2. Extract the contents into a new folder named exactly:
   `D:\PREPVIA\02_Engineering_Checkpoints\PREPVIA-ENG-JEE-SUNDAY-3A-Room-Typed-Persistence-20261220`
3. Open normal Windows PowerShell (administrator rights not required). Run:
   ```powershell
   Set-Location -LiteralPath 'D:\PREPVIA\02_Engineering_Checkpoints\PREPVIA-ENG-JEE-SUNDAY-3A-Room-Typed-Persistence-20261220'
   Get-ChildItem
   notepad .\COPY-INTO-POWERSHELL.txt
   ```
4. In Notepad select all (Ctrl+A), copy, paste the entire command block into PowerShell and press Enter if required. No execution policy changes are needed.
5. The script verifies kit hashes, exact owner-local 1S sealed ZIP, each of its 403 members, and the five known synthetic fixtures. It creates a new uniquely named clone below Engineering Checkpoints, overlays only candidate files, and runs offline targeted Gradle tests. It never modifies the active repository; SDK/cache use and generated clone outputs are expected.
6. Inspect the resulting `PREPVIA-ENG-JEE-SUNDAY-3A-Receipt-*.json` for private information, then upload **only that JSON** here. Do not send any database, local Gradle log, credentials, source-only seal, or cache. If preflight stops before receipt generation, share only the safe console error text.
7. Acceptance requires exit 0, 63 exact expected IDs passing, zero failures/skips/missing/unexpected/duplicates, unchanged source seal and fixture copies, and zero tracked clone source changes. Anything else is a diagnostic, not a passed gate.

Prerequisites: accepted 1S source archive, existing Android Studio JBR/SDK and offline Gradle cache, verified historic synthetic V10–V14 fixture folder at the previously used local paths. The kit deliberately does not include those private/local baseline files. If any prerequisite differs, stop rather than substitute another source archive or database.

Read MASTER-HANDOVER.md for design limits and next milestone. Do not treat successful targeted tests as full regression or release approval.
