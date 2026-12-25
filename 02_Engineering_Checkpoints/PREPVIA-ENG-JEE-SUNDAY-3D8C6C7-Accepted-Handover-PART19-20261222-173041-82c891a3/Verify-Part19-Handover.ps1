[CmdletBinding()]
param([switch]$Archive,[string]$ZipPath,[string]$ExpectedZipSHA256)
$ErrorActionPreference='Stop';Set-StrictMode -Version Latest
$kit=$PSScriptRoot
Add-Type -AssemblyName System.IO.Compression.FileSystem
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
function SafeRelative([string]$n){Assert ($n -notmatch '(^/|(^|/)\.\.?(/|$)|\\|:)' -and ![string]::IsNullOrWhiteSpace($n)) "Unsafe relative path: $n"}
function CheckOuter([string]$folder){
 $mf=Join-Path $folder 'Artifact-Inventory-SHA256.csv'
 $rows=@(Import-Csv -LiteralPath $mf)
 Assert ($rows.Count -eq 86 -and @($rows|Group-Object RelativePath|Where-Object Count -ne 1).Count -eq 0) 'Outer manifest count/duplicate mismatch'
 $actual=@(Get-ChildItem -LiteralPath $folder -Recurse -Force)
 Assert (@($actual|Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint }).Count -eq 0) 'Reparse point in package'
 $files=@($actual|Where-Object {!$_.PSIsContainer})
 Assert ($files.Count -eq $rows.Count+1) 'Unlisted outer files'
 foreach($r in $rows){
  SafeRelative $r.RelativePath
  $f=Join-Path $folder ($r.RelativePath.Replace('/','\'))
  Assert ((Get-Item -LiteralPath $f).Length -eq [long]$r.Bytes -and (HashFile $f) -ceq $r.SHA256) "Outer integrity mismatch $($r.RelativePath)"
 }
 return $rows
}
Write-Host '[1/6] Verify complete accepted handover manifest and owner decision'
$rows=@(CheckOuter $kit)
$acc=Get-Content -LiteralPath (Join-Path $kit 'CTO-Acceptance-Record.json') -Raw|ConvertFrom-Json
Assert ($acc.AcceptedCheckpoint -eq 'ENG-JEE-SUNDAY.3D.8C.6C.7' -and $acc.AcceptedScope -eq 'AI_ASSISTED_ITEM_LEVEL_REVIEW_CHECKPOINT_ONLY' -and $acc.NextCheckpoint -eq 'ENG-JEE-SUNDAY.3D.8C.6D' -and $acc.OwnerVerificationExitCode -eq 0 -and $acc.OwnerInstallationExitCode -eq 0 -and !$acc.ComprehensiveRegressionAccepted -and $acc.Activated -eq 0 -and !$acc.ProductionPromotion) 'Owner decision boundary'
Write-Host '[2/6] Verify byte-identical prior 6A, 3D7C, nested R1 and 403-member source seal'
$zpath=Join-Path $kit 'Prior-Authority\PREPVIA-ENG-JEE-SUNDAY-3D8C6A-Accepted-Handover-20261221-191330-7227637a.zip'
Assert ((HashFile $zpath) -ceq '57E1261E3B01430A875994126DF76963D4375102C5B7CD0506FDCDB2E293B2D1') '6A ZIP hash mismatch'
$z=[IO.Compression.ZipFile]::OpenRead($zpath)
$holds=@('com.example.Phase4AChemistryContentAuditTest::test09_chemistry_assessment_core_integration_audit','com.example.Phase6A5ProductionAISecurityValidationTest::test14_existingAssessmentEngineUntouched')
$cdir='ENG-JEE-SUNDAY-3D8C6A-20261221-190359-a645d326'
$adir='ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'
try{
 $m6a=ZipManifest $z 'RelativePath' 33
 $outer=@((ReadZip $z 'Artifact-Inventory-SHA256.csv')|ConvertFrom-Csv)
 $priorName='PREPVIA-ENG-JEE-SUNDAY-3D7C-Accepted-Handover-20261221.zip'
 Assert ((EntryHash $z $priorName) -ceq '926DDEEAFFAA32456AC144802A02C64EE44605D1A9A2367D0FFEE73F128A37EF') '3D7C ZIP hash'
 $prior=ZipFromEntry $z $priorName
 try{
  $m7c=ZipManifest $prior 'Path' 15
  $r1Name='PREPVIA-ENG-JEE-SUNDAY-3D7C-Controlled-Orchestration-20261221-R1.zip'
  Assert ((EntryHash $prior $r1Name) -ceq 'EF0025254622695839EDFBD2BEE3ADE2AC15DFCD9933485F1C842F757382A6C8') 'R1 ZIP hash'
  $r1=ZipFromEntry $prior $r1Name
  try{
   $mr1=ZipManifest $r1 'Path' 225
   $baseline=@((ReadZip $r1 'Accepted-Source-Expected-Inventory.csv')|ConvertFrom-Csv)
   $deltas=@((ReadZip $r1 'Candidate-Delta-Ledger.csv')|ConvertFrom-Csv)
   Assert ($baseline.Count -eq 403 -and $deltas.Count -eq 84 -and @($deltas|Where-Object RequiredPreimage -eq ABSENT).Count -eq 70) 'Source ledger count'
   $sealName='ENG-RESUME-1S-20261219-223451-807e8d52/PREPVIA-ENG-1R1-Verified-SourceOnly-20261219-223451-807e8d52.zip'
   Assert ((EntryHash $z $sealName) -ceq '5B2DB4C37DB9B71754B65E57F197B3128FB1B619840BF5F3D1829A37CA133C78') 'Source seal hash'
   $seal=ZipFromEntry $z $sealName
   try{
    Assert ($seal.Entries.Count -eq 403) 'Source seal count'
    foreach($r in $baseline){Assert ((EntryHash $seal $r.Path) -eq $r.ExpectedSHA256) "Source seal entry mismatch $($r.Path)"}
   }finally{$seal.Dispose()}
  }finally{$r1.Dispose()}
  $pr=(ReadZip $prior 'Evidence/Receipt-Verification.json')|ConvertFrom-Json
  Assert ($pr.NativePassed -eq 503 -and $pr.HostPassed -eq 444 -and $pr.NoProductionPromotion) 'Accepted engineering receipt mismatch'
 }finally{$prior.Dispose()}
 $expectedMap=@{};foreach($r in $baseline){Assert (!$expectedMap.ContainsKey($r.Path)) 'Duplicate source baseline';$expectedMap[$r.Path]=$r.ExpectedSHA256}
 Assert (@($deltas|Group-Object Path|Where-Object Count -ne 1).Count -eq 0) 'Duplicate delta'
 foreach($r in $deltas){if($r.RequiredPreimage -eq 'ABSENT'){Assert (!$expectedMap.ContainsKey($r.Path)) 'Delta addition exists'}else{Assert ($expectedMap.ContainsKey($r.Path) -and $expectedMap[$r.Path] -eq $r.RequiredPreimage) 'Delta preimage mismatch'};$expectedMap[$r.Path]=$r.CandidateSHA256}
 $tracked=@((ReadZip $z "$adir/Candidate-Tracked-SHA256.csv")|ConvertFrom-Csv)
 Assert ($tracked.Count -eq 473 -and $expectedMap.Count -eq 473 -and @($tracked|Group-Object Path|Where-Object Count -ne 1).Count -eq 0) 'Tracked snapshot count'
 foreach($r in $tracked){Assert ($expectedMap.ContainsKey($r.Path) -and $expectedMap[$r.Path] -eq $r.SHA256) 'Tracked snapshot mismatch'}
 $fixtures=@($outer|Where-Object RelativePath -match '/Synthetic-Fixture-Copies/Synthetic-V\d+\.db$')
 Assert ($fixtures.Count -eq 5) 'Five synthetic fixtures absent'
 $reg='ENG-JEE-SUNDAY-3D8C2-20261221-181157-796f0646'
 $rr=@((ReadZip $z "$reg/Comprehensive-Verified-Test-Results.csv")|ConvertFrom-Csv)
 $testExpected=@((ReadZip $z "$adir/Expected-Comprehensive-Test-IDs.csv")|ConvertFrom-Csv)
 Assert ($rr.Count -eq 1602 -and $testExpected.Count -eq 1602 -and @($rr|Where-Object Outcome -eq PASS).Count -eq 1600 -and @($rr|Group-Object Class,Test|Where-Object Count -ne 1).Count -eq 0) 'Historical regression count'
 $actualHolds=@($rr|Where-Object Outcome -ne PASS|ForEach-Object {"$($_.Class)::$($_.Test)"}|Sort-Object)
 Assert (($actualHolds -join '|') -ceq (($holds|Sort-Object)-join '|')) 'Historical failure IDs changed'
 Assert ((@($rr|ForEach-Object {"$($_.Class)::$($_.Test)"}|Sort-Object)-join '|') -ceq (@($testExpected|ForEach-Object {"$($_.Class)::$($_.Test)"}|Sort-Object)-join '|')) 'Historical test inventory differs'
 $corpName="$cdir/Exact-251-Question-Academic-Review-Corpus.json"
 Assert ((EntryHash $z $corpName) -ceq '35C22E4A9A75343AF057E5E7145588BDECF5A741C07343DCFE93E9819212340E') 'Original corpus SHA mismatch'
 Assert ((EntryHash $z "$cdir/PREPVIA-ENG-JEE-SUNDAY-3D8C6A-Receipt-20261221-190359-a645d326.json") -ceq '8AD3DA4285BFBD4F12A355E01D013403D62FBEBF5BA4FF7A7D53F4B85730BA79') '6A receipt mismatch'
 $all=@((ReadZip $z $corpName)|ConvertFrom-Json)
 $ledger=@((ReadZip $z "$cdir/Academic-Review-Control-Ledger.csv")|ConvertFrom-Csv)
 $scope=@((ReadZip $z 'ENG-JEE-SUNDAY-3D8C5-20261221-185326-c68329b5/Refined-Assessment-Recovery.csv')|ConvertFrom-Csv)
 Assert ($scope.Count -eq 31 -and ($scope|Measure-Object MinimumTechnicalShortfall -Sum).Sum -eq 91) 'Assessment recovery authority mismatch'
}finally{$z.Dispose()}
Write-Host 'PASS: 33 / 15 / 225 nested manifest rows; 403 source members; 473 source snapshot; five fixtures; 1600/1602 historical results (not rerun)'
Write-Host '[3/6] Verify eight immutable accepted checkpoint receipts and manifests'
$chain=Import-Csv -LiteralPath (Join-Path $kit 'Accepted-Review-Authority-Chain.csv')
$pinned=@('42001ECD53A7C511E230D1343B9A5315FAB366B8783CF367828C763A145E40F9','A61AD29306BBA6ECD6E0BEB0EE8154C42487B78BE5CA07D899366E7366785042','2834E1127CDF7F16737DE0A49D5CB8C5EFF2D03F316E750603E09506AE5C4E28','E8688CFD2ADCE8D7ABB35FCD0AC6F1A76046B3384D08B6D8DD6F7D589AB5D05D','9F11E27BB0FCD4CA3B804DCD655011EE780BAF652BEA38CEA64F4EF4E7D34DFF','D12D058FA26BB0DD97727257E806E8C61731BC4592532458EFAB888C33020606','4B127489C4E433D63F682D82AAF859E1264C5BD40FF506A11238DB0A4C48DFD6','6AA511FA03F620020147D4D43024C2E334013CF1F0B301A3730DE0EBB96A3F0B')
$cnt=@(56,29,25,24,28,27,28,34);$n=@(24,5,7,7,7,10,12,13);$rev=@(26,19,15,16,14,10,10,17);$rep=@(6,5,3,1,7,7,6,4)
Assert ($chain.Count -eq 8 -and @($chain.Directory|Sort-Object -Unique).Count -eq 8) 'Checkpoint chain mismatch'
$reviews=@();$drafts=@();$reviewFiles=0
for($i=0;$i -lt 8;$i++){
 $c=$chain[$i];SafeRelative $c.Directory;SafeRelative $c.Receipt
 $d=Join-Path $kit ('Review-Checkpoints\'+$c.Directory)
 $rec=Join-Path $d $c.Receipt
 Assert ((HashFile $rec) -ceq $pinned[$i] -and $c.ReceiptSHA256 -ceq $pinned[$i]) 'Receipt hash mismatch'
 $r=Get-Content -LiteralPath $rec -Raw|ConvertFrom-Json
 if($i -eq 0){Assert ($r.Checkpoint -eq 'ENG-JEE-SUNDAY.3D.8C.6B') '6B checkpoint mismatch'}else{Assert ($r.Checkpoint -eq "ENG-JEE-SUNDAY.3D.8C.6C.$i" -and $r.PriorAcceptedReceiptSHA256 -ceq $pinned[$i-1]) 'Prior receipt chain mismatch'}
 Assert ($r.ReviewRecords -eq $cnt[$i] -and $r.NoContentChange -eq $n[$i] -and $r.RevisionDrafts -eq $rev[$i] -and $r.ReplacementDrafts -eq $rep[$i] -and $r.RightsCleared -eq 0 -and $r.IndependentTeacherApprovals -eq 0 -and $r.AcademicReleaseApprovals -eq 0 -and $r.Activated -eq 0 -and !$r.SourceModified -and !$r.CandidateContentModified -and !$r.GradleExecuted -and !$r.APKBuilt -and !$r.DeviceWrites -and !$r.ProductionPromotion -and !$r.ComprehensiveRegressionAccepted) 'Receipt release boundary'
 $mf=Join-Path $d 'Artifact-Inventory-SHA256.csv'
 Assert ((HashFile $mf) -ceq $r.ArtifactManifestSHA256 -and $c.ManifestSHA256 -ceq $r.ArtifactManifestSHA256) 'Review manifest hash'
 $m=Import-Csv -LiteralPath $mf
 Assert ($m.Count -eq $(if($i -eq 0){7}else{8}) -and @($m.Path|Sort-Object -Unique).Count -eq $m.Count -and @(Get-ChildItem -LiteralPath $d -File -Force).Count -eq $m.Count+2 -and @(Get-ChildItem -LiteralPath $d -Directory -Force).Count -eq 0) 'Review manifest membership'
 foreach($row in $m){Assert ($row.Path -match '^[A-Za-z0-9._-]+$') 'Unsafe review manifest path';$f=Join-Path $d $row.Path;Assert ((Get-Item -LiteralPath $f).Length -eq [long]$row.Bytes -and (HashFile $f) -ceq $row.SHA256) 'Review manifest hash mismatch'}
 $reviewFiles+=$m.Count+2
 $rp=@(Get-ChildItem -LiteralPath $d -Filter '*Item-Level-Review.json');$dp=@(Get-ChildItem -LiteralPath $d -Filter '*Proposed-Drafts.json');$cp=@(Get-ChildItem -LiteralPath $d -Filter '*Review-Register.csv');$pp=@(Get-ChildItem -LiteralPath $d -Filter '*Provenance-and-Rights.csv')
 Assert ($rp.Count -eq 1 -and $dp.Count -eq 1 -and $cp.Count -eq 1 -and $pp.Count -eq 1) 'Review files missing'
 $items=@(ReadArray $rp[0].FullName);$ds=@(ReadArray $dp[0].FullName);$cv=@(Import-Csv -LiteralPath $cp[0].FullName);$pv=@(Import-Csv -LiteralPath $pp[0].FullName)
 Assert ($items.Count -eq $cnt[$i] -and $ds.Count -eq ($rev[$i]+$rep[$i]) -and $cv.Count -eq $items.Count -and $pv.Count -eq $items.Count) 'Review register scope'
 Assert ((@($items.QuestionID|Sort-Object)-join '|') -ceq (@($cv.QuestionID|Sort-Object)-join '|') -and (@($items.QuestionID|Sort-Object)-join '|') -ceq (@($pv.QuestionID|Sort-Object)-join '|')) 'Review CSV/JSON ID mismatch'
 $reviews+=@($items);$drafts+=@($ds)
}
Assert ($reviewFiles -eq 79 -and $acc.OwnerReceiptSHA256 -ceq $pinned[7]) 'Review aggregate count'
Write-Host '[4/6] Recompute exact 251 original and 166 proposed fingerprints; verify academic holds'
Assert ($all.Count -eq 251 -and $reviews.Count -eq 251 -and $ledger.Count -eq 251 -and $drafts.Count -eq 166 -and @($reviews.QuestionID|Sort-Object -Unique).Count -eq 251 -and @($drafts.OriginalQuestionID|Sort-Object -Unique).Count -eq 166 -and @($drafts.QuestionID|Sort-Object -Unique).Count -eq 166) 'Corpus union count or duplicate'
Assert ((@($all.QuestionID|Sort-Object)-join '|') -ceq (@($reviews.QuestionID|Sort-Object)-join '|') -and (@($all.QuestionID|Sort-Object)-join '|') -ceq (@($ledger.QuestionID|Sort-Object)-join '|')) 'Original corpus exact ID union mismatch'
Assert (@($all|Where-Object HistoricalArchive -eq 'PREPVIA-NEET-Biology-Expert-Review.html').Count -eq 195) 'Subject split mismatch'
Assert (@($reviews|Where-Object RecordedPYQClaim).Count -eq 150 -and @($all|Where-Object HistoricalAttribution).Count -eq 150) 'Historical claims count mismatch'
$counts=@{NO_CONTENT_CHANGE=0;REVISION_DRAFT=0;REPLACEMENT_DRAFT=0}
foreach($q in $all){
 $r=@($reviews|Where-Object QuestionID -ceq $q.QuestionID)[0]
 $l=@($ledger|Where-Object QuestionID -ceq $q.QuestionID)[0]
 $original=Fingerprint $q
 Assert ($original -ceq $q.RuntimeFingerprintSHA256 -and $original -ceq $r.OriginalRuntimeFingerprintSHA256 -and $original -ceq $l.RuntimeFingerprintSHA256 -and $q.HistoricalReviewSHA256 -ceq $r.OriginalHistoricalReviewSHA256 -and $q.HistoricalReviewSHA256 -ceq $l.HistoricalReviewSHA256) "Original fingerprint mismatch: $($q.QuestionID)"
 $embed=[pscustomobject]@{QuestionID=$r.QuestionID;ConceptID=$r.ConceptID;QuestionType=$q.QuestionType;Prompt=$r.OriginalPrompt;Options=$r.OriginalOptions;Explanation=$r.OriginalExplanation}
 Assert ((Fingerprint $embed) -ceq $original -and $r.RecordedPYQClaim -eq $q.HistoricalAttribution -and $r.RightsClearance -eq 'PENDING' -and !$r.IndependentTeacherApproval -and !$r.PublicationAuthorized -and !$r.Activated) 'Original evidence or hold mismatch'
 $mode=switch($r.ReviewDisposition){'REVISE_DRAFT'{'REVISION_DRAFT'}'REPLACE_DRAFT'{'REPLACEMENT_DRAFT'}default{$r.ReviewDisposition}}
 Assert ($counts.ContainsKey($mode)) 'Unrecognized disposition';$counts[$mode]++
 $d=@($drafts|Where-Object OriginalQuestionID -ceq $q.QuestionID)
 if($mode -eq 'NO_CONTENT_CHANGE'){Assert ($d.Count -eq 0 -and $null -eq $r.Draft) 'Unexpected no-change draft'}
 else{
  Assert ($d.Count -eq 1) 'Missing or duplicate proposed draft';$d=$d[0]
  $p=Fingerprint $d
  Assert ($p -cne $original -and $p -ceq $d.ProposedFingerprintSHA256 -and $p -ceq $r.ProposedFingerprintSHA256 -and $d.OriginalRuntimeFingerprintSHA256 -ceq $original -and (Fingerprint $r.Draft) -ceq $p) "Proposed fingerprint mismatch: $($q.QuestionID)"
  Assert (@($d.Options).Count -eq 4 -and @($d.Options|Where-Object Correct).Count -eq 1 -and $r.ProposedKey -ceq @($d.Options|Where-Object Correct)[0].Label -and !$d.PublicationAuthorized -and !$d.Activated -and $d.RightsClearance -eq 'PENDING_ORIGIN_AND_RIGHTS_REVIEW' -and $d.AttributionStatus -eq 'NOT_A_VERIFIED_PYQ') 'Draft options or release hold'
  if($mode -eq 'REVISION_DRAFT'){Assert ($d.QuestionID -ceq $q.QuestionID) 'Revision ID changed'}else{Assert ($d.QuestionID -notin $all.QuestionID) 'Replacement collides with corpus'}
 }
}
Assert ($counts.NO_CONTENT_CHANGE -eq 85 -and $counts.REVISION_DRAFT -eq 127 -and $counts.REPLACEMENT_DRAFT -eq 39) 'Cumulative dispositions mismatch'
Write-Host 'PASS: 251/251 original and 166/166 proposed fingerprints matched; 56 Chemistry + 195 Biology; holds intact'
Write-Host '[5/6] Prepare accepted-handover verification result (not a new academic review)'
$result=[ordered]@{Status='ACCEPTED_HANDOVER_VERIFIED';AcceptedCheckpoint='ENG-JEE-SUNDAY.3D.8C.6C.7';NextCheckpoint='ENG-JEE-SUNDAY.3D.8C.6D';NextChat='PREPVIA – Part 19';OuterManifestRows=$rows.Count;ReviewCheckpointFiles=$reviewFiles;ReviewCheckpoints=8;Prior6AManifestRows=$m6a;Prior3D7CManifestRows=$m7c;NestedR1ManifestRows=$mr1;SourceSealMembers=403;ArchivedTrackedSourceSnapshot=473;Deltas=84;SyntheticFixtures=5;NativeTargeted=503;HostAccepted=444;ComprehensivePassed=1600;ComprehensiveExpected=1602;ComprehensiveRegressionAccepted=$false;HistoricalFailureIDs=$holds;FreshRegressionExecuted=$false;BiologyReviewed=195;ChemistryReviewed=56;OriginalFingerprintsVerified=251;ProposedFingerprintsVerified=166;NoContentChange=85;RevisionDrafts=127;ReplacementDrafts=39;RecordedPYQClaims=150;NoRecordedPYQClaim=101;MinimumTechnicalShortfall=91;NewCapacityCredited=0;RightsCleared=0;IndependentTeacherApprovals=0;AcademicReleaseApprovals=0;Activated=0;LiveCandidateRehashed=$false;SourceModified=$false;DeviceWrites=$false;ProductionPromotion=$false;OwnerReceiptSHA256=$pinned[7];ManifestSHA256=(HashFile (Join-Path $kit 'Artifact-Inventory-SHA256.csv'));VerifiedAt=[DateTimeOffset]::Now.ToString('o')}
Write-Host '[6/6] Verify-only or fresh archive-only owner checkpoint'
if($Archive){
 Assert (![string]::IsNullOrWhiteSpace($ZipPath) -and $ExpectedZipSHA256 -match '^[0-9A-Fa-f]{64}$') 'Archive requires ZIP and expected SHA256'
 Assert ((HashFile $ZipPath) -eq $ExpectedZipSHA256) 'Archive ZIP hash mismatch'
 # Verify delivered ZIP contains exactly the independently verified extracted package.
 $za=[IO.Compression.ZipFile]::OpenRead((Get-Item -LiteralPath $ZipPath).FullName)
 try{
  Assert ((ZipManifest $za 'RelativePath' $rows.Count) -eq $rows.Count) 'Delivered ZIP membership'
  Assert ((EntryHash $za 'Artifact-Inventory-SHA256.csv') -ceq $result.ManifestSHA256) 'Delivered ZIP manifest differs'
 }finally{$za.Dispose()}
 $root='D:\PREPVIA\02_Engineering_Checkpoints'
 Assert (Test-Path -LiteralPath $root -PathType Container) 'Official checkpoint root absent'
 $dest=Join-Path $root ('PREPVIA-Part19-Accepted-Handover-'+(Get-Date -Format yyyyMMdd-HHmmss)+'-'+[guid]::NewGuid().ToString('N').Substring(0,8))
 Assert (!(Test-Path -LiteralPath $dest)) 'Archive destination already exists'
 New-Item -ItemType Directory -Path $dest|Out-Null
 $target=Join-Path $dest ([IO.Path]::GetFileName($ZipPath));Copy-Item -LiteralPath $ZipPath -Destination $target
 Assert ((HashFile $target) -eq $ExpectedZipSHA256) 'Archived ZIP copy hash mismatch'
 $result.ArchivePath=$dest;$result.ZIP=$target;$result.ZIPSHA256=(HashFile $target)
 $receipt=Join-Path $dest 'PREPVIA-Part19-Accepted-Handover-Verification.json';$result.ReceiptPath=$receipt
 [IO.File]::WriteAllText($receipt,($result|ConvertTo-Json -Depth 12),[Text.UTF8Encoding]::new($false))
 Write-Host "OWNER ARCHIVE RECEIPT: $receipt";Write-Host "RECEIPT SHA256: $(HashFile $receipt)"
}else{Write-Host 'VERIFY-ONLY: no writes to D:\PREPVIA'}
$result|ConvertTo-Json -Depth 12