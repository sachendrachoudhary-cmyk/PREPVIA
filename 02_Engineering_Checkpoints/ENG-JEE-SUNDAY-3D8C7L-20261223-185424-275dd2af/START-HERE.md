# START HERE — 3D.8C.7L

1. Verify the ZIP SHA-256 from the assistant's delivery response. Extract to a new unique directory in Downloads.
2. Verify Artifact-Inventory-SHA256.csv and Verify-3D8C7L.ps1 against the supplied SHA-256 values.
3. Run pwsh -NoLogo -NoProfile -File .\Verify-3D8C7L.ps1 (verify-only). It requires the accepted 7K authority at D:\PREPVIA\02_Engineering_Checkpoints, the full preceding chain, and the trusted local Python with pypdf and Pillow. A custom trusted Python may be supplied via -PythonExe.
4. Require exit 0 and VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE. Save the exact receipt path and SHA-256. Review the report and evidence.
5. After checking the freshly printed receipt and the pinned script, run pwsh -NoLogo -NoProfile -File .\Verify-3D8C7L.ps1 -Install -VerificationReceipt <exact receipt path>. This creates a fresh owner evidence checkpoint only. No app, sealed authority, production DB, question count, eligibility or release change.
6. Require exit 0 and OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE. Return the console output for formal CTO acceptance before another stage.

See Primary-Source-Recovery-7L-Report.md and Evidence/Verification-Summary.json. Visual observations are human-readable AI desk observations, not independent teacher review. Actual key entries are never transferred to PREPVIA content.
