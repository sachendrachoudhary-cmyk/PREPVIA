# START HERE — 7P
This evidence kit was prepared in the cloud from four verified accepted package copies after workstation disconnection. It does not contain a new owner receipt. The Windows verifier MUST verify the installed 7O owner receipt and recursively regenerate the accepted chain, then regenerate 7P byte-identically.
1. Download ZIP using original filename and extract to a fresh Downloads subfolder.
2. Compare ZIP, verifier and manifest hashes with delivery message.
3. Run PowerShell 7: pwsh -NoLogo -NoProfile -File .\Verify-3D8C7P.ps1
4. If exit 0, rehash the exact fresh verify-only receipt, manifest and verifier. Then run the same script with -Install -VerificationReceipt 'EXACT_VERIFY_ONLY_RECEIPT_PATH' only after verification.
Uses the existing trusted Python/pypdf runtime under your profile and D:\PREPVIA\02_Engineering_Checkpoints. -Install creates a unique new evidence-only checkpoint. Never pass --prepare-copy to owner verification; it is an offline preparation mode and writes no receipt.
No runtime or assessment changes, no reviewer assignment, no approval or release. Submit output to CTO before advancing. Preserve this package and all historical evidence.
