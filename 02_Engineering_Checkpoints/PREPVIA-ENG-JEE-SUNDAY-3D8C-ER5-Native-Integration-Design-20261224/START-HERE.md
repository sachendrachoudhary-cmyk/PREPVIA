# ER5 owner checkpoint — start here

Official engineering root: D:\PREPVIA\02_Engineering_Checkpoints; PowerShell 7. No Gradle, Android or runtime remediation command is executed by this kit. Read ER5-Native-Integration-Design.md first.

1. Verify delivered ZIP SHA-256 supplied separately in chat. Extract into a fresh uniquely named Downloads folder. Verify kit manifest and PowerShell verifier hashes supplied in chat.
2. Run pwsh -NoLogo -NoProfile -File $script -ExpectedManifestSHA256 $expectedManifest. The verifier pins the installed ER4 receipt/outer manifest and ER4 verify receipt, validates installed inner kit and recursively replays prior evidence and ER4 model. It regenerates ten ER5 files byte-identically, verifies original tracked hashes before/after and emits a verify-only receipt.
3. Confirm exit code 0 and status ER5_DESIGN_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE. Preserve exact receipt hash. Report actual output.
4. After pre-install checks, use same script with -Install -VerificationReceipt $receipt -ExpectedVerificationReceiptSHA256 $expectedReceipt. This is evidence-only install, not native integration. Unique checkpoint; no overwrite.
5. Report installed owner receipt/hash, installed outer manifest hash and exit code, then formal CTO acceptance. Only a separate authorization can permit ER6.

Contents: design, 45-row matrix, 31 target contracts, source anchors, access scan, five-path future add-only whitelist, original failure/legacy/isolation register, future command plan, unexecuted Gradle init template, original pinned native test ledgers, deterministic builder and verifier. Test IDs and commands are preparation only. Do not execute future plan or create test files until separately authorized.
