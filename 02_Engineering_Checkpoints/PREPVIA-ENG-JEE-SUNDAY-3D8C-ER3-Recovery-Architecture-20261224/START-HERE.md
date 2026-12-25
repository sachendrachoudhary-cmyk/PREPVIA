# PREPVIA ER3 — design evidence only
Read ER3-Recovery-Architecture.md, State-Contract.json and Evidence/Design-Summary.json.
The 31-row JSON carries the full previous 7P assessment planning object. All counts and approvals remain unchanged. The 45 planned tests are not executed; they belong to separately authorized candidate/future stages. ER2 receipt, manifest, and raw XML remain owner-local; the verifier pins/reparses them and replays the accepted read-only ER1 authority. No prior Android runs repeated; no permanent runtime modifications.

1. Download/extract the ZIP into a unique new directory under Downloads. Check ZIP, manifest and PowerShell script SHA256 against the values supplied in the chat before execution.
2. Run Verify-ER3.ps1 in pwsh, -ExpectedManifestSHA256 <pinned manifest> (optional -Python <exact existing python.exe path>).
3. Confirm exit 0 and ER3_DESIGN_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE. Preserve the exact verification receipt path and hash.
4. Run the same script with -Install -VerificationReceipt <exact path> -ExpectedVerificationReceiptSHA256 <exact hash>, and -ExpectedManifestSHA256. This revalidates everything and stages a new evidence-only folder under D:\PREPVIA\02_Engineering_Checkpoints. No app/build/DB write. If any error, do not retry with altered inputs or remove incomplete folders; report exact output.
5. Report final owner checkpoint receipt and manifest SHA256 and exit code. Formal CTO acceptance required before ER4; final 7Q stays on hold. No automatic implementation/release authorization.
