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
$priorHash='DA5362F30B52BB86F822F358E83B3653B0D8BB82AD2B76A9DB90E4126FE0945C'
$cp='ENG-JEE-SUNDAY.3D.8C.7I'
if($Install){
 Assert (![string]::IsNullOrWhiteSpace($VerificationReceipt)) 'First verify-only, supply exact printed receipt.'
 $vr=Get-Content -LiteralPath $VerificationReceipt -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($vr.Status -ceq 'VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE' -and $vr.Checkpoint -ceq $cp -and $vr.ManifestSHA256 -ceq $mh -and $vr.PriorAcceptedReceiptSHA256 -ceq $priorHash -and $vr.SummarySHA256 -ceq $summaryHash -and $vr.GenerationExitCode -eq 0) 'Verify-only receipt mismatch'
}
Write-Host '[1/4] Official source and scope-reconciliation kit manifest verified.'
$scratch=Join-Path ([IO.Path]::GetFullPath($ScratchRoot)) ('PREPVIA-3D8C7I-Verify-'+[guid]::NewGuid().ToString('N'))
Assert (!(Test-Path -LiteralPath $scratch)) 'Scratch already exists'
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Evidence'
& $PythonExe (Join-Path $kit 'Build-7I-Scope.py') --official $root --kit $kit --out $rebuild
$genExit=$LASTEXITCODE; Assert ($genExit -eq 0) "Generation exit $genExit"
Write-Host '[2/4] Nine authorities, prior 7H regeneration, two official source PDFs, 15 matching syllabus pages, 30 scope recommendations and 473 candidate sources verified.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Evidence/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Reconstructed evidence file count'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(9)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Recomputed evidence mismatch: $($r.RelativePath)"
}
Assert ((Hash $manifestPath) -ceq $mh -and (Hash $summaryPath) -ceq $summaryHash) 'Authority changed'
$null=Manifest $kit; Write-Host '[3/4] Byte-identical evidence regeneration verified.'
$s=Get-Content -LiteralPath $summaryPath -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($s.AcceptedAuthoritiesVerified -eq 9 -and $s.PriorArtifactHashesVerified -eq 155 -and $s.Prior7HEvidenceFilesRegenerated -eq 32 -and $s.OfficialSourcesArchived -eq 2 -and $s.NmcPDFSHA256 -ceq '39DBF78828116EBFE5CF7D1063B28DB6B72148156D5364BA7A7381AFEED4D750' -and $s.NtaPDFSHA256 -ceq '8B16375B6143A29743D3392915BBED0F886D3764F2F2D17932FAA0B852A3A089' -and $s.SyllabusPagesNormalizedIdentical -eq 15 -and !$s.Official2027LocatedInCheckedSources -and !$s.Official2027PublicationAbsenceProven -and $s.ProvisionalSyllabus2026For2027 -and !$s.PublisherDigitalSignatureValidated -and $s.ScopeExceptionRowsReconciled -eq 30 -and $s.DistinctScopeExceptionLineages -eq 28 -and $s.SyllabusBoundaryRows -eq 14 -and $s.CrossUnitMappingRows -eq 12 -and $s.ConceptRemapRows -eq 4 -and $s.NonScopeExceptionRowsPreserved -eq 21 -and $s.HistoricalExceptionRows -eq 51 -and $s.AcademicEvidenceRecords -eq 508 -and $s.LogicalQuestionSlots -eq 342 -and $s.CumulativeOriginalDrafts -eq 91 -and $s.AssessmentDefinitions -eq 31 -and $s.AllocationRows -eq 862 -and $s.RequestedQuestionCountsPreserved -eq 31 -and $s.LegacyMappingHolds -eq 9 -and $s.LegacyMappingsChanged -eq 0 -and $s.GrandMissingOfficial2026TopicsConfirmed -eq 2 -and $s.RelatedNeuralLineagesInOtherChapter -eq 3 -and $s.ConditionalConservativeResidualNotUnique -eq 33 -and $s.ExistingRiskLineagesInResidualDefinitions -eq 20 -and $s.MinimumTechnicalShortfallStillOpen -eq 91 -and $s.TrackedCandidateFilesBeforeAndAfter -eq 473 -and $s.TrackedCandidateMismatches -eq 0 -and $s.ApprovalGatesClosed -eq 0 -and $s.NewDraftsAuthored -eq 0 -and $s.HistoricalFailuresResolved -eq 0 -and $s.HistoricalFailuresWaived -eq 0 -and $s.NewCapacityCredited -eq 0 -and $s.AuthenticatedExactPYQ -eq 0 -and $s.RightsClearances -eq 0 -and $s.IndependentTeacherApprovals -eq 0 -and $s.AcademicReleaseApprovals -eq 0 -and !$s.EligibilityAuthorized -and $s.Activated -eq 0 -and !$s.GrandCoverageReserveApproved -and !$s.AdditionalUniqueDraftRequirementDetermined -and $s.NewDraftsAssignedToJeeSunday -eq 0 -and !$s.FreshJeeEndToEndIsolationTestExecuted -and !$s.FreshRegressionExecuted -and !$s.ComprehensiveRegressionAccepted -and !$s.ScopeDecisionAuthorized -and !$s.RuntimeSourceModified -and !$s.ProductionDatabaseModified -and !$s.AssessmentCountChanged -and !$s.ProductionPromotion) 'Acceptance boundary'
$receipt=[ordered]@{
 Checkpoint=$cp; Status='VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE'; ManifestSHA256=$mh; PriorAcceptedReceiptSHA256=$priorHash; SummarySHA256=$summaryHash; GenerationExitCode=$genExit; ManifestFiles=$rs.Count; RegeneratedEvidenceFiles=$expected.Count; VerifiedAt=(Get-Date).ToString('o'); AcceptedAuthorities=9; OfficialSourcesArchived=2; SyllabusPagesNormalizedIdentical=15; Official2027LocatedInCheckedSources=$false; ProvisionalSyllabus2026For2027=$true; ScopeExceptionRowsReconciled=30; DistinctScopeExceptionLineages=28; SyllabusBoundaryRows=14; CrossUnitMappingRows=12; ConceptRemapRows=4; NonScopeExceptionRowsPreserved=21; GrandMissingOfficial2026TopicsConfirmed=2; RelatedNeuralLineagesInOtherChapter=3; AssessmentDefinitions=31; ConditionalResidualNotUnique=33; MinimumTechnicalShortfallStillOpen=91; HistoricalFailures=2; ApprovalGatesClosed=0; NewCapacityCredited=0; RightsCleared=0; TeacherApprovals=0; AcademicReleaseApproved=0; Activated=0; FreshRegressionExecuted=$false; SourceModified=$false; ProductionPromotion=$false
}
if($Install){
 $name='ENG-JEE-SUNDAY-3D8C7I-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8)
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
 $receiptPath=Join-Path $dest ("PREPVIA-3D8C7I-Receipt-$name.json")
}else{$receiptPath=Join-Path $scratch 'Verify-Only-Receipt.json'}
$receipt|ConvertTo-Json -Depth 8|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - verified 2026 source evidence and provisional scope recommendations only; no scope approval, capacity credit, eligibility change, activation or academic release.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$mh;OfficialSourcesArchived=2;SyllabusPagesNormalizedIdentical=15;ScopeExceptionRowsReconciled=30;DistinctScopeExceptionLineages=28;SyllabusBoundaryRows=14;CrossUnitMappingRows=12;ConceptRemapRows=4;GrandMissingOfficial2026TopicsConfirmed=2;RelatedNeuralLineagesInOtherChapter=3;AssessmentDefinitions=31;MinimumTechnicalShortfallStillOpen=91;HistoricalFailures=2;ApprovalGatesClosed=0;NewCapacityCredited=0}|Format-List
exit 0
