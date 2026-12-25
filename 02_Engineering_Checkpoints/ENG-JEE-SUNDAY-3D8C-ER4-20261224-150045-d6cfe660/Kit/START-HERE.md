# ER4: controlled candidate-only prototype evidence
1. Read ER4-Prototype-Report.md and Evidence/Model-Test-Results-45.csv. The standalone Python reference model is not app code. 41 synthetic scenarios passed during preparation; R41-R44 not executed. No Kotlin/Room/Android/Gradle test or real publication occurs in this kit.
2. Download ZIP and verify ZIP, manifest, PowerShell script SHA-256 from chat. Extract into a unique Downloads folder. Use pwsh -NoProfile -File Verify-ER4.ps1 -ExpectedManifestSHA256 <pinned hash>, optionally -Python <existing Python.exe path>.
3. Verify exit code zero and ER4_MODEL_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE. Preserve exact new verify-only receipt path and hash.
4. After review, invoke the same PowerShell script with -Install -VerificationReceipt <path> -ExpectedVerificationReceiptSHA256 <hash>. Fresh verification required; installs only a uniquely named evidence checkpoint under D:\PREPVIA\02_Engineering_Checkpoints. No project code changed or copied into official candidate. On error, stop and report exact output.
5. Formal acceptance required; no implementation or release permission. Final 7Q controlled hold.
