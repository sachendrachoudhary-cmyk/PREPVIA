# PREPVIA ER7 — controlled candidate-only runtime integration

**Owner authorized, preparation only. Native owner execution is required, not yet performed.** 
Official engineering root: D:\PREPVIA\02_Engineering_Checkpoints. Read ER7-Integration-Design.md first.

1. Verify the delivered ZIP and extract to a fresh unique Downloads directory. Pin the inner manifest and PowerShell runner to the supplied SHA-256 values.
2. Execute Run-ER7.ps1 with -ExpectedManifestSHA256. Use PowerShell 7, known Python runtime, existing offline local Gradle 9.3.1/JBR/SDK/Robolectric inputs. No wrapper or dependency downloads.
3. The runner pins the installed ER6 receipt/manifest, rechecks 19 execution artifacts and nine raw reports, recursively regenerates ER5 and prior evidence. It verifies the original 473 sources; independently copies them into a unique temporary clone. Applies the exact nine runtime files (eight replacements and one addition) and six test-only additions (five accepted ER6, one ER7). 480 tracked files expected in the clone.
4. Execute 12 new candidate-integration tests, 41 unchanged ER6 reference tests on the new runtime, then 22 original characterization cases. All three groups use separate test homes and raw XML retention. No comprehensive suite. No test changes or skips.
5. The only planned conflict is the legacy C test which explicitly requires inserting a shrunk missing default. If it fails at its unchanged requireNotNull line (the absent row), archive the failure as an additional unresolved incompatibility, not a pass, not a waiver. The two historical failures remain failures. Any other failure, missing test, skipped test, changed signature, build failure, source mismatch, or toolchain miss blocks. A candidate evidence-ready receipt (if achieved) still does not mean regression accepted.
6. Report the actual complete final status, receipt path/hash, evidence manifest hash, case counts and exit code. Do not install anything yet. The next step is independently reparsing and installing evidence only after actual results are available.

No source in the official candidate, Git archive, production runtime, APK, device, credentials, database or academic repository is modified. Do not run against production or a real learner database. No actual release, capacity credit, rights decision, gate closure, historical regression waiver, or final 7Q acceptance. Keep disposable clone and sealed run evidence until owner verification.
