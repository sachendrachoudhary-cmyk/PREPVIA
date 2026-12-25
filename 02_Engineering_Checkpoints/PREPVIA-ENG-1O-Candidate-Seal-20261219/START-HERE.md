# PREPVIA — ENG-RESUME-PREFLIGHT.1O | Conditional engineering acceptance and local recovery seal
Date: 19 December 2026 IST.

## Accepted evidence, not production release
ENG-1N full regression actually ran 1,105 unique tests: 1,103 pass, 2 fail, 0 skip; Gradle exit 1 owing to the two failed assertions. The fixture safety test passed separately; all 1,105 IDs and outcomes match the independent projected ledger exactly. No unexpected original, baseline, candidate or fixture changes were reported. Relative to original 45 failures, 42 pass, two obsolete initialization-error IDs were removed, one remains failed; one additional failure remains. The engineering candidate is conditionally accepted for preservation and further controlled development only. Neither a clean build nor public release is declared.

## Why seal the candidate?
The accepted full-run candidate is a known recovery point, but exists only on the user's Windows machine. Preserve a verified, source-only local archive before the next correction cycle. This does NOT overwrite a previous backup or active source, copy credentials/databases/signing, import content, publish, activate or run any Gradle task. Archive contains 398 tracked source/config/test paths plus five test probes, not the entire 430-file historical project backup, not an APK and not a full disaster recovery backup. Keep it locally even if the cloud package contains manifests; the cloud package does not contain those source bytes.

## Execute
1. Extract into D:\PREPVIA\02_Engineering_Checkpoints\PREPVIA-ENG-1O-Candidate-Seal-20261219.
2. Open PowerShell, change into the extracted folder, and open COPY-INTO-POWERSHELL-1O-CANDIDATE-SEAL.txt using Notepad. Copy all text and paste into PowerShell.
3. The script checks every artifact hash, 398 active and candidate preimages, 5 candidate test probes, then creates a unique ENG-RESUME-1O timestamp directory under the engineering checkpoint root. It copies and hashes every one of 403 explicit files, makes a source-only ZIP, opens each ZIP entry to recompute its SHA-256, and rechecks the active/candidate/staging paths. If a check fails, stop; preserve incomplete artifacts for diagnosis instead of retrying blindly. No execution policy change required.
4. Keep the source archive, sidecar manifests and local copy in the new folder. Review and upload ONLY PREPVIA-ENG-1O-CandidateSeal-*.json. Do NOT upload the source archive, databases, private files, credentials, or raw logs.
5. Next: verify the receipt; if accepted, use the sealed candidate as the recovery baseline. Continue the independent academic review intake and isolated provenance hardening; do not promote to production.

## Release-gate and candidate-promotion review
See Release-Gate-Register.csv and CTO-RELEASE-REVIEW.md. Exact held test IDs remain visibly failing. Missing-Assessment-Disposition.csv records all 31 legacy definitions; no activation. Evidence/ contains sanitized 1H–1N receipts and Verified-Full-Test-IDs.csv has the fresh measured outcomes. Cumulative-Engineering-Checkpoint.json and Candidate-Delta-Ledger.csv preserve the current state. Preserve prior kits and clones on Windows.

## Continuity
Active project remains %USERPROFILE%\Downloads\PREPVIA-Sunday-Dev-20261208-175609.
Accepted full regression candidate is D:\PREPVIA\02_Engineering_Checkpoints\ENG-RESUME-1N-20261219-203635-082c875e\Candidate; tested from accepted 1M clone. Room v15; no new academic approvals or publications. Historical inventory 107 chapters, 353 topics, 565 eligible MCQs; academic drafts and assessment allocations remain separate and unapproved. Scholar outputs in D:\PREPVIA\04_Scholar_Review\Review Outcomes. Do not repeat completed screening or engineering tests unless new changes necessitate regression. Next chat can resume with this archive and final seal receipt; provide exact candidate and active source paths and retained prior backups.
