[CmdletBinding()]
param(
 [string]$PythonExe="$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe",
 [string]$ScratchRoot=[IO.Path]::GetTempPath(),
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
Assert (Test-Path -LiteralPath $PythonExe -PathType Leaf) 'Specify trusted local Python with -PythonExe'
$summaryPath=Join-Path $kit 'Evidence\Verification-Summary.json'; $summaryHash=Hash $summaryPath
$priorHash='BDD9676C9B12B8B7597F40F8F9647516D60E45FCE4CBA6638E015113500BE2E4'
$cp='ENG-JEE-SUNDAY.3D.8C.7J'
if($Install){
 Assert (![string]::IsNullOrWhiteSpace($VerificationReceipt)) 'First verify-only, supply exact printed receipt.'
 $vr=Get-Content -LiteralPath $VerificationReceipt -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($vr.Status -ceq 'VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE' -and $vr.Checkpoint -ceq $cp -and $vr.ManifestSHA256 -ceq $mh -and $vr.PriorAcceptedReceiptSHA256 -ceq $priorHash -and $vr.SummarySHA256 -ceq $summaryHash -and $vr.GenerationExitCode -eq 0) 'Verify-only receipt mismatch'
}
Write-Host '[1/4] Historical provenance recovery kit manifest verified.'
$scratch=Join-Path ([IO.Path]::GetFullPath($ScratchRoot)) ('PREPVIA-3D8C7J-Verify-'+[guid]::NewGuid().ToString('N'))
Assert (!(Test-Path -LiteralPath $scratch)) 'Scratch already exists'
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Evidence'
& $PythonExe (Join-Path $kit 'Build-7J-Provenance.py') --official $root --kit $kit --out $rebuild
$genExit=$LASTEXITCODE; Assert ($genExit -eq 0) "Generation exit $genExit"
Write-Host '[2/4] Ten authorities, prior 7I regeneration, seven official PDFs, 150 historical claims, 11 locator comparisons, two alternate leads, 508 rights records and 473 candidate sources verified.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Evidence/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Reconstructed evidence file count'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(9)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Recomputed evidence mismatch: $($r.RelativePath)"
}
Assert ((Hash $manifestPath) -ceq $mh -and (Hash $summaryPath) -ceq $summaryHash) 'Authority changed'
$null=Manifest $kit; Write-Host '[3/4] Byte-identical evidence regeneration verified.'
$s=Get-Content -LiteralPath $summaryPath -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($s.AcceptedAuthoritiesVerified -eq 10 -and $s.PriorArtifactHashesVerified -eq 187 -and $s.Prior7IEvidenceFilesRegenerated -eq 23 -and $s.OfficialPDFsArchived -eq 7 -and $s.OfficialBookletsArchived -eq 6 -and $s.OfficialFinalKeyPDFsArchived -eq 1 -and $s.OfficialFinalKeySHA256 -ceq '54280C1C2EF1684E444B521E7ECA228C4CC792D7BBCF692CEBCA3DFF53B729F9' -and $s.HistoricalClaimRows -eq 150 -and $s.NEETHistoricalClaims -eq 145 -and $s.JEEHistoricalClaims -eq 5 -and $s.OfficialSourcePursuitRows -eq 13 -and $s.NewItemLocatorComparisons -eq 11 -and $s.RecordedLocatorMismatchesInCheckedVariants -eq 11 -and $s.RelatedAlternateLocatorLeads -eq 2 -and $s.ClaimsWithoutNewItemComparison -eq 139 -and $s.HistoricalWithoutClaimOriginUnknown -eq 101 -and $s.HistoricalClaimAttributionChanged -eq 0 -and $s.VersionOriginRightsRows -eq 508 -and $s.OriginalHistoricalRecords -eq 251 -and $s.CorrectionDraftVersions -eq 166 -and $s.NewOriginalDraftsCarried -eq 91 -and $s.LogicalQuestionSlots -eq 342 -and $s.AssessmentDefinitions -eq 31 -and $s.AllocationRows -eq 862 -and $s.RequestedQuestionCountsPreserved -eq 31 -and $s.HistoricalExceptionRows -eq 51 -and $s.ConditionalConservativeResidualNotUnique -eq 33 -and $s.ExistingRiskLineagesInResidualDefinitions -eq 20 -and $s.MinimumTechnicalShortfallStillOpen -eq 91 -and $s.TrackedCandidateFilesBeforeAndAfter -eq 473 -and $s.TrackedCandidateMismatches -eq 0 -and $s.ApprovalGatesClosed -eq 0 -and $s.HistoricalFailuresResolved -eq 0 -and $s.HistoricalFailuresWaived -eq 0 -and $s.NewCapacityCredited -eq 0 -and $s.AuthenticatedExactPYQ -eq 0 -and $s.RightsClearances -eq 0 -and $s.IndependentTeacherApprovals -eq 0 -and $s.AcademicReleaseApprovals -eq 0 -and !$s.EligibilityAuthorized -and $s.Activated -eq 0 -and !$s.PublisherDigitalSignatureValidated -and $s.ProvisionalSyllabus2026For2027 -and $s.NewDraftsAssignedToJeeSunday -eq 0 -and !$s.FreshJeeEndToEndIsolationTestExecuted -and !$s.FreshRegressionExecuted -and !$s.ComprehensiveRegressionAccepted -and !$s.RuntimeSourceModified -and !$s.ProductionDatabaseModified -and !$s.AssessmentCountChanged -and !$s.ProductionPromotion) 'Acceptance boundary'
$receipt=[ordered]@{
 Checkpoint=$cp; Status='VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE'; ManifestSHA256=$mh; PriorAcceptedReceiptSHA256=$priorHash; SummarySHA256=$summaryHash; GenerationExitCode=$genExit; ManifestFiles=$rs.Count; RegeneratedEvidenceFiles=$expected.Count; VerifiedAt=(Get-Date).ToString('o'); AcceptedAuthorities=10; HistoricalClaimRows=150; OfficialPDFsArchived=7; OfficialBookletsArchived=6; OfficialFinalKeyPDFsArchived=1; NewItemLocatorComparisons=11; RecordedLocatorMismatchesInCheckedVariants=11; RelatedAlternateLocatorLeads=2; ClaimsWithoutNewItemComparison=139; HistoricalWithoutClaimOriginUnknown=101; VersionOriginRightsRows=508; AssessmentDefinitions=31; MinimumTechnicalShortfallStillOpen=91; HistoricalFailures=2; ApprovalGatesClosed=0; NewCapacityCredited=0; AuthenticatedExactPYQ=0; RightsCleared=0; TeacherApprovals=0; AcademicReleaseApproved=0; Activated=0; FreshRegressionExecuted=$false; SourceModified=$false; ProductionPromotion=$false
}
if($Install){
 $name='ENG-JEE-SUNDAY-3D8C7J-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8)
 $dest=Join-Path $root $name; Assert (!(Test-Path -LiteralPath $dest)) 'Destination exists'
 New-Item -ItemType Directory -Path $dest -ErrorAction Stop|Out-Null
 foreach($r in $rs){
  $target=Join-Path $dest $r.RelativePath; $parent=Split-Path -Parent $target
  if(!(Test-Path -LiteralPath $parent)){New-Item -ItemType Directory -Path $parent -ErrorAction Stop|Out-Null}
  Copy-Item -LiteralPath (Join-Path $kit $r.RelativePath) -Destination $target -ErrorAction Stop
 }
 Copy-Item -LiteralPath $manifestPath -Destination (Join-Path $dest 'Artifact-Inventory-SHA256.csv') -ErrorAction Stop
 Assert ((Hash (Join-Path $dest 'Artifact-Inventory-SHA256.csv')) -ceq $mh) 'Copied manifest mismatch'
 $null=Manifest $dest; $receipt.Status='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE'; $receipt['CheckpointDirectory']=$dest; $receipt['VerifyOnlyReceiptSHA256']=Hash $VerificationReceipt
 $receiptPath=Join-Path $dest ("PREPVIA-3D8C7J-Receipt-$name.json")
}else{$receiptPath=Join-Path $scratch 'Verify-Only-Receipt.json'}
$receipt|ConvertTo-Json -Depth 8|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - provenance evidence and unresolved holds only; no rights clearance, capacity credit, eligibility change, activation or academic release.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$mh;HistoricalClaimRows=150;OfficialPDFsArchived=7;NewItemLocatorComparisons=11;RecordedLocatorMismatchesInCheckedVariants=11;RelatedAlternateLocatorLeads=2;ClaimsWithoutNewItemComparison=139;HistoricalWithoutClaimOriginUnknown=101;VersionOriginRightsRows=508;AssessmentDefinitions=31;AuthenticatedExactPYQ=0;RightsClearances=0;MinimumTechnicalShortfallStillOpen=91;HistoricalFailures=2;ApprovalGatesClosed=0;NewCapacityCredited=0}|Format-List
exit 0
