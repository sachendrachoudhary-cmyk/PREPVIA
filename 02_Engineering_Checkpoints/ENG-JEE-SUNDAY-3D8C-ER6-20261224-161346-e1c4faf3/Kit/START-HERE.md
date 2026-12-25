# PREPVIA — ER6 controlled native test-only execution

**Status:** prepared for owner-side execution, not compiled or run in preparation. No final ER6 checkpoint or installation is included.

Accepted ER5 authority is pinned to the previously reported installed owner receipt and manifest. The owner runner recursively verifies the installed ER5/ER4/ER3/ER2/ER1/7P chain before making any test clone, checks the 473 original tracked file hashes, and replays authority after successful execution. It is restricted to the official checkpoint root D:\PREPVIA\02_Engineering_Checkpoints.

## Execution

Use PowerShell 7, extract into a fresh directory, verify the ZIP SHA-256 and the Artifact-Inventory-SHA256.csv SHA-256 supplied separately. The PowerShell wrapper independently verifies every kit artifact before running Python.

Run:
```powershell
pwsh -NoLogo -NoProfile -File $script -ExpectedManifestSHA256 $expectedManifest
$runExit = $LASTEXITCODE
Write-Host "ER6 execution exit code: $runExit"
```

Do not retry automatically if blocked. Send the complete final console output, the run receipt path and its SHA-256, and the evidence manifest SHA-256. On a blocker, send the error and the affected Gradle log/results JSON (and raw XML if requested). Do not delete the disposable run directory until reviewed.

The script uses the existing trusted Python runtime, approved offline Gradle 9.3.1 cache, JBR, compile SDK 36.1 and cached Robolectric jars. Optional explicit paths are supported by -PythonExe, -GradleHome, -JavaHome, -Sdk, and -RobolectricDependencyRoot; no new toolchain download, security change, or workaround is authorized. The preparation environment does not provide Kotlin/Gradle/Android execution; native compilation is an owner-side gate. Copying dependency artifacts and compiling both clones can take significant time and temporary disk space. In-scope builds may write disposable build outputs, cache files and synthetic fixture data only. Original source and checkpoint remain read-only. Gradle and Robolectric offline mode is not a claim of network firewall isolation.

## Exact scope

1. Create unique TEMP work directory. Copy only pinned tracked files plus the credentials-free example template to each independent clone.
2. New clone: exactly 473 unchanged original files + five add-only Kotlin files (478 total); never modify any original source or main source.
3. New test methods: 41 across four classes. In-memory Room fixtures exercise the actual DAO/snapshot/engine APIs with synthetic content; policy and held-access adapter are test-only implementations. No real data, no real approval or permission, no deployment.
4. Only if the 41 exact methods pass, execute the 22 original methods in the separate baseline clone (473 original files, no test additions). Expected characterization: 20 pass and the two historical assertions fail exactly as previously reported. The historical failures stay failures; they are never waived or remapped to passes. Actual Gradle exits and raw JUnit XML are retained.
5. Verify exact identities, no skips/errors, no missing or extra tests, exact historical signatures, clone and source hashes. Each test phase is filtered; the full 1602/1643 regression is explicitly not executed. A successful runner exit is only focused evidence of the bounded ER6 test-only harness, not a comprehensive pass.
6. Seal a hash manifest and ER6-Run-Receipt.json in the unique disposable run folder. No auto-install, no owner checkpoint, no permanent runtime correction.

## Hold conditions

31 real targets remain held (18 Chemistry, 13 Biology); 91 minimum technical shortfall; 33 conservative residual memberships not unique; separate PYQ release gap 20; all nine approval gates open; zero approved new capacity, rights/teacher/academic decisions, production rows or activation. JEE Sunday remains PCM only. Full runtime exam isolation, historical root-cause remediation, full regression, and final 7Q acceptance remain unresolved/held.

The static local checks (hashes, exact test names, clone whitelist, and synthetic XML parser fixtures) are preparation checks, not native test outcomes.
