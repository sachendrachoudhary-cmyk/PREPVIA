# START HERE — PREPVIA 3D.8C.6C.7
Verify ZIP and verifier SHA-256 against the separately supplied expected values before execution. Extract to a fresh uniquely named Downloads folder and use PowerShell 7 (pwsh). Do not alter machine execution policy.
1. Run pwsh -NoLogo -NoProfile -File "<fresh extraction path>\Verify-3D8C6C7.ps1"
2. Confirm exit code 0 and 34 exact IDs, 21 changed fingerprints, exact 251/251 union, no rights/release/activation/capacity change. Verify-only writes nothing to D:\PREPVIA.
3. Only if verification passes, run the same command with -Install. This writes a fresh owner checkpoint under D:\PREPVIA\02_Engineering_Checkpoints, verifies the installed manifest, prints receipt path and SHA256. Do not overwrite existing checkpoint.
4. Paste full receipt and installation exit code. Formal CTO acceptance remains required. No activation/production authorization. No accepted tests rerun.
5. After acceptance, preserve a comprehensive accepted handover before consolidation and capacity development. Historical two regression holds remain open.