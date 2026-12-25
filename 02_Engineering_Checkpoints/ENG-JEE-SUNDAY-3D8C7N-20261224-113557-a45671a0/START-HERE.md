# START HERE — 3D.8C.7N
This package is evidence-only. Extract to a fresh Downloads subdirectory. Verify ZIP, verifier and manifest SHA-256 against the delivery message. Run PowerShell 7:
    pwsh -NoLogo -NoProfile -File .\Verify-3D8C7N.ps1
The verifier uses the existing local Python+pypdf runtime and the accepted authorities under D:\PREPVIA\02_Engineering_Checkpoints. It checks all package hashes, rebuilds the full accepted prior chain, regenerates 7N evidence byte-identically, checks safety boundaries and writes a verify-only receipt to a unique scratch directory. No installation on verify-only.
After exit 0, rehash the exact new receipt and verifier before running:
    pwsh -NoLogo -NoProfile -File .\Verify-3D8C7N.ps1 -Install -VerificationReceipt 'EXACT_VERIFY_ONLY_RECEIPT_PATH'
Install creates a new unique checkpoint only, not a modification of any existing checkpoint, assessment or runtime source. Report the receipt and hash for CTO acceptance. Never paste printed status lines as commands. Do not proceed to another checkpoint until accepted.
