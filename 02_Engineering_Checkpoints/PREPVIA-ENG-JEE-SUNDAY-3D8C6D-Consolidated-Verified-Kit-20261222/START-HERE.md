# START HERE
This kit is an evidence-only consolidation, NOT academic release. Do not overwrite existing accepted artifacts. The official root is D:\PREPVIA; the assistant staged delivery outside it because the official root is read-only in this session.

1. Validate the downloaded ZIP SHA-256 against the separately supplied hash. Extract to a fresh directory.
2. Validate Verify-3D8C6D.ps1 and Artifact-Inventory-SHA256.csv SHA-256 against independently supplied hashes.
3. Run PowerShell 7 under your existing allowed execution policy; no bypass or policy change. Python 3.9+ is needed. Default path uses the existing Codex runtime Python; provide a trusted local interpreter via -PythonExe if absent.
4. Run verify-only: pwsh -NoLogo -NoProfile -File "<fresh directory>\Verify-3D8C6D.ps1". Exit 0 prints a freshly generated Verify-Only-Receipt.json path and SHA256. Read the report and ledger. If blocked by execution policy, stop and report the error; no changes to policy.
5. Run separate fresh owner checkpoint, using the actual receipt path printed: pwsh -NoLogo -NoProfile -File "<fresh directory>\Verify-3D8C6D.ps1" -Install -VerificationReceipt "<Verify-Only-Receipt.json path>". The script repeats verification, then creates a unique D:\PREPVIA\02_Engineering_Checkpoints\ENG-JEE-SUNDAY-3D8C6D-... checkpoint, verifies its copied manifest, and writes a receipt.
6. Return owner verify and install exit codes, receipt path, hash and receipt JSON. Formal CTO acceptance of 6D remains separate; do not start 6C.7/3D.8C.7 capacity development until 6D is accepted.

The script uses only the existing immutable accepted handover ZIP and official eight review receipt files. Regeneration compares the 13 evidence outputs byte-for-byte. No Gradle, application, source, database, credentials, APK, device or production actions.
