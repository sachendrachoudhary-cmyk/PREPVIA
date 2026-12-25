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
$priorHash='BE9F2021A8374AC56FDC60364ED79A1D5686709825A8C25919DC30350CD18251'
$cp='ENG-JEE-SUNDAY.3D.8C.7P'
if($Install){
 Assert (![string]::IsNullOrWhiteSpace($VerificationReceipt)) 'First verify-only, supply exact printed receipt.'
 $vr=Get-Content -LiteralPath $VerificationReceipt -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($vr.Status -ceq 'VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE' -and $vr.Checkpoint -ceq $cp -and $vr.ManifestSHA256 -ceq $mh -and $vr.PriorAcceptedReceiptSHA256 -ceq $priorHash -and $vr.SummarySHA256 -ceq $summaryHash -and $vr.GenerationExitCode -eq 0) 'Verify-only receipt mismatch'
}
Write-Host '[1/4] Reviewer decision readiness kit manifest verified.'
$scratch=Join-Path ([IO.Path]::GetFullPath($ScratchRoot)) ('PREPVIA-3D8C7P-Verify-'+[guid]::NewGuid().ToString('N'))
Assert (!(Test-Path -LiteralPath $scratch)) 'Scratch already exists'
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Evidence'
& $PythonExe (Join-Path $kit 'Build-7P-ReviewerReadiness.py') --official $root --kit $kit --out $rebuild
$genExit=$LASTEXITCODE; Assert ($genExit -eq 0) "Generation exit $genExit"
Write-Host '[2/4] Sixteen authorities, 350 prior artifact hashes, 18 prior 7O files regenerated, 508 version packets, 342 lineages, all 31 assessment plans and 473 candidate sources verified.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Evidence/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Reconstructed evidence file count'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(9)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Recomputed evidence mismatch: $($r.RelativePath)"
}
Assert ((Hash $manifestPath) -ceq $mh -and (Hash $summaryPath) -ceq $summaryHash) 'Authority changed'
$null=Manifest $kit; Write-Host '[3/4] Byte-identical evidence regeneration verified.'
$s=Get-Content -LiteralPath $summaryPath -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($s.OwnerVerificationRequired -and $s.PriorAuthorityChainCountExpectedOnOwnerVerification -eq 16 -and $s.PriorArtifactCountExpectedOnOwnerVerification -eq 350 -and $s.Prior7OEvidenceFilesRequiredForOwnerRegeneration -eq 18 -and $s.DirectInputArtifactHashesVerified -eq 115 -and $s.VersionReviewerPackets -eq 508 -and $s.BlindAcademicWorksheets -eq 508 -and $s.ControlledKeyReferences -eq 508 -and $s.BlankFingerprintDecisionIntakes -eq 508 -and $s.BlankVersionDecisionSections -eq 2032 -and $s.LineageDecisionPackets -eq 342 -and $s.ExceptionReviewPackets -eq 51 -and $s.ScopeRecommendationsLinked -eq 30 -and $s.ObjectivePairReviewPackets -eq 8 -and $s.SameConceptClusterReviewPackets -eq 31 -and $s.DiversityReviewPackets -eq 39 -and $s.AssessmentExecutionPlans -eq 31 -and $s.AssessmentPriorityCounts.P1 -eq 11 -and $s.AssessmentPriorityCounts.P2 -eq 14 -and $s.AssessmentPriorityCounts.P3 -eq 6 -and $s.AssessmentPlanTechnicalDeficitDefinitions -eq 10 -and $s.AssessmentPlanConditionalResidualDefinitions -eq 16 -and $s.LegacyMappingHolds -eq 9 -and $s.SpecialModeHolds -eq 4 -and $s.GrandCoverageHolds -eq 2 -and $s.ConditionalResidualExistingRiskLineages -eq 20 -and $s.GateExecutionPlans -eq 9 -and $s.GatePrerequisiteEdges -eq 11 -and $s.ReviewerAssignmentsMade -eq 0 -and $s.DecisionFormsPopulated -eq 0 -and $s.IndependentSemanticReviewsPerformed -eq 0 -and $s.NewExternalSourcesArchived -eq 0 -and $s.NewItemComparisonsPerformed -eq 0 -and !$s.PublisherDigitalSignatureValidated -and !$s.SemanticComparisonsIndependentlyReperformed -and $s.HistoricalUnclaimedOriginRows -eq 101 -and $s.VersionRightsLabelRows -eq 508 -and $s.LogicalLineageQueueRows -eq 342 -and $s.AssessmentDefinitions -eq 31 -and $s.AllocationRows -eq 862 -and $s.RequestedQuestionCountsPreserved -eq 31 -and $s.PYQSprintRequested -eq 20 -and $s.PYQSprintExactApproved -eq 0 -and $s.CurrentVersionsWithLabelWithheld -eq 508 -and $s.ActualOriginDeterminationsGranted -eq 0 -and $s.HistoricalClaimAttributionChanged -eq 0 -and $s.HistoricalExceptionRows -eq 51 -and $s.MinimumTechnicalShortfallStillOpen -eq 91 -and !$s.AdditionalUniqueDraftRequirementDetermined -and $s.NewDraftsAuthored -eq 0 -and $s.NewCapacityCredited -eq 0 -and $s.AuthenticatedExactPYQ -eq 0 -and $s.RightsClearances -eq 0 -and $s.IndependentTeacherApprovals -eq 0 -and $s.AcademicReleaseApprovals -eq 0 -and $s.ApprovalGatesClosed -eq 0 -and $s.ApprovalGatesCarried -eq 9 -and !$s.EligibilityAuthorized -and $s.Activated -eq 0 -and $s.TrackedCandidateFilesBeforeAndAfter -eq 473 -and $s.TrackedCandidateMismatches -eq 0 -and $s.NewDraftsAssignedToJeeSunday -eq 0 -and !$s.FreshJeeEndToEndIsolationTestExecuted -and $s.ProvisionalSyllabus2026For2027 -and $s.TargetedNativeAccepted -eq 503 -and $s.HostAccepted -eq 444 -and $s.ComprehensivePassed -eq 1600 -and $s.ComprehensiveExpected -eq 1602 -and @($s.HistoricalFailureIDs).Count -eq 2 -and $s.HistoricalFailuresResolved -eq 0 -and $s.HistoricalFailuresWaived -eq 0 -and !$s.FreshRegressionExecuted -and !$s.ComprehensiveRegressionAccepted -and !$s.RuntimeSourceModified -and !$s.ProductionDatabaseModified -and !$s.AssessmentCountChanged -and !$s.ProductionPromotion) 'Acceptance boundary'
$receipt=[ordered]@{
 Checkpoint=$cp; Status='VERIFIED_ONLY_PENDING_CTO_ACCEPTANCE'; ManifestSHA256=$mh; PriorAcceptedReceiptSHA256=$priorHash; SummarySHA256=$summaryHash; GenerationExitCode=$genExit; ManifestFiles=$rs.Count; RegeneratedEvidenceFiles=$expected.Count; VerifiedAt=(Get-Date).ToString('o'); AcceptedAuthorities=16; PriorArtifactHashesVerified=350; Prior7OEvidenceFilesRegenerated=18; VersionReviewerPackets=508; BlindAcademicWorksheets=508; ControlledKeyReferences=508; BlankFingerprintDecisionIntakes=508; BlankVersionDecisionSections=2032; LineageDecisionPackets=342; ExceptionReviewPackets=51; DiversityReviewPackets=39; AssessmentDefinitions=31; GateExecutionPlans=9; DecisionFormsPopulated=0; ReviewerAssignmentsMade=0; ActualOriginDeterminationsGranted=0; MinimumTechnicalShortfallStillOpen=91; HistoricalFailures=2; ApprovalGatesClosed=0; NewCapacityCredited=0; AuthenticatedExactPYQ=0; RightsCleared=0; TeacherApprovals=0; AcademicReleaseApproved=0; Activated=0; FreshRegressionExecuted=$false; SourceModified=$false; ProductionPromotion=$false
}
if($Install){
 $name='ENG-JEE-SUNDAY-3D8C7P-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8)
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
 $receiptPath=Join-Path $dest ("PREPVIA-3D8C7P-Receipt-$name.json")
}else{$receiptPath=Join-Path $scratch 'Verify-Only-Receipt.json'}
$receipt|ConvertTo-Json -Depth 8|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - reviewer decision readiness and planning only; no origin decision, rights clearance, label, capacity credit, eligibility change, activation or academic release.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$mh;VersionReviewerPackets=508;BlindAcademicWorksheets=508;ControlledKeyReferences=508;BlankFingerprintDecisionIntakes=508;BlankVersionDecisionSections=2032;LineageDecisionPackets=342;ExceptionReviewPackets=51;DiversityReviewPackets=39;AssessmentDefinitions=31;GateExecutionPlans=9;DecisionFormsPopulated=0;ReviewerAssignmentsMade=0;AuthenticatedExactPYQ=0;RightsClearances=0;MinimumTechnicalShortfallStillOpen=91;HistoricalFailures=2;ApprovalGatesClosed=0;NewCapacityCredited=0}|Format-List
exit 0

