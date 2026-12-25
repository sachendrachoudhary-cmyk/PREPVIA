# START HERE — PREPVIA 3D.8C.7A
This package holds 5 additional original question drafts and a capacity planning ledger, not approved academic content or technically credited capacity.
1. Confirm the ZIP SHA-256 and extract to a fresh directory. Compare Verify-3D8C7A.ps1 and Artifact-Inventory-SHA256.csv with the supplied SHA-256.
2. Run verify-only: pwsh -NoLogo -NoProfile -File "<fresh directory>\Verify-3D8C7A.ps1". Use established allowed policy and trusted local Python runtime; if the default Python executable is unavailable, supply -PythonExe. Do not bypass execution policy. If blocked, stop and return error.
3. Verify-only prints receipt path and hash. Return output for engineering verification.
4. After successful verify-only, run owner checkpoint separately: pwsh -NoLogo -NoProfile -File "<fresh directory>\Verify-3D8C7A.ps1" -Install -VerificationReceipt "<verified receipt path>". The script independently regenerates all machine-generated evidence and creates a fresh, uniquely named checkpoint only in D:\PREPVIA\02_Engineering_Checkpoints. No preceding artifact is overwritten.
5. Return exit code, receipt path and SHA-256. Formal CTO acceptance of this 7A original-draft evidence checkpoint is separate from approval of academic eligibility, rights or capacity credit. Do not activate, integrate or release.
