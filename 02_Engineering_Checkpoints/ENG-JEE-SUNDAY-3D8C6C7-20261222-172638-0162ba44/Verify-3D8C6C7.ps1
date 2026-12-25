[CmdletBinding()]
param([switch]$Install)
Set-StrictMode -Version Latest
$ErrorActionPreference='Stop'
$root='D:\PREPVIA\02_Engineering_Checkpoints'
$kit=$PSScriptRoot
$chapterIDs=@('chap_plant_king','chap_plant_phys','chap_repro_health','chap_sexual_repro_plants','chap_struct_org_animals')
function Assert([bool]$ok,[string]$message){if(!$ok){throw $message}}
function Hash([string]$path){(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash}
function ReadJson([string]$path){Get-Content -LiteralPath $path -Raw | ConvertFrom-Json}
function Fingerprint($q){
 $m=[IO.MemoryStream]::new()
 try{
  function Integer([int]$n){$b=[BitConverter]::GetBytes($n);if([BitConverter]::IsLittleEndian){[Array]::Reverse($b)};$m.Write($b,0,$b.Length)}
  function Field([string]$s){$b=[Text.Encoding]::UTF8.GetBytes($s);Integer $b.Length;$m.Write($b,0,$b.Length)}
  Field 'PREPVIA-RECOVERY-QUESTION-FINGERPRINT-V1';Field $q.QuestionID;Field $q.ConceptID;Field $q.QuestionType;Field $q.Prompt;Field $q.Explanation
  $opts=@($q.Options|Sort-Object Label);Integer $opts.Count
  foreach($o in $opts){Field $o.Label;Field $o.Text;$m.WriteByte([byte]$(if($o.Correct){1}else{0}))}
  $sha=[Security.Cryptography.SHA256]::Create()
  try{([BitConverter]::ToString($sha.ComputeHash($m.ToArray()))).Replace('-','').ToLowerInvariant()}finally{$sha.Dispose()}
 }finally{$m.Dispose()}
}
function VerifyManifest([string]$folder,[string]$manifestName,[string[]]$expectedNames){
 $ms=Import-Csv -LiteralPath (Join-Path $folder $manifestName)
 Assert (@($ms).Count -eq $expectedNames.Count) 'Manifest count mismatch'
 Assert (@($ms.Path|Sort-Object -Unique).Count -eq $expectedNames.Count) 'Manifest duplicate'
 Assert (@(Compare-Object ($expectedNames|Sort-Object) ($ms.Path|Sort-Object) -CaseSensitive).Count -eq 0) 'Manifest name mismatch'
 foreach($r in $ms){
  Assert ($r.Path -notmatch '[/\\:]' -and $r.Path -notin @('.','..')) 'Non-leaf manifest path'
  $p=Join-Path $folder $r.Path
  $f=Get-Item -LiteralPath $p
  Assert (!$f.PSIsContainer -and !($f.Attributes -band [IO.FileAttributes]::ReparsePoint)) "Invalid file $p"
  Assert ($f.Length -eq [long]$r.Bytes -and (Hash $p) -ceq $r.SHA256) "Manifest hash mismatch $p"
 }
 return $ms
}
Write-Host '[1/6] Verify previous accepted authority and immutable inputs'
$h=Join-Path $root 'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'
$cd=Join-Path $h 'ENG-JEE-SUNDAY-3D8C6A-20261221-190359-a645d326'
$corp=Join-Path $cd 'Exact-251-Question-Academic-Review-Corpus.json'
$ledgerPath=Join-Path $cd 'Academic-Review-Control-Ledger.csv'
$optionPath=Join-Path $cd 'Option-A-Recovery-Decision.json'
$scopePath=Join-Path $h 'ENG-JEE-SUNDAY-3D8C5-20261221-185326-c68329b5\Scope-Adjusted-Question-Candidates.tsv'
$acceptedA=Join-Path $cd 'PREPVIA-ENG-JEE-SUNDAY-3D8C6A-Receipt-20261221-190359-a645d326.json'
$auth=@(
 @($corp,'35C22E4A9A75343AF057E5E7145588BDECF5A741C07343DCFE93E9819212340E'),
 @($ledgerPath,'4E6A674C5460ACF6CAC42E8B6BAF9098828C36615769E3F0D7336C1FD7EAA8C7'),
 @($optionPath,'F8CE9E49F0702CF708B3DFDB9690B12E1CC90209883C3A2101BD46B6E187F771'),
 @($scopePath,'4F2A12276F3BBD79A3B04725832A124CD316D187148EA760E36532CC0046A816'),
 @($acceptedA,'8AD3DA4285BFBD4F12A355E01D013403D62FBEBF5BA4FF7A7D53F4B85730BA79')
)
foreach($a in $auth){Assert ((Hash $a[0]) -ceq $a[1]) "Authority changed: $($a[0])"}
$bpath=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6B-20261222-112803-4b879169'
$breceipt=Join-Path $bpath 'PREPVIA-ENG-JEE-SUNDAY-3D8C6B-Review-Receipt-ENG-JEE-SUNDAY-3D8C6B-20261222-112803-4b879169.json'
Assert ((Hash $breceipt) -ceq '42001ECD53A7C511E230D1343B9A5315FAB366B8783CF367828C763A145E40F9') '6B receipt changed'
$b=ReadJson $breceipt
$bm='Artifact-Inventory-SHA256.csv'
Assert ((Hash (Join-Path $bpath $bm)) -ceq $b.ArtifactManifestSHA256) '6B artifact manifest changed'
$bNames=@('Academic-Review-Report.md','Chemistry-32-Proposed-Drafts.json','Chemistry-56-Item-Level-Review.json','Chemistry-56-Provenance-and-Rights.csv','Chemistry-56-Review-Register.csv','Reference-Index.md','Verify-3D8C6B.ps1')
$bRows=@(VerifyManifest $bpath $bm $bNames)
Assert ($b.ReviewRecords -eq 56 -and $b.NativeTargeted -eq 503 -and $b.HostAccepted -eq 444 -and $b.TrackedSources -eq 473 -and $b.Deltas -eq 84) '6B baseline mismatch'
$holds=@('com.example.Phase4AChemistryContentAuditTest::test09_chemistry_assessment_core_integration_audit','com.example.Phase6A5ProductionAISecurityValidationTest::test14_existingAssessmentEngineUntouched')
Assert ($b.ComprehensivePassed -eq 1600 -and $b.ComprehensiveExpected -eq 1602 -and !$b.ComprehensiveRegressionAccepted -and $b.NewRegressionFailures -eq 0) 'Historical regression status changed'
Assert (@(Compare-Object ($holds|Sort-Object) ($b.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) 'Historical hold IDs changed'
$opt=ReadJson $optionPath
Assert ($opt.OwnerDecision -eq 'OPTION_A' -and $opt.MinimumTechnicalShortfall -eq 91 -and $opt.PreserveRequestedQuestionCounts -and !$opt.AssessmentActivationAuthorized -and !$opt.ProductionPromotionAuthorized) 'Option A contract mismatch'
$p1=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6C1-20261222-115859-671d80aa'
$r1path=Join-Path $p1 'PREPVIA-ENG-JEE-SUNDAY-3D8C6C1-Review-Receipt-20261222-115859-671d80aa.json'
Assert ((Hash $r1path) -ceq 'A61AD29306BBA6ECD6E0BEB0EE8154C42487B78BE5CA07D899366E7366785042') '6C1 immutable receipt changed'
$r1=ReadJson $r1path
$m1=Join-Path $p1 'Artifact-Inventory-SHA256.csv'
Assert ((Hash $m1) -ceq $r1.ArtifactManifestSHA256 -and $r1.ArtifactManifestSHA256 -ceq '8C3ADAAE6FE755D839D1E85DD6F0DAFEB12C227D0C5DD37766C8E087E43451FA') '6C1 manifest changed'
$n1=@('Academic-Review-Report.md','Biology-24-Proposed-Drafts.json','Biology-29-Item-Level-Review.json','Biology-29-Provenance-and-Rights.csv','Biology-29-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C1.ps1')
$m1rows=@(VerifyManifest $p1 'Artifact-Inventory-SHA256.csv' $n1)
Assert ($r1.ReviewRecords -eq 29 -and $r1.BiologyRemaining -eq 166 -and $r1.CumulativeCorpusReviewedIncludingTranche -eq 85 -and $r1.RevisionDrafts -eq 19 -and $r1.ReplacementDrafts -eq 5 -and $r1.NoContentChange -eq 5 -and $r1.RightsCleared -eq 0 -and $r1.Activated -eq 0 -and !$r1.ComprehensiveRegressionAccepted -and !$r1.SourceModified -and !$r1.ProductionPromotion) '6C1 prior boundary mismatch'
Assert (@(Compare-Object ($holds|Sort-Object) ($r1.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C1 historical holds changed'
$p2=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6C2-20261222-121257-160b8b7d'
$r2path=Join-Path $p2 'PREPVIA-ENG-JEE-SUNDAY-3D8C6C2-Review-Receipt-20261222-121257-160b8b7d.json'
Assert ((Hash $r2path) -ceq '2834E1127CDF7F16737DE0A49D5CB8C5EFF2D03F316E750603E09506AE5C4E28') '6C2 immutable receipt changed'
$r2=ReadJson $r2path
$m2=Join-Path $p2 'Artifact-Inventory-SHA256.csv'
Assert ((Hash $m2) -ceq $r2.ArtifactManifestSHA256 -and $r2.ArtifactManifestSHA256 -ceq '97CE6EDBFE5950118C11A0B8B9742B226CCEFF157A8B113281D40AE20286494A') '6C2 manifest changed'
$n2=@('Academic-Review-Report.md','Biology-18-Proposed-Drafts.json','Biology-25-Item-Level-Review.json','Biology-25-Provenance-and-Rights.csv','Biology-25-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C2.ps1')
$m2rows=@(VerifyManifest $p2 'Artifact-Inventory-SHA256.csv' $n2)
Assert ($r2.ReviewRecords -eq 25 -and $r2.BiologyRemaining -eq 141 -and $r2.CumulativeCorpusReviewedIncludingTranche -eq 110 -and $r2.RevisionDrafts -eq 15 -and $r2.ReplacementDrafts -eq 3 -and $r2.NoContentChange -eq 7 -and $r2.RightsCleared -eq 0 -and $r2.Activated -eq 0 -and !$r2.ComprehensiveRegressionAccepted -and !$r2.SourceModified -and !$r2.ProductionPromotion -and $r2.NewCapacityCredited -eq 0 -and $r2.MinimumTechnicalShortfall -eq 91 -and $r2.PriorAcceptedReceiptSHA256 -ceq (Hash $r1path)) '6C2 prior boundary mismatch'
Assert (@(Compare-Object ($holds|Sort-Object) ($r2.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C2 historical holds changed'
$p3=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6C3-20261222-150519-b005a086'
$r3path=Join-Path $p3 'PREPVIA-ENG-JEE-SUNDAY-3D8C6C3-Review-Receipt-20261222-150519-b005a086.json'
Assert ((Hash $r3path) -ceq 'E8688CFD2ADCE8D7ABB35FCD0AC6F1A76046B3384D08B6D8DD6F7D589AB5D05D') '6C3 immutable receipt changed'
$r3=ReadJson $r3path
$m3=Join-Path $p3 'Artifact-Inventory-SHA256.csv'
Assert ((Hash $m3) -ceq $r3.ArtifactManifestSHA256 -and $r3.ArtifactManifestSHA256 -ceq 'F9B4FF9EEE942D6D45DAC37DAC420D67A0F697B0B723CE8A6E00A8B1A131A56E') '6C3 manifest changed'
$n3=@('Academic-Review-Report.md','Biology-17-Proposed-Drafts.json','Biology-24-Item-Level-Review.json','Biology-24-Provenance-and-Rights.csv','Biology-24-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C3.ps1')
$m3rows=@(VerifyManifest $p3 'Artifact-Inventory-SHA256.csv' $n3)
Assert ($r3.ReviewRecords -eq 24 -and $r3.BiologyRemaining -eq 117 -and $r3.CumulativeCorpusReviewedIncludingTranche -eq 134 -and $r3.RevisionDrafts -eq 16 -and $r3.ReplacementDrafts -eq 1 -and $r3.NoContentChange -eq 7 -and $r3.RightsCleared -eq 0 -and $r3.Activated -eq 0 -and !$r3.ComprehensiveRegressionAccepted -and !$r3.SourceModified -and !$r3.ProductionPromotion -and $r3.NewCapacityCredited -eq 0 -and $r3.MinimumTechnicalShortfall -eq 91 -and $r3.PriorAcceptedReceiptSHA256 -ceq (Hash $r2path)) '6C3 prior boundary mismatch'
Assert (@(Compare-Object ($holds|Sort-Object) ($r3.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C3 historical holds changed'
$p4=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6C4-20261222-152542-33f0a328'
$r4path=Join-Path $p4 'PREPVIA-ENG-JEE-SUNDAY-3D8C6C4-Review-Receipt-20261222-152542-33f0a328.json'
Assert ((Hash $r4path) -ceq '9F11E27BB0FCD4CA3B804DCD655011EE780BAF652BEA38CEA64F4EF4E7D34DFF') '6C4 immutable receipt changed'
$r4=ReadJson $r4path
$m4=Join-Path $p4 'Artifact-Inventory-SHA256.csv'
Assert ((Hash $m4) -ceq $r4.ArtifactManifestSHA256 -and $r4.ArtifactManifestSHA256 -ceq 'E7B79370ABD0264B47D2C2E10851D3F2E94E8377FC1C33F708F5E9CD3D81E03F') '6C4 manifest changed'
$n4=@('Academic-Review-Report.md','Biology-21-Proposed-Drafts.json','Biology-28-Item-Level-Review.json','Biology-28-Provenance-and-Rights.csv','Biology-28-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C4.ps1')
$m4rows=@(VerifyManifest $p4 'Artifact-Inventory-SHA256.csv' $n4)
Assert ($r4.ReviewRecords -eq 28 -and $r4.BiologyRemaining -eq 89 -and $r4.CumulativeCorpusReviewedIncludingTranche -eq 162 -and $r4.RevisionDrafts -eq 14 -and $r4.ReplacementDrafts -eq 7 -and $r4.NoContentChange -eq 7 -and $r4.RightsCleared -eq 0 -and $r4.Activated -eq 0 -and $r4.IndependentTeacherApprovals -eq 0 -and $r4.AcademicReleaseApprovals -eq 0 -and !$r4.ComprehensiveRegressionAccepted -and !$r4.SourceModified -and !$r4.ProductionPromotion -and !$r4.ScopeEligibilityChangesAuthorized -and $r4.NewCapacityCredited -eq 0 -and $r4.MinimumTechnicalShortfall -eq 91 -and $r4.PriorAcceptedReceiptSHA256 -ceq (Hash $r3path)) '6C4 prior boundary mismatch'
Assert (@(Compare-Object ($holds|Sort-Object) ($r4.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C4 historical holds changed'
Assert ($r4.ProposedConceptRemaps -eq 1 -and $r4.ProposedConceptRemapIDs[0] -ceq 'q_hh_pyq_graft_rejection_neet2019' -and @(Compare-Object (@('q_b2_sickle_1','q_hh_pyq_graft_rejection_neet2019')|Sort-Object) ($r4.SyllabusBoundaryItemIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C4 scope hold changed'
$p5=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6C5-20261222-165410-cdde0b85'
$r5path=Join-Path $p5 'PREPVIA-ENG-JEE-SUNDAY-3D8C6C5-Review-Receipt-20261222-165410-cdde0b85.json'
Assert ((Hash $r5path) -ceq 'D12D058FA26BB0DD97727257E806E8C61731BC4592532458EFAB888C33020606') '6C5 immutable receipt changed'
$r5=ReadJson $r5path
$m5=Join-Path $p5 'Artifact-Inventory-SHA256.csv'
Assert ((Hash $m5) -ceq $r5.ArtifactManifestSHA256 -and $r5.ArtifactManifestSHA256 -ceq 'D204C04BAFAA6E5C52E1ABF9C11ACD0A3C426EF0D189CD26F6590C587AEC6F4F') '6C5 manifest changed'
$n5=@('Academic-Review-Report.md','Biology-17-Proposed-Drafts.json','Biology-27-Item-Level-Review.json','Biology-27-Provenance-and-Rights.csv','Biology-27-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C5.ps1')
$m5rows=@(VerifyManifest $p5 'Artifact-Inventory-SHA256.csv' $n5)
Assert ($r5.ReviewRecords -eq 27 -and $r5.BiologyRemaining -eq 62 -and $r5.CumulativeCorpusReviewedIncludingTranche -eq 189 -and $r5.RevisionDrafts -eq 10 -and $r5.ReplacementDrafts -eq 7 -and $r5.NoContentChange -eq 10 -and $r5.RightsCleared -eq 0 -and $r5.Activated -eq 0 -and $r5.IndependentTeacherApprovals -eq 0 -and $r5.AcademicReleaseApprovals -eq 0 -and !$r5.ComprehensiveRegressionAccepted -and !$r5.SourceModified -and !$r5.ProductionPromotion -and !$r5.ScopeEligibilityChangesAuthorized -and $r5.NewCapacityCredited -eq 0 -and $r5.MinimumTechnicalShortfall -eq 91 -and $r5.PriorAcceptedReceiptSHA256 -ceq (Hash $r4path)) '6C5 prior boundary mismatch'
Assert (@(Compare-Object ($holds|Sort-Object) ($r5.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C5 historical holds changed'
Assert ($r5.ProposedConceptRemaps -eq 1 -and $r5.ProposedConceptRemapIDs[0] -ceq 'q_micro_pyq_1' -and @($r5.SyllabusBoundaryItemIDs).Count -eq 1 -and $r5.SyllabusBoundaryItemIDs[0] -ceq 'q_lw_aid_1') '6C5 scope hold changed'
$p6=Join-Path $root 'ENG-JEE-SUNDAY-3D8C6C6-20261222-170839-1a535080'
$r6path=Join-Path $p6 'PREPVIA-ENG-JEE-SUNDAY-3D8C6C6-Review-Receipt-20261222-170839-1a535080.json'
Assert ((Hash $r6path) -ceq '4B127489C4E433D63F682D82AAF859E1264C5BD40FF506A11238DB0A4C48DFD6') '6C6 immutable receipt changed'
$r6=ReadJson $r6path
$m6=Join-Path $p6 'Artifact-Inventory-SHA256.csv'
Assert ((Hash $m6) -ceq $r6.ArtifactManifestSHA256 -and $r6.ArtifactManifestSHA256 -ceq '31B9FE1D6CD96626353A86C7A333F96669B962992106A427EC9029FFC7CE00BD') '6C6 manifest changed'
$n6=@('Academic-Review-Report.md','Biology-16-Proposed-Drafts.json','Biology-28-Item-Level-Review.json','Biology-28-Provenance-and-Rights.csv','Biology-28-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C6.ps1')
$m6rows=@(VerifyManifest $p6 'Artifact-Inventory-SHA256.csv' $n6)
Assert ($r6.ReviewRecords -eq 28 -and $r6.BiologyRemaining -eq 34 -and $r6.CumulativeCorpusReviewedIncludingTranche -eq 217 -and $r6.RevisionDrafts -eq 10 -and $r6.ReplacementDrafts -eq 6 -and $r6.NoContentChange -eq 12 -and $r6.RightsCleared -eq 0 -and $r6.Activated -eq 0 -and $r6.IndependentTeacherApprovals -eq 0 -and $r6.AcademicReleaseApprovals -eq 0 -and !$r6.ComprehensiveRegressionAccepted -and !$r6.SourceModified -and !$r6.ProductionPromotion -and !$r6.ScopeEligibilityChangesAuthorized -and $r6.NewCapacityCredited -eq 0 -and $r6.MinimumTechnicalShortfall -eq 91 -and $r6.PriorAcceptedReceiptSHA256 -ceq (Hash $r5path)) '6C6 prior boundary mismatch'
Assert (@(Compare-Object ($holds|Sort-Object) ($r6.HistoricalFailureIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C6 historical holds changed'
Assert ($r6.ProposedConceptRemaps -eq 1 -and $r6.ProposedConceptRemapIDs[0] -ceq 'q_trans_3' -and @(Compare-Object (@('q_morph_fam_1','q_pg_photo_1','q_pg_plas_1')|Sort-Object) ($r6.SyllabusBoundaryItemIDs|Sort-Object) -CaseSensitive).Count -eq 0) '6C6 scope hold changed'
Write-Host 'PASS: 6A authorities and 6B / 6C1 / 6C2 / 6C3 / 6C4 / 6C5 / 6C6 sealed artifacts; no accepted tests rerun'
Write-Host '[2/6] Verify exact Biology scope and package manifest'
$all=@(ReadJson $corp);$bio=@($all|Where-Object HistoricalArchive -eq 'PREPVIA-NEET-Biology-Expert-Review.html')
$subset=@($bio|Where-Object ChapterID -in $chapterIDs)
Assert ($all.Count -eq 251 -and $bio.Count -eq 195 -and $subset.Count -eq 34) 'Corpus counts mismatch'
Assert (@($bio|Where-Object HistoricalAttribution).Count -eq 114 -and @($subset|Where-Object HistoricalAttribution).Count -eq 19) 'Attribution counts mismatch'
$oldReview=@(ReadJson (Join-Path $p1 'Biology-29-Item-Level-Review.json'))
$oldChapters=@('chap_anatomy','chap_animal_king','chap_bio_class','chap_biomolecules','chap_biotech_applications')
$oldExact=@($bio|Where-Object ChapterID -in $oldChapters)
Assert ($oldReview.Count -eq 29 -and $oldExact.Count -eq 29 -and @(Compare-Object ($oldReview.QuestionID|Sort-Object) ($oldExact.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Prior tranche coverage differs'
Assert (@($subset|Where-Object QuestionID -in $oldReview.QuestionID).Count -eq 0) 'Overlapping previously accepted Biology item'
$oldReview2=@(ReadJson (Join-Path $p2 'Biology-25-Item-Level-Review.json'))
$oldExact2=@($bio|Where-Object ChapterID -eq 'chap_biotech_principles')
Assert ($oldReview2.Count -eq 25 -and $oldExact2.Count -eq 25 -and @(Compare-Object ($oldReview2.QuestionID|Sort-Object) ($oldExact2.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Prior tranche 2 coverage differs'
$priorIDs=@($oldReview.QuestionID)+@($oldReview2.QuestionID)
Assert (@($priorIDs|Sort-Object -Unique).Count -eq 54 -and @($subset|Where-Object QuestionID -in $priorIDs).Count -eq 0) 'Prior tranche duplicates or overlap'
$oldReview3=@(ReadJson (Join-Path $p3 'Biology-24-Item-Level-Review.json'))
$oldChapters3=@('chap_breathing','chap_cell_cycle','chap_cell_unit','chap_chemical_coord','chap_ecology')
$oldExact3=@($bio|Where-Object ChapterID -in $oldChapters3)
Assert ($oldReview3.Count -eq 24 -and $oldExact3.Count -eq 24 -and @(Compare-Object ($oldReview3.QuestionID|Sort-Object) ($oldExact3.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Prior tranche 3 coverage differs'
$priorIDs=@($priorIDs)+@($oldReview3.QuestionID)
Assert (@($priorIDs|Sort-Object -Unique).Count -eq 78 -and @($subset|Where-Object QuestionID -in $priorIDs).Count -eq 0) 'Prior tranche duplicates or overlap'
$oldReview4=@(ReadJson (Join-Path $p4 'Biology-28-Item-Level-Review.json'))
$oldChapters4=@('chap_evolution','chap_excretion','chap_genetics','chap_human_health')
$oldExact4=@($bio|Where-Object ChapterID -in $oldChapters4)
Assert ($oldReview4.Count -eq 28 -and $oldExact4.Count -eq 28 -and @(Compare-Object ($oldReview4.QuestionID|Sort-Object) ($oldExact4.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Prior tranche 4 coverage differs'
$priorIDs=@($priorIDs)+@($oldReview4.QuestionID)
Assert (@($priorIDs|Sort-Object -Unique).Count -eq 106 -and @($subset|Where-Object QuestionID -in $priorIDs).Count -eq 0) 'Prior tranche duplicates or overlap'
$oldReview5=@(ReadJson (Join-Path $p5 'Biology-27-Item-Level-Review.json'))
$oldChapters5=@('chap_human_phys','chap_human_repro','chap_living_world','chap_locomotion','chap_microbes')
$oldExact5=@($bio|Where-Object ChapterID -in $oldChapters5)
Assert ($oldReview5.Count -eq 27 -and $oldExact5.Count -eq 27 -and @(Compare-Object ($oldReview5.QuestionID|Sort-Object) ($oldExact5.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Prior tranche 5 coverage differs'
$priorIDs=@($priorIDs)+@($oldReview5.QuestionID)
Assert (@($priorIDs|Sort-Object -Unique).Count -eq 133 -and @($subset|Where-Object QuestionID -in $priorIDs).Count -eq 0) 'Prior tranche duplicates or overlap'
$oldReview6=@(ReadJson (Join-Path $p6 'Biology-28-Item-Level-Review.json'))
$oldChapters6=@('chap_molecular','chap_morphology','chap_organisms_pop','chap_photosynthesis','chap_plant_growth')
$oldExact6=@($bio|Where-Object ChapterID -in $oldChapters6)
Assert ($oldReview6.Count -eq 28 -and $oldExact6.Count -eq 28 -and @(Compare-Object ($oldReview6.QuestionID|Sort-Object) ($oldExact6.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Prior tranche 6 coverage differs'
$priorIDs=@($priorIDs)+@($oldReview6.QuestionID)
Assert ($priorIDs.Count -eq 161 -and @($priorIDs|Sort-Object -Unique).Count -eq 161 -and @($subset|Where-Object QuestionID -in $priorIDs).Count -eq 0) 'Prior Biology coverage duplicate/overlap'
$chemReview=@(ReadJson (Join-Path $bpath 'Chemistry-56-Item-Level-Review.json'))
$chemExact=@($all|Where-Object HistoricalArchive -ne 'PREPVIA-NEET-Biology-Expert-Review.html')
Assert ($chemReview.Count -eq 56 -and $chemExact.Count -eq 56 -and @($chemReview.QuestionID|Sort-Object -Unique).Count -eq 56 -and @(Compare-Object ($chemReview.QuestionID|Sort-Object) ($chemExact.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Chemistry exact coverage differs'
$bioUnion=@($priorIDs)+@($subset.QuestionID)
Assert ($bioUnion.Count -eq 195 -and @($bioUnion|Sort-Object -Unique).Count -eq 195 -and @(Compare-Object ($bioUnion|Sort-Object) ($bio.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Biology union mismatch'
$corpusUnion=@($bioUnion)+@($chemReview.QuestionID)
Assert ($corpusUnion.Count -eq 251 -and @($corpusUnion|Sort-Object -Unique).Count -eq 251 -and @(Compare-Object ($corpusUnion|Sort-Object) ($all.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Full corpus exact union mismatch'
$names=@('Academic-Review-Report.md','Biology-21-Proposed-Drafts.json','Biology-34-Item-Level-Review.json','Biology-34-Provenance-and-Rights.csv','Biology-34-Review-Register.csv','Reference-Index.md','START-HERE.md','Verify-3D8C6C7.ps1')
$manifestName='Artifact-Inventory-SHA256.csv'
$rows=@(VerifyManifest $kit $manifestName $names)
Assert (@(Get-ChildItem -LiteralPath $kit -File -Force).Count -eq 9 -and @(Get-ChildItem -LiteralPath $kit -Directory -Force).Count -eq 0) 'Unlisted kit members'
$rv=@(ReadJson (Join-Path $kit 'Biology-34-Item-Level-Review.json'))
$dv=@(ReadJson (Join-Path $kit 'Biology-21-Proposed-Drafts.json'))
$cv=@(Import-Csv -LiteralPath (Join-Path $kit 'Biology-34-Review-Register.csv'))
$pv=@(Import-Csv -LiteralPath (Join-Path $kit 'Biology-34-Provenance-and-Rights.csv'))
foreach($l in @($rv,$cv,$pv)){
 Assert ($l.Count -eq 34 -and @($l.QuestionID|Sort-Object -Unique).Count -eq 34) 'Review register count or duplicates'
 Assert (@(Compare-Object ($subset.QuestionID|Sort-Object) ($l.QuestionID|Sort-Object) -CaseSensitive).Count -eq 0) 'Review ID set differs'
}
Assert ($dv.Count -eq 21 -and @($dv.QuestionID|Sort-Object -Unique).Count -eq 21 -and @($dv.OriginalQuestionID|Sort-Object -Unique).Count -eq 21) 'Draft count or duplicate mismatch'
$ledger=@(Import-Csv -LiteralPath $ledgerPath)
$eligible=@(Import-Csv -LiteralPath $scopePath -Delimiter ([char]9))
Write-Host '[3/6] Verify all exact originals, historical hashes, proposed fingerprints and review dispositions'
foreach($q in $subset){
 $r=@($rv|Where-Object QuestionID -ceq $q.QuestionID)[0]
 $c=@($cv|Where-Object QuestionID -ceq $q.QuestionID)[0]
 $v=@($pv|Where-Object QuestionID -ceq $q.QuestionID)[0]
 $orig=Fingerprint $q
 Assert ($orig -ceq $q.RuntimeFingerprintSHA256 -and $orig -ceq $r.OriginalRuntimeFingerprintSHA256 -and $orig -ceq $c.OriginalRuntimeFingerprintSHA256) "Original hash mismatch $($q.QuestionID)"
 $l=@($ledger|Where-Object QuestionID -ceq $q.QuestionID)
 Assert ($l.Count -eq 1 -and $l[0].RuntimeFingerprintSHA256 -ceq $orig -and $l[0].HistoricalReviewSHA256 -ceq $q.HistoricalReviewSHA256 -and $r.OriginalHistoricalReviewSHA256 -ceq $q.HistoricalReviewSHA256) 'Ledger historical hash mismatch'
 $es=@($eligible|Where-Object QuestionID -ceq $q.QuestionID)
 Assert ($es.Count -gt 0 -and @($es|Where-Object ContentFingerprintSHA256 -cne $orig).Count -eq 0) 'Candidate fingerprint authority mismatch'
 Assert (@(Compare-Object ($es.AssessmentID|Sort-Object -Unique) ($r.AssessmentIDs|Sort-Object -Unique) -CaseSensitive).Count -eq 0) 'Assessment IDs mismatch'
 $embedded=[pscustomobject]@{QuestionID=$r.QuestionID;ConceptID=$r.ConceptID;QuestionType=$r.QuestionType;Prompt=$r.OriginalPrompt;Options=$r.OriginalOptions;Explanation=$r.OriginalExplanation}
 Assert ((Fingerprint $embedded) -ceq $orig) 'Embedded original differs'
 Assert ($r.ChapterID -ceq $q.ChapterID -and $r.OriginalKey -ceq @($q.Options|Where-Object Correct)[0].Label -and $r.OriginalDifficulty -ceq $q.Difficulty) 'Original metadata changed'
 Assert ($r.RecordedPYQClaim -eq $q.HistoricalAttribution -and (ConvertTo-Json -InputObject $r.AttributionClaims -Depth 8 -Compress) -ceq (ConvertTo-Json -InputObject $q.AttributionClaims -Depth 8 -Compress)) 'Attribution evidence differs'
 Assert (!$r.PublicationAuthorized -and !$r.Activated -and !$r.IndependentTeacherApproval -and $r.RightsClearance -eq 'PENDING' -and $r.CapacityCredit -eq 0) 'Academic release boundary'
 foreach($f in @('ChapterID','ConceptID','OriginalKey','ProposedKey','ReviewDisposition','IndependentSolution','DistractorAssessment','ExplanationFinding','NEET2026UnitAndScope','DifficultyAssessment','DuplicationAssessment','RevisionRationale','ReferenceIDs','OriginalHistoricalReviewSHA256','ProposedFingerprintSHA256','ProvenanceDisposition','ProvenanceEvidence','ProvenanceReference','RightsClearance')){
  Assert ([string]$r.$f -ceq [string]$c.$f) "JSON/CSV discrepancy $($q.QuestionID) $f"
 }
 foreach($f in @('IndependentSolution','DistractorAssessment','ExplanationFinding','NEET2026UnitAndScope','DifficultyAssessment','DuplicationAssessment','RevisionRationale','ReferenceIDs','ProvenanceDisposition','ProvenanceEvidence')){
  Assert (![string]::IsNullOrWhiteSpace([string]$r.$f)) "Review field absent $f"
 }
 foreach($f in @('RecordedPYQClaim','RecordedAttribution','ProvenanceDisposition','ProvenanceEvidence','ProvenanceReference','RightsClearance')){
  Assert ([string]$c.$f -ceq [string]$v.$f) "Provenance discrepancy $f"
 }
 Assert ($c.RecordedPYQClaim -ceq [string]$r.RecordedPYQClaim -and $c.PublicationAuthorized -eq 'False' -and $c.Activated -eq 'False' -and $c.IndependentTeacherApproval -eq 'False' -and $c.CapacityCredit -eq '0') 'CSV flags mismatch'
 if($r.ReviewDisposition -eq 'NO_CONTENT_CHANGE'){
  Assert ($null -eq $r.Draft -and [string]::IsNullOrEmpty([string]$r.ProposedFingerprintSHA256) -and $r.ProposedKey -ceq $r.OriginalKey -and @($dv|Where-Object OriginalQuestionID -ceq $q.QuestionID).Count -eq 0) 'Unnecessary draft'
 }else{
  Assert ($r.ReviewDisposition -in @('REVISION_DRAFT','REPLACEMENT_DRAFT')) 'Unexpected disposition'
  $d=@($dv|Where-Object OriginalQuestionID -ceq $q.QuestionID)
  Assert ($d.Count -eq 1) 'Missing draft';$d=$d[0]
  Assert ((ConvertTo-Json -InputObject $r.Draft -Depth 16 -Compress) -ceq (ConvertTo-Json -InputObject $d -Depth 16 -Compress)) 'Embedded/standalone draft mismatch'
  $dfp=Fingerprint $d
  Assert ($dfp -ceq $d.ProposedFingerprintSHA256 -and $dfp -ceq $r.ProposedFingerprintSHA256 -and $dfp -cne $orig -and $d.OriginalRuntimeFingerprintSHA256 -ceq $orig) 'Proposed fingerprint mismatch'
  Assert (@($d.Options).Count -eq 4 -and @($d.Options.Label|Sort-Object -Unique).Count -eq 4 -and @($d.Options.Text|Sort-Object -Unique).Count -eq 4 -and @($d.Options|Where-Object Correct).Count -eq 1) 'Draft option uniqueness'
  Assert ($r.ProposedKey -ceq @($d.Options|Where-Object Correct)[0].Label -and $c.ProposedQuestionID -ceq $d.QuestionID) 'Draft key/id mismatch'
  Assert ($d.DraftKind -ceq $r.ReviewDisposition -and $d.ChapterID -ceq $q.ChapterID -and $d.OriginalConceptID -ceq $q.ConceptID -and $d.QuestionType -ceq $q.QuestionType -and $d.ConceptID -in $all.ConceptID) 'Draft metadata mismatch'
  if($r.ReviewDisposition -eq 'REPLACEMENT_DRAFT'){Assert ($d.QuestionID -ceq ($q.QuestionID+'_replacement_draft_r1') -and $d.QuestionID -notin $all.QuestionID) 'Replacement ID invalid'}else{Assert ($d.QuestionID -ceq $q.QuestionID -and $d.ConceptID -ceq $q.ConceptID) 'Revision ID changed'}
  Assert (!$d.Activated -and !$d.PublicationAuthorized -and !$d.IndependentTeacherApproval -and $d.AttributionStatus -eq 'NOT_A_VERIFIED_PYQ' -and $d.RightsClearance -eq 'PENDING_ORIGIN_AND_RIGHTS_REVIEW' -and $d.CapacityCredit -eq 0) 'Draft release boundary'
 }
}
$allReviews=@($chemReview)+@($oldReview)+@($oldReview2)+@($oldReview3)+@($oldReview4)+@($oldReview5)+@($oldReview6)+@($rv)
Assert ($allReviews.Count -eq 251 -and @($allReviews.QuestionID|Sort-Object -Unique).Count -eq 251) 'Record union invalid'
# Historical receipts are sealed; the full record union, rather than arithmetic alone, controls final coverage.
Assert (@($allReviews|Where-Object ReviewDisposition -eq 'NO_CONTENT_CHANGE').Count -eq 85 -and @($allReviews|Where-Object ReviewDisposition -in @('REVISION_DRAFT','REVISE_DRAFT')).Count -eq 127 -and @($allReviews|Where-Object ReviewDisposition -in @('REPLACEMENT_DRAFT','REPLACE_DRAFT')).Count -eq 39) 'Cumulative disposition mismatch'
Write-Host '[4/6] Reconcile review counts and holds'
$no=@($rv|Where-Object ReviewDisposition -eq 'NO_CONTENT_CHANGE').Count
$rev=@($rv|Where-Object ReviewDisposition -eq 'REVISION_DRAFT').Count
$rep=@($rv|Where-Object ReviewDisposition -eq 'REPLACEMENT_DRAFT').Count
Assert ($no -eq 13 -and $rev -eq 17 -and $rep -eq 4) 'Disposition count'
Assert (@($rv|Where-Object RecordedPYQClaim).Count -eq 19) 'PYQ count'
$refConflict=@($rv|Where-Object ProvenanceDisposition -eq 'RECORDED_REFERENCE_CONFLICT_SECONDARY').Count
$yearConflict=@($rv|Where-Object ProvenanceDisposition -eq 'RECORDED_YEAR_CONFLICT_SECONDARY').Count
$related=@($rv|Where-Object ProvenanceDisposition -eq 'RELATED_PAPER_ITEM_NOT_EXACT').Count
$corroboration=@($rv|Where-Object ProvenanceDisposition -eq 'SECONDARY_CORROBORATION_UNVERIFIED').Count
$unverified=@($rv|Where-Object ProvenanceDisposition -eq 'RECORDED_REFERENCE_UNVERIFIED').Count
$noClaim=@($rv|Where-Object ProvenanceDisposition -eq 'NO_RECORDED_PYQ_CLAIM').Count
Assert ($refConflict -eq 0 -and $yearConflict -eq 0 -and $related -eq 7 -and $corroboration -eq 4 -and $unverified -eq 8 -and $noClaim -eq 15) 'Provenance distribution'
Assert (@($rv|Where-Object {($_.RecordedPYQClaim -eq $false) -ne ($_.ProvenanceDisposition -eq 'NO_RECORDED_PYQ_CLAIM')}).Count -eq 0) 'Provenance claim mismatch'
$remap=@($dv|Where-Object { $_.ConceptID -cne $_.OriginalConceptID })
Assert ($remap.Count -eq 0) 'Unexpected proposed concept remap'
$boundary=@('q_plant_king_5','q_enz_1','q_so_cock_1')
Assert (@(Compare-Object ($boundary|Sort-Object) (@($rv|Where-Object NEET2026UnitAndScope -match 'SCOPE_BOUNDARY'|ForEach-Object QuestionID)|Sort-Object) -CaseSensitive).Count -eq 0) 'Syllabus boundary hold absent'
Assert (@($rv|Where-Object OriginalKey -eq 'A').Count -eq 22 -and @($rv|Where-Object OriginalKey -eq 'B').Count -eq 9 -and @($rv|Where-Object OriginalKey -eq 'C').Count -eq 3) 'Original answer distribution'
$draftKeys=@($dv|ForEach-Object {$_.Options|Where-Object Correct}|ForEach-Object Label)
Assert (@($draftKeys|Where-Object {$_ -eq 'A'}).Count -eq 3 -and @($draftKeys|Where-Object {$_ -eq 'B'}).Count -eq 7 -and @($draftKeys|Where-Object {$_ -eq 'C'}).Count -eq 5 -and @($draftKeys|Where-Object {$_ -eq 'D'}).Count -eq 6) 'Draft answer distribution'
$replacementIDs=@('q_photo_1','q_repro_2','q_repro_3','q_srp_pyq_double_fert_neet2019')
$actualReplacements=@($rv|Where-Object ReviewDisposition -eq 'REPLACEMENT_DRAFT'|ForEach-Object QuestionID)
Assert (@(Compare-Object ($replacementIDs|Sort-Object) ($actualReplacements|Sort-Object) -CaseSensitive).Count -eq 0) 'Prescribed replacement identity mismatch'
Write-Host 'PASS: 34 exact review IDs; 21 changed proposed fingerprints; 251/251 exact corpus union; rights/release/activation/capacity held'
Write-Host '[5/6] Construct continuation receipt; no tests or runtime edits'
$result=[ordered]@{
 Checkpoint='ENG-JEE-SUNDAY.3D.8C.6C.7';ParentCheckpoint='ENG-JEE-SUNDAY.3D.8C.6C';Status='TRANCHE7_FINAL_REVIEW_COMPLETE_VERIFIED_PENDING_CTO_ACCEPTANCE'
 PriorAccepted='ENG-JEE-SUNDAY.3D.8C.6C.6';PriorAcceptedReceiptSHA256=(Hash $r6path);PriorTranche5ReceiptSHA256=(Hash $r5path);PriorTranche4ReceiptSHA256=(Hash $r4path);PriorTranche3ReceiptSHA256=(Hash $r3path);PriorTranche2ReceiptSHA256=(Hash $r2path);PriorTranche1ReceiptSHA256=(Hash $r1path);PriorChemistryReceiptSHA256=(Hash $breceipt);OwnerDecision='OPTION_A';ReviewRecords=34;NoContentChange=$no;RevisionDrafts=$rev;ReplacementDrafts=$rep
 BiologyTotal=195;BiologyReviewedIncludingTranche=195;BiologyRemaining=0;CumulativeCorpusReviewedIncludingTranche=251;CumulativeCorpusExpected=251;FullBiologyReviewComplete=$true;FullCorpusItemReviewComplete=$true;CumulativeNoContentChange=85;CumulativeRevisionDrafts=127;CumulativeReplacementDrafts=39
 RecordedPYQClaims=19;NoRecordedPYQClaim=$noClaim;SecondaryReferenceConflicts=($refConflict+$yearConflict);ExactLocatorConflictsSecondary=$refConflict;PossibleYearConflictsSecondary=$yearConflict;RelatedNonExactPaper=$related;SecondaryCorroborationUnverified=$corroboration;PaperLocatedNotMatched=0;OtherUnverifiedPYQClaims=$unverified
 RightsCleared=0;IndependentTeacherApprovals=0;AcademicReleaseApprovals=0;Activated=0;CandidateContentModified=$false;SourceModified=$false;GradleExecuted=$false;APKBuilt=$false;DeviceWrites=$false;ProductionPromotion=$false
 NativeTargeted=503;HostAccepted=444;TrackedSources=473;Deltas=84;AuditedDefinitions=31;ComprehensivePassed=1600;ComprehensiveExpected=1602;ComprehensiveRegressionAccepted=$false;HistoricalFailureIDs=$holds;NewRegressionFailuresHistorically=0;FreshRegressionExecuted=$false
 MinimumTechnicalShortfall=91;NewCapacityCredited=0;SyllabusBasis='OFFICIAL_NEET_2026_PROVISIONAL_FOR_2027';ProposedConceptRemaps=0;ProposedConceptRemapIDs=@();SyllabusBoundaryItemIDs=$boundary;ScopeEligibilityChangesAuthorized=$false
 Checks=[ordered]@{Immutable6AAuthorities=5;Prior6BArtifacts=$bRows.Count;Prior6C1Artifacts=$m1rows.Count;Prior6C2Artifacts=$m2rows.Count;Prior6C3Artifacts=$m3rows.Count;Prior6C4Artifacts=$m4rows.Count;Prior6C5Artifacts=$m5rows.Count;Prior6C6Artifacts=$m6rows.Count;PriorTrancheExactIDs=161;ExactBiologyUnion=195;ExactChemistryUnion=56;ExactCorpusUnion=251;TrancheManifestArtifacts=$rows.Count;OriginalFingerprints=34;ProposedDraftFingerprints=21;ReviewRecords=34;ProvenanceRecords=34}
 ArtifactManifestSHA256=(Hash (Join-Path $kit $manifestName));ReviewRegisterSHA256=(Hash (Join-Path $kit 'Biology-34-Review-Register.csv'));DraftSHA256=(Hash (Join-Path $kit 'Biology-21-Proposed-Drafts.json'));VerifiedAt=[DateTimeOffset]::Now.ToString('o')
}
Write-Host '[6/6] Verify-only or fresh owner checkpoint'
if($Install){
 $stamp=Get-Date -Format 'yyyyMMdd-HHmmss'
 $suffix=[Guid]::NewGuid().ToString('N').Substring(0,8)
 $dest=Join-Path $root "ENG-JEE-SUNDAY-3D8C6C7-$stamp-$suffix"
 Assert (!(Test-Path -LiteralPath $dest)) 'Destination already exists'
 New-Item -ItemType Directory -Path $dest|Out-Null
 foreach($name in @($names)+@($manifestName)){Copy-Item -LiteralPath (Join-Path $kit $name) -Destination (Join-Path $dest $name) -ErrorAction Stop}
 $null=VerifyManifest $dest $manifestName $names
 Assert ((Hash (Join-Path $dest $manifestName)) -ceq $result.ArtifactManifestSHA256) 'Installed manifest differs'
 $rp=Join-Path $dest "PREPVIA-ENG-JEE-SUNDAY-3D8C6C7-Review-Receipt-$stamp-$suffix.json"
 $result.CheckpointPath=$dest;$result.ReceiptPath=$rp
 [IO.File]::WriteAllText($rp,($result|ConvertTo-Json -Depth 12),[Text.UTF8Encoding]::new($false))
 Write-Host "OWNER RECEIPT: $rp"
 Write-Host "RECEIPT SHA256: $(Hash $rp)"
}else{Write-Host 'VERIFY-ONLY: no writes to D:\PREPVIA'}
$result|ConvertTo-Json -Depth 12
