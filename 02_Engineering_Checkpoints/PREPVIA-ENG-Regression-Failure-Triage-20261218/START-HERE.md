# PREPVIA — ENG-RESUME-PREFLIGHT.1A | Failing baseline triage
18 December 2026 IST

## Current receipt
396/396 exported file hashes verified; every one of the prior 144 academic snapshot files exactly matches. Room source v15. Source export count uses its allowlist, not the historic permanent-file count. Two test files were deliberately held by the credential filter; they were not requested or accessed.
The owner-run full debug regression result is 1,084 reported testcase rows: 1,039 PASS, 45 FAIL (including two class initializationError records), 0 separately reported error/skip, Gradle exit 1. 24 classes contain failures. No historical 88/88 pass is revoked without matching its exact selected suite; however the FULL new regression baseline is NOT accepted. 65 PrepviaAce-named records include 60 PASS and 5 FAIL. The five failing migration tests require ACE_V10 through ACE_V14 fixture environment variables; missing fixture is a hypothesis until the actual failure message is checked. SundayExamScheduleTest (4) and Phase3ESundayExamValidationTest (8) all passed.
Failure-Triage-Ledger.csv includes all 45 IDs with source location and preliminary categories; those categories are NOT confirmed root causes. The two old version-10 assertions and legacy evidence/NEET540 inventory expectations show that blindly making old assertions pass could undo required safety changes. Do not modify or skip tests merely to make results green.
The next engineering feature must wait for triage of the failing baseline. No source patches, APK, migrations, learner data changes, new approvals or publication were made.

## Next exact action (no new build or phone)
1. Open COPY-INTO-POWERSHELL-DIAGNOSTICS.txt, copy its entire content, paste as one block into normal Windows PowerShell. Do not change execution policy. If project folder was moved, edit Project before pasting.
2. Script reads existing JUnit XML and checks all 45 failed IDs and total/pass counts match the uploaded run. It captures only bounded failure messages, project stack-frame summaries and fixture-existence metadata; it does not rerun Gradle or open/copy database files.
3. Review the diagnostic JSON locally for private information (pattern redaction is not a guarantee), and upload ONLY that JSON from D:\PREPVIA\02_Engineering_Checkpoints. Do not share credentials, signing keys, student database or raw log.
4. If XML changed or missing, report the console message; do not attempt repetitive new Gradle runs. If the fixture lookup suggests possible candidates, no candidate is trusted without verifying actual synthetic provenance. A live student database must never be used for fixture tests.

## Resume
Inspect exact failure reasons and distinguish obsolete assertions, test environment failures, actual logic regressions and unresolved conditions. Preserve source safeguards. Establish verified selected baseline and full-suite dispositions before implementing ENG-RESUME.2 atomic assessment hardening. Existing academic review flow continues independently; no draft publication.
PowerShell diagnostics were statically reviewed; unavailable for actual Windows execution in this workspace.
