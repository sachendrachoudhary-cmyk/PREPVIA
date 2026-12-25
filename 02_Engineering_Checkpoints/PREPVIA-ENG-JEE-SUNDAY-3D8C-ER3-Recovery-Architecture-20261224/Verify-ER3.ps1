[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][ValidatePattern('^[A-Fa-f0-9]{64}$')][string]$ExpectedManifestSHA256,
    [string]$Python,
    [switch]$Install,
    [string]$VerificationReceipt,
    [string]$ExpectedVerificationReceiptSHA256
)
$ErrorActionPreference = 'Stop'
$manifest = Join-Path $PSScriptRoot 'Artifact-Inventory-SHA256.csv'
if ((Get-FileHash -LiteralPath $manifest -Algorithm SHA256).Hash -cne $ExpectedManifestSHA256.ToUpperInvariant()) { throw 'ER3 package manifest mismatch.' }
$verifier = Join-Path $PSScriptRoot 'Verify-ER3.py'
$rows = @(Import-Csv -LiteralPath $manifest)
$target = @($rows | Where-Object { $_.RelativePath -ceq 'Verify-ER3.py' })
if ($target.Count -ne 1 -or (Get-FileHash -LiteralPath $verifier -Algorithm SHA256).Hash -cne $target[0].SHA256) { throw 'ER3 verifier SHA256 mismatch.' }
if (-not $Python) { $Python = (Get-Command python.exe -ErrorAction Stop).Source }
$callArgs = @('-B', $verifier, '--expected-manifest', $ExpectedManifestSHA256.ToUpperInvariant())
if ($Install) {
    if (-not $VerificationReceipt -or $ExpectedVerificationReceiptSHA256 -notmatch '^[A-Fa-f0-9]{64}$') { throw 'Supply exact verification receipt and its SHA256 before installation.' }
    if ((Get-FileHash -LiteralPath $VerificationReceipt -Algorithm SHA256).Hash -cne $ExpectedVerificationReceiptSHA256.ToUpperInvariant()) { throw 'ER3 verify receipt mismatch.' }
    $callArgs += @('--install', '--verification-receipt', $VerificationReceipt, '--expected-verification-receipt', $ExpectedVerificationReceiptSHA256.ToUpperInvariant())
} elseif ($VerificationReceipt -or $ExpectedVerificationReceiptSHA256) { throw 'Receipt options require -Install.' }
& $Python @callArgs
$code = $LASTEXITCODE
if ($code -ne 0) { exit $code }
exit 0
