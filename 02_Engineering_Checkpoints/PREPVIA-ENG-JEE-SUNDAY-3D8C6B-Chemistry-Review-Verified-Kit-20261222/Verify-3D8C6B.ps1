[CmdletBinding()]
param([switch]$Install)
$ErrorActionPreference='Stop'
Set-StrictMode -Version 2
$root='D:\PREPVIA\02_Engineering_Checkpoints'
$h=Join-Path $root 'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'
$zipPath=Join-Path $root 'PREPVIA-ENG-JEE-SUNDAY-3D8C6A-Accepted-Handover-20261221-191330-7227637a.zip'
$kit=$PSScriptRoot
$checks=[ordered]@{}
function Assert([bool]$ok,[string]$message){if(!$ok){throw $message}}
function HashFile([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function HashStream($s){try{(Get-FileHash -InputStream $s -Algorithm SHA256).Hash}finally{$s.Dispose()}}
function FindEntry($z,[string]$n){
 $normalized=$n.Replace('\','/')
 $matches=@($z.Entries | Where-Object {$_.FullName.Replace('\','/') -ceq $normalized})
 Assert ($matches.Count -eq 1) "Missing or duplicate normalized archive entry: $n"
 return $matches[0]
}
function ReadZip($z,[string]$n){$e=(FindEntry $z $n);Assert ($null -ne $e) "Missing archive entry: $n";$r=[IO.StreamReader]::new($e.Open());try{$r.ReadToEnd()}finally{$r.Dispose()}}
function EntryHash($z,[string]$n){$e=(FindEntry $z $n);Assert ($null -ne $e) "Missing archive entry: $n";HashStream ($e.Open())}
function ZipManifest($z,[string]$column,[int]$expectedRows){
 $rows=@((ReadZip $z 'Artifact-Inventory-SHA256.csv')|ConvertFrom-Csv)
 Assert ($rows.Count -eq $expectedRows) "ZIP manifest count mismatch: expected $expectedRows, actual $($rows.Count)"
 Assert (@($z.Entries|Where-Object {$_.Name}).Count -eq ($expectedRows+1)) 'ZIP member count mismatch'
 Assert (@($rows|Group-Object $column|Where-Object Count -ne 1).Count -eq 0) 'Duplicate manifest paths'
 foreach($row in $rows){
  $n=[string]$row.$column
  Assert ($n -notmatch '(^/|(^|/)\.\.(/|$)|\\|:)') "Unsafe entry $n"
  $e=(FindEntry $z $n);Assert ($null -ne $e) "Missing $n"
  Assert ($e.Length -eq [int64]$row.Bytes) "Length mismatch $n"
  Assert ((EntryHash $z $n) -eq $row.SHA256) "Hash mismatch $n"
 }
 return $rows.Count
}
function ZipFromEntry($z,[string]$n){
 $e=(FindEntry $z $n); Assert ($null -ne $e) "Missing $n"
 $m=[IO.MemoryStream]::new();$s=$e.Open();try{$s.CopyTo($m)}finally{$s.Dispose()};$m.Position=0
 [IO.Compression.ZipArchive]::new($m,[IO.Compression.ZipArchiveMode]::Read,$false)
}
function ReadArray([string]$path){
 $x=Get-Content -Raw -Encoding UTF8 -LiteralPath $path|ConvertFrom-Json
 foreach($v in $x){$v}
}
function Fingerprint($q){
 $m=[IO.MemoryStream]::new()
 try{
  function Integer([int]$n){$b=[BitConverter]::GetBytes($n);if([BitConverter]::IsLittleEndian){[Array]::Reverse($b)};$m.Write($b,0,$b.Length)}
  function Field([string]$s){$b=[Text.Encoding]::UTF8.GetBytes($s);Integer $b.Length;$m.Write($b,0,$b.Length)}
  Field 'PREPVIA-RECOVERY-QUESTION-FINGERPRINT-V1';Field $q.QuestionID;Field $q.ConceptID;Field $q.QuestionType;Field $q.Prompt;Field $q.Explanation
  $opts=@($q.Options|Sort-Object Label);Integer $opts.Count
  foreach($o in $opts){Field $o.Label;Field $o.Text;$m.WriteByte([byte]$(if($o.Correct){1}else{0}))}
  $sha=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($sha.ComputeHash($m.ToArray()))).Replace('-','').ToLowerInvariant()}finally{$sha.Dispose()}
 }finally{$m.Dispose()}
}
function VerifyKit([string]$dir){
 $manifest=@(Import-Csv -LiteralPath (Join-Path $dir 'Artifact-Inventory-SHA256.csv'))
 Assert ($manifest.Count -eq 7) 'Review kit manifest expected 7 files'
 $required=@('Academic-Review-Report.md','Reference-Index.md','Verify-3D8C6B.ps1','Chemistry-56-Item-Level-Review.json','Chemistry-56-Review-Register.csv','Chemistry-32-Proposed-Drafts.json','Chemistry-56-Provenance-and-Rights.csv')
 Assert ((@($manifest.Path|Sort-Object)-join '|') -ceq (@($required|Sort-Object)-join '|')) 'Unexpected kit manifest paths'
 foreach($r in $manifest){
  Assert ($r.Path -match '^[A-Za-z0-9._-]+$') 'Unsafe kit member'
  $p=Join-Path $dir $r.Path
  Assert ((Get-Item -LiteralPath $p).Length -eq [int64]$r.Bytes) "Kit file size mismatch $($r.Path)"
  Assert ((HashFile $p) -eq $r.SHA256) "Kit file hash mismatch $($r.Path)"
 }
 Assert (@($manifest|Group-Object Path|Where-Object Count -ne 1).Count -eq 0) 'Duplicate kit manifest entries'
 $manifest
}
Write-Host '[1/6] Verify immutable handover ZIP, complete manifests and local authorities'
Add-Type -AssemblyName System.IO.Compression.FileSystem
Assert ((HashFile $zipPath) -eq '57E1261E3B01430A875994126DF76963D4375102C5B7CD0506FDCDB2E293B2D1') '3D8C6A outer ZIP hash mismatch'
$z=[IO.Compression.ZipFile]::OpenRead($zipPath)
try{
 $checks.HandoverManifestRows=ZipManifest $z 'RelativePath' 33
 $outer=@((ReadZip $z 'Artifact-Inventory-SHA256.csv')|ConvertFrom-Csv)
 foreach($r in $outer){
  $f=Join-Path $h ($r.RelativePath.Replace('/','\'))
  Assert ((HashFile $f) -eq $r.SHA256) "Local accepted handover file differs: $($r.RelativePath)"
 }
 $priorName='PREPVIA-ENG-JEE-SUNDAY-3D7C-Accepted-Handover-20261221.zip'
 Assert ((EntryHash $z $priorName) -eq '926DDEEAFFAA32456AC144802A02C64EE44605D1A9A2367D0FFEE73F128A37EF') 'Prior handover hash'
 $prior=ZipFromEntry $z $priorName
 try{
  $checks.PriorManifestRows=ZipManifest $prior 'Path' 15
  $r1Name='PREPVIA-ENG-JEE-SUNDAY-3D7C-Controlled-Orchestration-20261221-R1.zip'
  Assert ((EntryHash $prior $r1Name) -eq 'EF0025254622695839EDFBD2BEE3ADE2AC15DFCD9933485F1C842F757382A6C8') 'R1 nested hash'
  $r1=ZipFromEntry $prior $r1Name
  try{
   $checks.R1ManifestRows=ZipManifest $r1 'Path' 225
   $baseline=@((ReadZip $r1 'Accepted-Source-Expected-Inventory.csv')|ConvertFrom-Csv)
   $deltas=@((ReadZip $r1 'Candidate-Delta-Ledger.csv')|ConvertFrom-Csv)
   Assert ($baseline.Count -eq 403 -and $deltas.Count -eq 84) 'Baseline/delta count'
   Assert (@($deltas|Where-Object {$_.RequiredPreimage -match '^[0-9a-f]{64}$'}).Count -eq 14) 'Delta replacement count'
   Assert (@($deltas|Group-Object Path|Where-Object Count -ne 1).Count -eq 0) 'Duplicate delta'
   $sealName='ENG-RESUME-1S-20261219-223451-807e8d52/PREPVIA-ENG-1R1-Verified-SourceOnly-20261219-223451-807e8d52.zip'
   Assert ((EntryHash $z $sealName) -eq '5B2DB4C37DB9B71754B65E57F197B3128FB1B619840BF5F3D1829A37CA133C78') 'Source seal hash mismatch'
   $seal=ZipFromEntry $z $sealName
   try{Assert ($seal.Entries.Count -eq 403) 'Source seal member count';foreach($r in $baseline){Assert ((EntryHash $seal $r.Path) -eq $r.ExpectedSHA256) "Source seal entry mismatch $($r.Path)"};$checks.SourceSealMembers=403}finally{$seal.Dispose()}
   $checks.Deltas=84
  }finally{$r1.Dispose()}
  $priorReceipt=ReadZip $prior 'Evidence/Receipt-Verification.json'|ConvertFrom-Json
  Assert ($priorReceipt.NativePassed -eq 503 -and $priorReceipt.HostPassed -eq 444 -and $priorReceipt.NoProductionPromotion) 'Prior receipt scope mismatch'
 }finally{$prior.Dispose()}
}finally{$z.Dispose()}
Write-Host 'PASS: outer, prior, R1 and 403 seal members; no accepted reruns'
Write-Host '[2/6] Verify candidate source hashes, synthetic fixtures and historical regression holds'
$a=Join-Path $h 'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'
$tracked=@(Import-Csv -LiteralPath (Join-Path $a 'Candidate-Tracked-SHA256.csv'))
$candidate=Join-Path $root 'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014\Candidate'
Assert ($tracked.Count -eq 473) 'Tracked source count'
foreach($r in $tracked){Assert ((HashFile (Join-Path $candidate ($r.Path.Replace('/','\')))) -eq $r.SHA256) "Candidate source mismatch $($r.Path)"}
$expectedMap=@{}
foreach($r in $baseline){Assert (!$expectedMap.ContainsKey($r.Path)) 'Duplicate baseline path';$expectedMap[$r.Path]=$r.ExpectedSHA256}
foreach($r in $deltas){
 if($r.RequiredPreimage -eq 'ABSENT'){Assert (!$expectedMap.ContainsKey($r.Path)) "New delta already existed $($r.Path)"}
 else {Assert ($expectedMap.ContainsKey($r.Path) -and $expectedMap[$r.Path] -eq $r.RequiredPreimage) "Delta preimage mismatch $($r.Path)"}
 $expectedMap[$r.Path]=$r.CandidateSHA256
}
Assert ($expectedMap.Count -eq 473 -and @($tracked|Group-Object Path|Where-Object Count -ne 1).Count -eq 0) 'Tracked candidate ledger size or duplicates'
foreach($r in $tracked){Assert ($expectedMap.ContainsKey($r.Path) -and $expectedMap[$r.Path] -eq $r.SHA256) "Candidate ledger mismatch $($r.Path)"}
$checks.TrackedSources=473
$fixtures=@(Get-ChildItem -LiteralPath (Join-Path $a 'Synthetic-Fixture-Copies') -File -Filter 'Synthetic-V*.db')
Assert ($fixtures.Count -eq 5) 'Synthetic fixture count mismatch'
foreach($f in $fixtures){$row=@($outer|Where-Object {$_.RelativePath -like "*/Synthetic-Fixture-Copies/$($f.Name)"});Assert ($row.Count -eq 1 -and (HashFile $f.FullName) -eq $row[0].SHA256) "Fixture mismatch $($f.Name)"}
$checks.SyntheticFixtures=5
$reg=Join-Path $h 'ENG-JEE-SUNDAY-3D8C2-20261221-181157-796f0646'
$rr=@(Import-Csv -LiteralPath (Join-Path $reg 'Comprehensive-Verified-Test-Results.csv'))
Assert ($rr.Count -eq 1602 -and @($rr|Where-Object Outcome -eq PASS).Count -eq 1600) 'Comprehensive results count'
$actual=@($rr|Where-Object Outcome -ne PASS|ForEach-Object {"$($_.Class)::$($_.Test)"}|Sort-Object)
$holds=@('com.example.Phase4AChemistryContentAuditTest::test09_chemistry_assessment_core_integration_audit','com.example.Phase6A5ProductionAISecurityValidationTest::test14_existingAssessmentEngineUntouched')
Assert ((@($actual)-join '|') -eq (@($holds|Sort-Object)-join '|')) 'Historical failure set mismatch'
Assert (@($rr|Group-Object Class,Test|Where-Object Count -ne 1).Count -eq 0) 'Duplicate test IDs'
$testExpected=@(Import-Csv -LiteralPath (Join-Path $a 'Expected-Comprehensive-Test-IDs.csv'))
Assert ($testExpected.Count -eq 1602) 'Expected comprehensive inventory count mismatch'
$expectedIDs=@($testExpected|ForEach-Object {"$($_.Class)::$($_.Test)"}|Sort-Object)
$resultIDs=@($rr|ForEach-Object {"$($_.Class)::$($_.Test)"}|Sort-Object)
Assert (($expectedIDs -join '|') -ceq ($resultIDs -join '|')) 'Exact comprehensive ID set mismatch'
$checks.HistoricalComprehensiveIDs=1602
Write-Host 'PASS: 473 tracked sources, five synthetic DBs, exact two unresolved historical holds'
Write-Host '[3/6] Verify academic authorities and exact review IDs'
$cdir=Join-Path $h 'ENG-JEE-SUNDAY-3D8C6A-20261221-190359-a645d326'
$cf=Join-Path $cdir 'Exact-251-Question-Academic-Review-Corpus.json'
$lf=Join-Path $cdir 'Academic-Review-Control-Ledger.csv'
Assert ((HashFile $cf) -eq '35C22E4A9A75343AF057E5E7145588BDECF5A741C07343DCFE93E9819212340E') 'Corpus hash'
Assert ((HashFile $lf) -eq '4E6A674C5460ACF6CAC42E8B6BAF9098828C36615769E3F0D7336C1FD7EAA8C7') 'Ledger hash'
Assert ((HashFile (Join-Path $cdir 'Option-A-Recovery-Decision.json')) -eq 'F8CE9E49F0702CF708B3DFDB9690B12E1CC90209883C3A2101BD46B6E187F771') 'Option A hash'
$sch='D:\PREPVIA\04_Scholar_Review\PREPVIA-Complete-NEET-JEE-Expert-Review-20261218'
Assert ((HashFile (Join-Path $sch 'PREPVIA-NEET-Chemistry-Expert-Review.html')) -eq '86A5A33B69F04F18524FAF81C505487F4BE8683BEF0641002EDBBC4BA161A384') 'Historical Chemistry archive hash'
Assert ((HashFile (Join-Path $sch 'PREPVIA-NEET-Biology-Expert-Review.html')) -eq '887439C7DD032403FAF03DDC1F15B2F9B1C96DD840D5CCA5034B5F0EED9AAE56') 'Historical Biology archive hash'
$all=@(ReadArray $cf);$chem=@($all|Where-Object HistoricalArchive -eq 'PREPVIA-NEET-Chemistry-Expert-Review.html')
Assert ($all.Count -eq 251 -and $chem.Count -eq 56) 'Corpus count'
$ledger=@(Import-Csv -LiteralPath $lf)
Assert ($ledger.Count -eq 251) 'Ledger count'
$assmtRows=@(Import-Csv -LiteralPath (Join-Path $h 'ENG-JEE-SUNDAY-3D8C5-20261221-185326-c68329b5\Scope-Adjusted-Question-Candidates.tsv') -Delimiter ([char]9))
Assert ($assmtRows.Count -eq 771) 'Scope-adjusted candidate row count'
$manifest=@(VerifyKit $kit)
$rev=@(ReadArray (Join-Path $kit 'Chemistry-56-Item-Level-Review.json'))
$draft=@(ReadArray (Join-Path $kit 'Chemistry-32-Proposed-Drafts.json'))
$csv=@(Import-Csv -LiteralPath (Join-Path $kit 'Chemistry-56-Review-Register.csv'))
$prov=@(Import-Csv -LiteralPath (Join-Path $kit 'Chemistry-56-Provenance-and-Rights.csv'))
Assert ($rev.Count -eq 56 -and $csv.Count -eq 56 -and $prov.Count -eq 56 -and $draft.Count -eq 32) 'Review register size'
foreach($set in @($rev,$csv,$prov)){Assert (@($set|Group-Object QuestionID|Where-Object Count -ne 1).Count -eq 0) 'Duplicate review ID'}
Assert (@($draft|Group-Object OriginalQuestionID|Where-Object Count -ne 1).Count -eq 0) 'Duplicate draft ID'
Write-Host '[4/6] Recompute original and proposed runtime-domain fingerprints; reconcile CSV/JSON'
foreach($q in $chem){
 $r=@($rev|Where-Object QuestionID -eq $q.QuestionID);$c=@($csv|Where-Object QuestionID -eq $q.QuestionID);$p=@($prov|Where-Object QuestionID -eq $q.QuestionID);$l=@($ledger|Where-Object QuestionID -eq $q.QuestionID)
 Assert ($r.Count -eq 1 -and $c.Count -eq 1 -and $p.Count -eq 1 -and $l.Count -eq 1) "Missing or duplicate record $($q.QuestionID)"
 $r=$r[0];$c=$c[0];$p=$p[0];$l=$l[0]
 $fp=Fingerprint $q
 Assert ($fp -eq $q.RuntimeFingerprintSHA256 -and $fp -eq $l.RuntimeFingerprintSHA256 -and $fp -eq $r.OriginalRuntimeFingerprintSHA256 -and $fp -eq $c.OriginalRuntimeFingerprintSHA256) "Original fingerprint mismatch $($q.QuestionID)"
 Assert ($q.HistoricalReviewSHA256 -eq $r.OriginalHistoricalReviewSHA256 -and $q.HistoricalReviewSHA256 -eq $l.HistoricalReviewSHA256 -and $q.HistoricalReviewSHA256 -eq $c.OriginalHistoricalReviewSHA256) "Historical hash mismatch"
 Assert ($r.OriginalPrompt -ceq $q.Prompt -and $r.OriginalExplanation -ceq $q.Explanation -and $r.OriginalKey -eq (@($q.Options|Where-Object Correct)[0].Label)) 'Original text or key differs'
 $orig=[pscustomobject]@{QuestionID=$r.QuestionID;ConceptID=$r.ConceptID;QuestionType=$q.QuestionType;Prompt=$r.OriginalPrompt;Explanation=$r.OriginalExplanation;Options=$r.OriginalOptions}
 Assert ((Fingerprint $orig) -eq $fp -and $r.OriginalDifficulty -ceq $q.Difficulty -and $r.SourceLocation -ceq $q.SourceLocation -and $r.ChapterID -eq $q.ChapterID -and $r.ConceptID -eq $q.ConceptID) 'Original content/metadata differs'
 Assert ($c.ChapterID -eq $q.ChapterID -and $c.ConceptID -eq $q.ConceptID -and $c.OriginalKey -eq $r.OriginalKey -and $c.ProposedKey -eq $r.ProposedKey) 'Review CSV keys or anchors differ'
 $aa=@($assmtRows|Where-Object QuestionID -eq $q.QuestionID)
 Assert ($aa.Count -gt 0 -and @($aa|Where-Object {$_.ContentFingerprintSHA256 -ne $fp -or $_.ChapterID -ne $q.ChapterID -or $_.ConceptID -ne $q.ConceptID}).Count -eq 0) 'Scope-adjusted row anchor mismatch'
 $ids=@($aa|Select-Object -ExpandProperty AssessmentID -Unique|Sort-Object)
 Assert (($ids -join '; ') -ceq (@($r.AssessmentIDs|Sort-Object) -join '; ') -and ($ids -join '; ') -ceq $c.AffectedAssessments) 'Assessment mapping differs'
 $claim=($q.AttributionClaims|ForEach-Object {"$($_.Field): $($_.Value)"}) -join '; '
 Assert (($claim -ceq $c.RecordedAttribution) -and ($claim -ceq $p.RecordedAttribution) -and ((ConvertTo-Json -InputObject $r.AttributionClaims -Compress -Depth 10) -ceq (ConvertTo-Json -InputObject $q.AttributionClaims -Compress -Depth 10))) 'Attribution claims differ'
 Assert ($c.RecordedPYQClaim -eq [string]$q.HistoricalAttribution -and $p.RecordedPYQClaim -eq [string]$q.HistoricalAttribution) 'Claim flag mismatch'
 Assert ($r.ProvenanceEvidence -ceq $c.ProvenanceEvidence -and $r.ProvenanceEvidence -ceq $p.ProvenanceEvidence -and $r.ProvenanceReference -ceq $c.ProvenanceReference -and $r.ProvenanceReference -ceq $p.ProvenanceReference) 'Provenance evidence differs'
 Assert ($c.RightsClearance -eq 'PENDING' -and $c.IndependentTeacherApproval -eq 'False' -and $c.PublicationAuthorized -eq 'False' -and $c.Activated -eq 'False') 'CSV release gate mismatch'
 foreach($field in 'IndependentSolution','DistractorAssessment','ExplanationFinding','NEET2026UnitAndScope','DifficultyAssessment','RevisionRationale'){Assert (![string]::IsNullOrWhiteSpace($r.$field) -and $r.$field -ceq $c.$field) "Missing or mismatched analysis $field"}
 Assert ($r.RecordedPYQClaim -eq $q.HistoricalAttribution -and $r.ProvenanceDisposition -eq $c.ProvenanceDisposition -and $r.ProvenanceDisposition -eq $p.ProvenanceDisposition) 'Provenance mismatch'
 Assert ($r.RightsClearance -eq 'PENDING' -and $p.RightsClearance -eq 'PENDING' -and !$r.PublicationAuthorized -and !$r.Activated -and !$r.IndependentTeacherApproval) 'Release or rights state violation'
 Assert ($r.ReviewDisposition -eq $c.ReviewDisposition -and $r.ProposedFingerprintSHA256 -eq $c.ProposedFingerprintSHA256) 'CSV/JSON disposition mismatch'
 $ds=@($draft|Where-Object OriginalQuestionID -eq $q.QuestionID)
 if($r.ReviewDisposition -eq 'NO_CONTENT_CHANGE'){
  Assert ($ds.Count -eq 0 -and $null -eq $r.Draft -and $r.ProposedFingerprintSHA256 -eq $fp) 'No-change record has draft or changed hash'
 }else{
  Assert ($ds.Count -eq 1 -and $null -ne $r.Draft) 'Missing proposed draft'
  $v=$ds[0];$new=Fingerprint $v
  Assert ($new -ne $fp -and $new -eq $v.ProposedFingerprintSHA256 -and $new -eq (Fingerprint $r.Draft) -and $new -eq $r.ProposedFingerprintSHA256) 'Proposed fingerprint mismatch'
  Assert ($v.OriginalRuntimeFingerprintSHA256 -eq $fp -and $v.ConceptID -eq $q.ConceptID -and $v.ChapterID -eq $q.ChapterID) 'Draft anchor mismatch'
  Assert (@($v.Options).Count -eq 4 -and @($v.Options|Where-Object Correct).Count -eq 1 -and @($v.Options|Group-Object Label|Where-Object Count -ne 1).Count -eq 0 -and @($v.Options|Group-Object Text|Where-Object Count -ne 1).Count -eq 0) 'Draft key/options invalid'
  Assert ((@($v.Options|Where-Object Correct)[0].Label) -eq $r.ProposedKey -and $v.QuestionID -eq $c.ProposedQuestionID) 'Draft answer/ID mismatch'
  Assert (!$v.Activated -and !$v.PublicationAuthorized -and $v.AttributionStatus -eq 'NOT_A_VERIFIED_PYQ' -and $v.RightsClearance -eq 'PENDING_ORIGIN_AND_RIGHTS_REVIEW' -and $v.DraftKind -eq $r.ReviewDisposition -and $v.Difficulty -ceq $r.Draft.Difficulty) 'Draft release/provenance state violation'
  if($r.ReviewDisposition -eq 'REPLACE_DRAFT'){Assert ($v.QuestionID -ne $q.QuestionID) 'Replacement reuses original ID'}else{Assert ($v.QuestionID -eq $q.QuestionID) 'Revision identity mismatch'}
 }
}
foreach($s in @(@('NO_CONTENT_CHANGE',24),@('REVISE_DRAFT',26),@('REPLACE_DRAFT',6))){Assert (@($rev|Where-Object ReviewDisposition -eq $s[0]).Count -eq $s[1]) 'Review disposition count mismatch'}
Assert (@($rev|Where-Object RecordedPYQClaim).Count -eq 36 -and @($rev|Where-Object {-not $_.RecordedPYQClaim}).Count -eq 20) 'Provenance count'
Assert (@($rev|Where-Object ProvenanceDisposition -eq 'RECORDED_REFERENCE_CONTRADICTED').Count -eq 3) 'Contradicted claim count'
Assert (@($rev|Where-Object ProvenanceDisposition -eq 'RECORDED_REFERENCE_UNVERIFIED_PAPER_LOCATED').Count -eq 5) 'Paper located count'
Assert (@($rev|Where-Object ProvenanceDisposition -eq 'RECORDED_REFERENCE_UNVERIFIED').Count -eq 28) 'Unverified claim count'
$checks.OriginalFingerprints=56;$checks.ProposedDraftFingerprints=32;$checks.ReviewRecords=56;$checks.ProvenanceRecords=56
Write-Host 'PASS: all 56 exact records and 32 changed draft fingerprints'
Write-Host '[5/6] Preserve all historical holds and calculate checkpoint status'
$receipt=[ordered]@{
 Checkpoint='ENG-JEE-SUNDAY.3D.8C.6B';Status='REVIEW_COMPLETE_VERIFIED_PENDING_CTO_ACCEPTANCE';PriorAccepted='ENG-JEE-SUNDAY.3D.8C.6A';OwnerDecision='OPTION_A';ReviewRecords=56;NoContentChange=24;RevisionDrafts=26;ReplacementDrafts=6;RecordedPYQClaims=36;ContradictedReferenceClaims=3;PaperLocatedButNotMatched=5;OtherUnverifiedPYQClaims=28;NoRecordedPYQClaim=20;RightsCleared=0;IndependentTeacherApprovals=0;AcademicReleaseApprovals=0;Activated=0;CandidateContentModified=$false;SourceModified=$false;GradleExecuted=$false;APKBuilt=$false;DeviceWrites=$false;ProductionPromotion=$false;ComprehensivePassed=1600;ComprehensiveExpected=1602;HistoricalFailureIDs=$holds;NewRegressionFailures=0;ComprehensiveRegressionAccepted=$false;TechnicalMinimumShortfallBeforeReview=91;NewCapacityCredited=0;SyllabusBasis='OFFICIAL_NEET_2026_PROVISIONAL_FOR_2027';TrackedSources=473;NativeTargeted=503;HostAccepted=444;Deltas=84;BiologyRemaining=195;Checks=$checks;ArtifactManifestSHA256=(HashFile (Join-Path $kit 'Artifact-Inventory-SHA256.csv'));ReviewRegisterSHA256=(HashFile (Join-Path $kit 'Chemistry-56-Review-Register.csv'));DraftSHA256=(HashFile (Join-Path $kit 'Chemistry-32-Proposed-Drafts.json'));VerifiedAt=[DateTimeOffset]::Now.ToString('o')
}
Write-Host '[6/6] Verify-only mode or create fresh owner checkpoint (no overwrite)'
if($Install){
 # Owner-only execution: write outside the sandbox only when running in own PowerShell.
 $dest=Join-Path $root ('ENG-JEE-SUNDAY-3D8C6B-'+(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+[guid]::NewGuid().ToString('N').Substring(0,8))
 Assert (!(Test-Path -LiteralPath $dest)) 'Destination already exists'
 New-Item -ItemType Directory -Path $dest -ErrorAction Stop|Out-Null
 foreach($r in $manifest){Copy-Item -LiteralPath (Join-Path $kit $r.Path) -Destination (Join-Path $dest $r.Path) -ErrorAction Stop}
 Copy-Item -LiteralPath (Join-Path $kit 'Artifact-Inventory-SHA256.csv') -Destination (Join-Path $dest 'Artifact-Inventory-SHA256.csv')
 $null=VerifyKit $dest
 $null=VerifyKit $kit
 Assert ((HashFile $zipPath) -eq '57E1261E3B01430A875994126DF76963D4375102C5B7CD0506FDCDB2E293B2D1') 'Handover changed during install'
 $receipt.CheckpointPath=$dest
 $receipt.ReceiptPath=Join-Path $dest ('PREPVIA-ENG-JEE-SUNDAY-3D8C6B-Review-Receipt-'+(Split-Path $dest -Leaf)+'.json')
 $receipt|ConvertTo-Json -Depth 10|Set-Content -LiteralPath $receipt.ReceiptPath -Encoding UTF8
 Write-Host "OWNER RECEIPT: $($receipt.ReceiptPath)"
 Write-Host "RECEIPT SHA256: $(HashFile $receipt.ReceiptPath)"
}else{Write-Host 'VERIFY-ONLY: no writes to D:\PREPVIA'}
$receipt|ConvertTo-Json -Depth 10

