[CmdletBinding()]
param(
 [Parameter(Mandatory)][string]$ExpectedManifestSHA256,
 [string]$PythonExe="$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe",
 [string]$ScratchRoot=[IO.Path]::GetTempPath(),
 [switch]$Install,
 [string]$VerificationReceipt,
 [string]$ExpectedVerificationReceiptSHA256
)
$ErrorActionPreference='Stop';Set-StrictMode -Version Latest
$root='D:\PREPVIA\02_Engineering_Checkpoints';$kit=$PSScriptRoot
function Assert([bool]$ok,[string]$message){if(!$ok){throw $message}}
function Hash([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function Manifest([string]$folder){
 $manifest=Join-Path $folder 'Artifact-Inventory-SHA256.csv'
 Assert ((Hash $manifest) -ceq $ExpectedManifestSHA256) 'Pinned kit manifest SHA256 mismatch'
 $rs=@(Import-Csv -LiteralPath $manifest)
 $all=@(Get-ChildItem -LiteralPath $folder -Force -Recurse)
 Assert (@($all|Where-Object {$_.Attributes -band [IO.FileAttributes]::ReparsePoint}).Count -eq 0) 'Reparse points not allowed'
 Assert (@($rs|Group-Object RelativePath|Where-Object Count -ne 1).Count -eq 0) 'Duplicate manifest path'
 Assert (@($all|Where-Object {!$_.PSIsContainer}).Count -eq ($rs.Count+1)) 'Manifest file count'
 foreach($r in $rs){
  Assert ($r.RelativePath -notmatch '(^/|(^|/)\.\.?(/|$)|\\|:)' -and ![string]::IsNullOrWhiteSpace($r.RelativePath)) 'Unsafe manifest path'
  $p=Join-Path $folder $r.RelativePath
  Assert ((Get-Item -LiteralPath $p).Length -eq [long]$r.Bytes -and (Hash $p) -ceq $r.SHA256) "Manifest mismatch: $($r.RelativePath)"
 }
 return $rs
}
$rs=@(Manifest $kit)
$cp='ENG-JEE-SUNDAY.3D.8C.ER1'
$summaryHash=Hash (Join-Path $kit 'Evidence\Diagnostic-Summary.json')
if($Install){
 Assert (![string]::IsNullOrWhiteSpace($VerificationReceipt) -and ![string]::IsNullOrWhiteSpace($ExpectedVerificationReceiptSHA256)) 'Provide exact verify-only receipt and expected SHA256'
 Assert ((Hash $VerificationReceipt) -ceq $ExpectedVerificationReceiptSHA256) 'Verify-only receipt SHA mismatch'
 $vr=Get-Content -LiteralPath $VerificationReceipt -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($vr.Status -ceq 'ER1_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE' -and $vr.Checkpoint -ceq $cp -and $vr.ManifestSHA256 -ceq $ExpectedManifestSHA256 -and $vr.SummarySHA256 -ceq $summaryHash -and $vr.GenerationExitCode -eq 0) 'Verify-only receipt binding'
}
Assert (Test-Path -LiteralPath $PythonExe -PathType Leaf) 'Specify trusted Python using -PythonExe'
Write-Host '[1/4] Read-only ER1 diagnostic kit manifest verified.'
$scratch=Join-Path ([IO.Path]::GetFullPath($ScratchRoot)) ('PREPVIA-ER1-Verify-'+[guid]::NewGuid().ToString('N'))
Assert (!(Test-Path -LiteralPath $scratch)) 'Scratch exists'
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Evidence'
& $PythonExe -B (Join-Path $kit 'Analyze-ER1.py') --official $root --kit $kit --out $rebuild
$genExit=$LASTEXITCODE;Assert ($genExit -eq 0) "Diagnostic generation or owner authority check failed: $genExit"
Write-Host '[2/4] Owner receipts, prior 7P artifacts, archived 7Q evidence, historical XML cases, 473 tracked sources, and exact historical test IDs verified.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Evidence/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Evidence count'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(9)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Rebuilt mismatch: $($r.RelativePath)"
}
$s=Get-Content -LiteralPath (Join-Path $rebuild 'Diagnostic-Summary.json') -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($s.TrackedSourceHashesVerifiedBeforeAndAfter -eq 473 -and $s.HistoricalExactTestIDs -eq 1602 -and $s.HistoricalPassed -eq 1600 -and $s.HistoricalFailed -eq 2 -and $s.SourceTraceAnchors -eq 35 -and $s.MissingDefinitionsHistoricallyCorroborated -eq 31 -and !$s.FreshRegressionExecuted -and !$s.RemediationAuthorized -and $s.HistoricalFailuresResolved -eq 0 -and $s.HistoricalFailuresWaived -eq 0 -and $s.NewCapacityCredited -eq 0 -and $s.MinimumTechnicalShortfallStillOpen -eq 91 -and $s.ApprovalGatesClosed -eq 0 -and !$s.'7QFinalAcceptance' -and !$s.RuntimeModified -and !$s.ProductionPromotion) 'Diagnostic hold boundary'
$null=Manifest $kit
Write-Host '[3/4] Byte-identical diagnostic evidence verified.'
$receipt=[ordered]@{
 Checkpoint=$cp;Status='ER1_VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE';ManifestSHA256=$ExpectedManifestSHA256;SummarySHA256=$summaryHash;GenerationExitCode=$genExit;VerifiedAt=(Get-Date).ToString('o');Prior7PReceiptSHA256='551F74064D4EEFCA99E6910CB920E257BBB842104E2D7640D2C2CF2A94382421';Prior7QPreflightReceiptSHA256='3C3CFF70A804E54C22EE8140849FA965331276EA9F64E31C3471589F16CF0AF0';TrackedSourcesVerified=473;HistoricalXMLCasesVerified=2;HistoricalTestIDs=1602;HistoricalPassed=1600;HistoricalFailures=2;SourceTraceAnchors=35;HistoricalMissingDefinitions=31;RootCause=$s.RootCause;FreshRegressionExecuted=$false;GuardRuntimeBranchInstrumentedFresh=$false;HistoricalFailuresResolved=0;HistoricalFailuresWaived=0;NewCapacityCredited=0;MinimumTechnicalShortfallStillOpen=91;ApprovalGatesClosed=0;Final7QAcceptance=$false;RuntimeModified=$false;ProductionPromotion=$false
}
if($Install){
 $name='ENG-JEE-SUNDAY-3D8C-ER1-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8)
 $dest=Join-Path $root $name;Assert (!(Test-Path -LiteralPath $dest)) 'Destination exists'
 New-Item -ItemType Directory -Path $dest -ErrorAction Stop|Out-Null
 foreach($r in $rs){
  $target=Join-Path $dest $r.RelativePath;$parent=Split-Path -Parent $target
  if(!(Test-Path -LiteralPath $parent)){New-Item -ItemType Directory -Path $parent -ErrorAction Stop|Out-Null}
  Copy-Item -LiteralPath (Join-Path $kit $r.RelativePath) -Destination $target -ErrorAction Stop
 }
 Copy-Item -LiteralPath (Join-Path $kit 'Artifact-Inventory-SHA256.csv') -Destination (Join-Path $dest 'Artifact-Inventory-SHA256.csv')
 $null=Manifest $dest
 $receipt.Status='ER1_OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE'
 $receipt['VerifyOnlyReceiptSHA256']=Hash $VerificationReceipt
 $receipt['CheckpointDirectory']=$dest
 $receiptPath=Join-Path $dest ("PREPVIA-ER1-Receipt-$name.json")
}else{$receiptPath=Join-Path $scratch 'Verify-Only-Receipt.json'}
$receipt|ConvertTo-Json -Depth 6|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - read-only diagnosis only. No remediation, approval, activation or release.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$ExpectedManifestSHA256;TrackedSourcesVerified=473;HistoricalXMLCasesVerified=2;HistoricalTestIDs=1602;HistoricalFailures=2;SourceTraceAnchors=35;HistoricalMissingDefinitions=31;RootCause=$s.RootCause;HistoricalFailuresResolved=0;NewCapacityCredited=0;ApprovalGatesClosed=0;FreshRegressionExecuted=$false;Final7QAcceptance=$false}|Format-List
exit 0
