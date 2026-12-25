# START HERE — 3D.8C.7O
Evidence and recommendation package only. Extract to a fresh Downloads subdirectory.
Verify ZIP, verifier and manifest SHA-256 against the delivery message.
Run PowerShell 7:
    pwsh -NoLogo -NoProfile -File .\Verify-3D8C7O.ps1
Uses existing Python+pypdf and accepted authorities under D:\PREPVIA\02_Engineering_Checkpoints. Rebuilds previous accepted evidence recursively and regenerates all 7O evidence byte-identically, checks safety boundaries, and writes a unique verify-only receipt. No install on verify-only.
After exit 0, rehash the exact printed receipt and verifier and run:
    pwsh -NoLogo -NoProfile -File .\Verify-3D8C7O.ps1 -Install -VerificationReceipt 'EXACT_VERIFY_ONLY_RECEIPT_PATH'
The install creates a unique engineering checkpoint only, without changing prior authorities, assessments or runtime sources. Submit the receipt for CTO acceptance. Do not paste printed status lines as commands. Do not advance until formally accepted.
