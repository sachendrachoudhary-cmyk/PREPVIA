[CmdletBinding()]
param(
 [string]$ArchivePath='D:\PREPVIA\02_Engineering_Checkpoints\PREPVIA-Part19-Accepted-Handover-20261222-174203-deff5d10\PREPVIA-ENG-JEE-SUNDAY-3D8C6C7-Accepted-Handover-PART19-20261222-173041-82c891a3.zip',
 [string]$PythonExe="$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe",
 [switch]$Install,
 [string]$VerificationReceipt
)
$ErrorActionPreference='Stop'; Set-StrictMode -Version Latest
$root='D:\PREPVIA\02_Engineering_Checkpoints'
$kit=$PSScriptRoot
function Assert([bool]$ok,[string]$message){if(!$ok){throw $message}}
function Hash([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function Manifest([string]$folder){
 $manifest=Join-Path $folder 'Artifact-Inventory-SHA256.csv'
 $rs=@(Import-Csv -LiteralPath $manifest)
 $all=@(Get-ChildItem -LiteralPath $folder -Force -Recurse)
 Assert (@($all|Where-Object {$_.Attributes -band [IO.FileAttributes]::ReparsePoint}).Count -eq 0) 'Reparse point not allowed'
 Assert (@($rs|Group-Object RelativePath|Where-Object Count -ne 1).Count -eq 0) 'Duplicate manifest path'
 Assert (@($all|Where-Object {!$_.PSIsContainer}).Count -eq ($rs.Count+1)) 'Manifest file count'
 foreach($r in $rs){
  Assert ($r.RelativePath -notmatch '(^/|(^|/)\.\.?(/|$)|\\|:)' -and ![string]::IsNullOrWhiteSpace($r.RelativePath)) 'Unsafe manifest path'
  $p=Join-Path $folder $r.RelativePath
  Assert ((Get-Item -LiteralPath $p).Length -eq [long]$r.Bytes -and (Hash $p) -ceq $r.SHA256) "Manifest mismatch: $($r.RelativePath)"
 }
 return $rs
}
$manifestPath=Join-Path $kit 'Artifact-Inventory-SHA256.csv'
$mh=Hash $manifestPath
$archiveHash=Hash $ArchivePath
Assert ($archiveHash -ceq '692ED817187124161B0592EC0EDDD2BB807BC6375E2666EC57EE8791BEA2732C') 'Handover ZIP hash mismatch'
$rs=@(Manifest $kit)
Assert (Test-Path -LiteralPath $PythonExe -PathType Leaf) 'Provide trusted Python 3.9+ executable via -PythonExe'
$summaryPath=Join-Path $kit 'Evidence\Verification-Summary.json'
$summaryHash=Hash $summaryPath
if($Install){
 Assert (![string]::IsNullOrWhiteSpace($VerificationReceipt)) 'Run verify-only first; supply its exact receipt path'
 $vr=Get-Content -LiteralPath $VerificationReceipt -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($vr.Status -ceq 'VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE' -and $vr.ManifestSHA256 -ceq $mh -and $vr.HandoverSHA256 -ceq $archiveHash -and $vr.SummarySHA256 -ceq $summaryHash -and $vr.GenerationExitCode -eq 0) 'Verify-only receipt does not match'
}
Write-Host '[1/4] Package manifest and handover ZIP verified.'
$scratch=Join-Path ([IO.Path]::GetTempPath()) ('PREPVIA-3D8C6D-Verify-'+[guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Evidence'
& $PythonExe (Join-Path $kit 'Consolidate-6D.py') --archive $ArchivePath --official $root --out $rebuild
$genExit=$LASTEXITCODE
Assert ($genExit -eq 0) "Reconstruction exit $genExit"
Write-Host '[2/4] Nested authorities, fingerprints and registers reconstructed.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Evidence/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Reconstructed evidence count mismatch'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(9)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Recomputed evidence mismatch: $($r.RelativePath)"
}
Assert ((Hash $ArchivePath) -ceq $archiveHash -and (Hash $manifestPath) -ceq $mh) 'Authority changed during verification'
$null=Manifest $kit
Write-Host '[3/4] Byte-identical evidence regeneration verified.'
$summary=Get-Content -LiteralPath $summaryPath -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($summary.Originals -eq 251 -and $summary.Drafts -eq 166 -and $summary.MinimumTechnicalShortfall -eq 91 -and $summary.NewCapacityCredited -eq 0 -and $summary.Activated -eq 0 -and !$summary.ComprehensiveRegressionAccepted) 'Acceptance boundary'
$receipt=[ordered]@{
 Checkpoint='ENG-JEE-SUNDAY.3D.8C.6D'; Status='VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE'; ManifestSHA256=$mh; HandoverSHA256=$archiveHash; SummarySHA256=$summaryHash; GenerationExitCode=$genExit; ManifestFiles=$rs.Count; RegeneratedEvidenceFiles=$expected.Count; VerifiedAt=(Get-Date).ToString('o'); Originals=251; Drafts=166; MinimumTechnicalShortfall=91; RightsCleared=0; AcademicReleaseApproved=0; NewCapacityCredited=0; Activated=0; FreshRegressionExecuted=$false; SourceModified=$false; ProductionPromotion=$false
}
if($Install){
 $name='ENG-JEE-SUNDAY-3D8C6D-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8)
 $dest=Join-Path $root $name
 Assert (!(Test-Path -LiteralPath $dest)) 'Destination already exists'
 New-Item -ItemType Directory -Path $dest -ErrorAction Stop|Out-Null
 foreach($r in $rs){
  $target=Join-Path $dest $r.RelativePath; $parent=Split-Path -Parent $target
  if(!(Test-Path -LiteralPath $parent)){New-Item -ItemType Directory -Path $parent -ErrorAction Stop|Out-Null}
  Copy-Item -LiteralPath (Join-Path $kit $r.RelativePath) -Destination $target -ErrorAction Stop
 }
 Copy-Item -LiteralPath $manifestPath -Destination (Join-Path $dest 'Artifact-Inventory-SHA256.csv') -ErrorAction Stop
 Assert ((Hash (Join-Path $dest 'Artifact-Inventory-SHA256.csv')) -ceq $mh) 'Copied manifest mismatch'
 $null=Manifest $dest
 $receipt.Status='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE'
 $receipt['CheckpointDirectory']=$dest
 $receipt['VerifyOnlyReceiptSHA256']=Hash $VerificationReceipt
 $receiptPath=Join-Path $dest ("PREPVIA-3D8C6D-Receipt-$name.json")
}else{
 $receiptPath=Join-Path $scratch 'Verify-Only-Receipt.json'
}
$receipt|ConvertTo-Json -Depth 8|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - no assessment activation or academic release.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$mh;Originals=251;Drafts=166;NewCapacityCredited=0;HistoricalFailures=2}|Format-List
exit 0
