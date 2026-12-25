# START HERE — verify and optionally install
1. Save the exact ZIP from the conversation, verify the SHA256 shown there (do not rely on filename). Extract into a NEW temporary directory.
2. From a PowerShell 7 shell, run pwsh -NoLogo -File <extracted-kit-directory>\Verify-3D8C6C1.ps1. Verify exit code 0; review JSON and 29 records / 24 draft fingerprints. Verify-only writes nothing to D:\PREPVIA.
3. Run the same script with -Install only after verify-only passes. Creates a unique owner checkpoint; never overwrites. Capture the generated receipt path, SHA256 and exit code. On error, stop and preserve any partial directory for investigation. Do not rerun accepted Gradle work. Neither verification nor installation entails academic release approval.
4. Paste complete output to ChatGPT, then expressly accept the verified tranche checkpoint if satisfied. Only 29/195 Biology reviewed; next 166 remain. Continue 3D.8C.6C.2.
