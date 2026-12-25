[CmdletBinding()]
param(
 [string]$PythonExe="$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe",
 [switch]$Install,
 [string]$VerificationReceipt
)
$ErrorActionPreference='Stop'; Set-StrictMode -Version Latest
$root='D:\PREPVIA\02_Engineering_Checkpoints'; $kit=$PSScriptRoot
function Assert([bool]$ok,[string]$message){if(!$ok){throw $message}}
function Hash([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function Manifest([string]$folder){
 $manifest=Join-Path $folder 'Artifact-Inventory-SHA256.csv'; $rs=@(Import-Csv -LiteralPath $manifest)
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
$manifestPath=Join-Path $kit 'Artifact-Inventory-SHA256.csv'; $mh=Hash $manifestPath; $rs=@(Manifest $kit)
Assert (Test-Path -LiteralPath $PythonExe -PathType Leaf) 'Specify trusted local Python 3.9+ via -PythonExe'
$summaryPath=Join-Path $kit 'Evidence\Verification-Summary.json'; $summaryHash=Hash $summaryPath
$priorHash='931AE0AC013328632BCF89036C97441848F0244231486DFC00310510F26168DA'
if($Install){
 Assert (![string]::IsNullOrWhiteSpace($VerificationReceipt)) 'First run verify-only, supply the exact printed receipt.'
 $vr=Get-Content -LiteralPath $VerificationReceipt -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($vr.Status -ceq 'VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE' -and $vr.Checkpoint -ceq 'ENG-JEE-SUNDAY.3D.8C.7G' -and $vr.ManifestSHA256 -ceq $mh -and $vr.PriorAcceptedReceiptSHA256 -ceq $priorHash -and $vr.SummarySHA256 -ceq $summaryHash -and $vr.GenerationExitCode -eq 0) 'Prior verify-only receipt mismatch'
}
Write-Host '[1/4] Reconciliation kit manifest verified.'
$scratch=Join-Path ([IO.Path]::GetTempPath()) ('PREPVIA-3D8C7G-Verify-'+[guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Evidence'
& $PythonExe (Join-Path $kit 'Verify-Reconciliation-7G.py') --official $root --kit $kit --out $rebuild
$genExit=$LASTEXITCODE; Assert ($genExit -eq 0) "Generation exit $genExit"
Write-Host '[2/4] Seven accepted authorities, 508 evidence versions, 342 logical lineages, 91 new originals, all 31 static definitions, 862 allocation records and 473 tracked sources verified.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Evidence/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Reconstructed evidence file count'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(9)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Recomputed evidence mismatch: $($r.RelativePath)"
}
Assert ((Hash $manifestPath) -ceq $mh -and (Hash $summaryPath) -ceq $summaryHash) 'Authority changed'
$null=Manifest $kit; Write-Host '[3/4] Byte-identical evidence regeneration verified.'
$s=Get-Content -LiteralPath $summaryPath -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($s.AcademicEvidenceRecords -eq 508 -and $s.UniqueEvidenceFingerprints -eq 508 -and $s.LogicalQuestionSlotsForPlanningOnly -eq 342 -and $s.CumulativeOriginalDrafts -eq 91 -and $s.AssessmentDefinitions -eq 31 -and $s.StaticRequestedQuestionCountsMatched -eq 31 -and $s.AllocationRows -eq 862 -and $s.BaselineDraftSlotsNotYetAuthored -eq 0 -and $s.ConditionalBaselineShortfallNotApproved -eq 0 -and $s.ConditionalConservativeResidualNotUniqueNotApproved -eq 33 -and $s.IndependentTeacherApprovals -eq 0 -and $s.AcademicReleaseApprovals -eq 0 -and $s.NewDraftsAssignedToJeeSunday -eq 0 -and !$s.JeeSundayFreshEndToEndIsolationTestExecuted -and $s.NewCapacityCredited -eq 0 -and $s.MinimumTechnicalShortfallStillOpen -eq 91 -and $s.Activated -eq 0 -and $s.RightsClearances -eq 0 -and $s.ReleaseEligibleCount -eq 0 -and !$s.ComprehensiveRegressionAccepted -and !$s.RuntimeSourceModified -and !$s.AssessmentCountChanged -and !$s.ProductionDatabaseModified -and !$s.ProductionPromotion) 'Acceptance boundary'
$receipt=[ordered]@{
 Checkpoint='ENG-JEE-SUNDAY.3D.8C.7G'; Status='VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE'; ManifestSHA256=$mh; PriorAcceptedReceiptSHA256=$priorHash; SummarySHA256=$summaryHash; GenerationExitCode=$genExit; ManifestFiles=$rs.Count; RegeneratedEvidenceFiles=$expected.Count; VerifiedAt=(Get-Date).ToString('o'); AcademicEvidenceRecords=508; LogicalQuestionSlots=342; CumulativeOriginalDrafts=91; AssessmentDefinitions=31; AllocationRows=862; ConditionalConservativeResidualNotUnique=33; MinimumTechnicalShortfallStillOpen=91; NewCapacityCredited=0; AdditionalOriginalDraftsNotYetAuthored=0; RightsCleared=0; TeacherApprovals=0; AcademicReleaseApproved=0; Activated=0; FreshRegressionExecuted=$false; SourceModified=$false; ProductionPromotion=$false
}
if($Install){
 $name='ENG-JEE-SUNDAY-3D8C7G-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8)
 $dest=Join-Path $root $name; Assert (!(Test-Path -LiteralPath $dest)) 'Destination already exists'
 New-Item -ItemType Directory -Path $dest -ErrorAction Stop|Out-Null
 foreach($r in $rs){
  $target=Join-Path $dest $r.RelativePath; $parent=Split-Path -Parent $target
  if(!(Test-Path -LiteralPath $parent)){New-Item -ItemType Directory -Path $parent -ErrorAction Stop|Out-Null}
  Copy-Item -LiteralPath (Join-Path $kit $r.RelativePath) -Destination $target -ErrorAction Stop
 }
 Copy-Item -LiteralPath $manifestPath -Destination (Join-Path $dest 'Artifact-Inventory-SHA256.csv') -ErrorAction Stop
 Assert ((Hash (Join-Path $dest 'Artifact-Inventory-SHA256.csv')) -ceq $mh) 'Copied manifest mismatch'
 $null=Manifest $dest; $receipt.Status='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE'; $receipt['CheckpointDirectory']=$dest; $receipt['VerifyOnlyReceiptSHA256']=Hash $VerificationReceipt
 $receiptPath=Join-Path $dest ("PREPVIA-3D8C7G-Receipt-$name.json")
}else{$receiptPath=Join-Path $scratch 'Verify-Only-Receipt.json'}
$receipt|ConvertTo-Json -Depth 8|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - conditional reconciliation only, no capacity credit, eligibility change, activation or academic release.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$mh;AcademicEvidenceRecords=508;LogicalQuestionSlots=342;CumulativeOriginalDrafts=91;AssessmentDefinitions=31;AllocationRows=862;BaselineDraftSlotsNotYetAuthored=0;ConditionalConservativeResidualNotUnique=33;NewCapacityCredited=0;MinimumTechnicalShortfallStillOpen=91;HistoricalFailures=2}|Format-List
exit 0

