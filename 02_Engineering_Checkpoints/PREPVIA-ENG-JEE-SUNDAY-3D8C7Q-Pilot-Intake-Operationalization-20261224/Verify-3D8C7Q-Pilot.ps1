[CmdletBinding()]
param(
 [Parameter(Mandatory)][string]$ExpectedManifestSHA256,
 [string]$PythonExe="$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe",
 [string]$ScratchRoot=[IO.Path]::GetTempPath()
)
$ErrorActionPreference='Stop';Set-StrictMode -Version Latest
$root='D:\PREPVIA\02_Engineering_Checkpoints';$kit=$PSScriptRoot
function Assert([bool]$ok,[string]$message){if(!$ok){throw $message}}
function Hash([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function Manifest {
 $manifest=Join-Path $kit 'Artifact-Inventory-SHA256.csv'
 Assert ((Hash $manifest) -ceq $ExpectedManifestSHA256) 'Pinned manifest SHA256 mismatch'
 $rs=@(Import-Csv -LiteralPath $manifest)
 $all=@(Get-ChildItem -LiteralPath $kit -Force -Recurse)
 Assert (@($all|Where-Object {$_.Attributes -band [IO.FileAttributes]::ReparsePoint}).Count -eq 0) 'Reparse points not allowed'
 Assert (@($rs|Group-Object RelativePath|Where-Object Count -ne 1).Count -eq 0) 'Duplicate manifest path'
 Assert (@($all|Where-Object {!$_.PSIsContainer}).Count -eq ($rs.Count+1)) 'Manifest file count'
 foreach($r in $rs){
  Assert ($r.RelativePath -notmatch '(^/|(^|/)\.\.?(/|$)|\\|:)' -and ![string]::IsNullOrWhiteSpace($r.RelativePath)) 'Unsafe manifest path'
  $p=Join-Path $kit $r.RelativePath
  Assert ((Get-Item -LiteralPath $p).Length -eq [long]$r.Bytes -and (Hash $p) -ceq $r.SHA256) "Manifest mismatch: $($r.RelativePath)"
 }
 return $rs
}
$rs=@(Manifest)
Assert (Test-Path -LiteralPath $PythonExe -PathType Leaf) 'Specify trusted Python with -PythonExe'
Write-Host '[1/4] Pilot kit and pinned manifest verified.'
$scratch=Join-Path ([IO.Path]::GetFullPath($ScratchRoot)) ('PREPVIA-3D8C7Q-Pilot-'+[guid]::NewGuid().ToString('N'))
Assert (!(Test-Path -LiteralPath $scratch)) 'Scratch already exists'
New-Item -ItemType Directory -Path $scratch -ErrorAction Stop|Out-Null
$rebuild=Join-Path $scratch 'Pilot'
& $PythonExe -B (Join-Path $kit 'Build-7Q-Pilot.py') --official $root --kit $kit --out $rebuild
$genExit=$LASTEXITCODE;Assert ($genExit -eq 0) "Recursive authority verification/generation failed: $genExit"
Write-Host '[2/4] Prior 7P receipt and recursive chain verified; five exact pilot drafts reconstructed.'
$expected=@($rs|Where-Object {$_.RelativePath.StartsWith('Pilot/')})
Assert (@(Get-ChildItem -LiteralPath $rebuild -File -Recurse).Count -eq $expected.Count) 'Regenerated pilot file count'
foreach($r in $expected){
 $gp=Join-Path $rebuild $r.RelativePath.Substring(6)
 Assert ((Get-Item -LiteralPath $gp).Length -eq [long]$r.Bytes -and (Hash $gp) -ceq $r.SHA256) "Recomputed pilot mismatch: $($r.RelativePath)"
}
$s=Get-Content -LiteralPath (Join-Path $rebuild 'Pilot-Summary.json') -Raw -Encoding UTF8|ConvertFrom-Json
Assert ($s.PilotDrafts -eq 5 -and $s.PilotRequestedCountPreserved -eq 25 -and $s.PilotBlankAssignments -eq 4 -and $s.PilotBlankDecisionSections -eq 20 -and $s.PilotBlankBlindResponses -eq 5 -and $s.ActualReviewerAssignments -eq 0 -and $s.ActualSubmissionsReceived -eq 0 -and $s.ActualDecisionsGranted -eq 0 -and $s.GateClosuresGranted -eq 0 -and $s.PilotCapacityCredit -eq 0 -and $s.MinimumTechnicalShortfallStillOpen -eq 91 -and $s.HistoricalFailures -eq 2) 'Pilot hold boundary'
Write-Host '[3/4] Byte-identical pilot regeneration verified.'
$fixtureText=& $PythonExe -B (Join-Path $kit 'Test-7Q-Intake.py')
$fixtureExit=$LASTEXITCODE;Assert ($fixtureExit -eq 0) "Synthetic validator fixture failure: $fixtureExit"
$fixture=($fixtureText -join "`n")|ConvertFrom-Json
Assert ($fixture.SyntheticFixturesPassed -eq 21 -and $fixture.ActualApprovalsGranted -eq 0) 'Synthetic fixture count or hold boundary'
$null=Manifest
$receipt=[ordered]@{
 Checkpoint='ENG-JEE-SUNDAY.3D.8C.7Q';Status='PILOT_TOOLING_VERIFIED_COLLECTION_BLOCKED';VerifiedAt=(Get-Date).ToString('o');ManifestSHA256=$ExpectedManifestSHA256;PriorAcceptedReceiptSHA256=$s.PriorAcceptedReceiptSHA256;PriorAuthorityChainVerified=17;PriorArtifactHashesVerified=375;Prior7PEvidenceFilesRegenerated=20;PilotRegeneratedFiles=$expected.Count;SyntheticFixturesPassed=21;PilotDrafts=5;ActualReviewerAssignments=0;ActualSubmissionsReceived=0;ApprovalGatesClosed=0;NewCapacityCredited=0;MinimumTechnicalShortfallStillOpen=91;HistoricalFailures=2;EligibilityAuthorized=$false;RuntimeSourceModified=$false;ProductionPromotion=$false;Final7QCheckpointCreated=$false
}
$receiptPath=Join-Path $scratch 'Pilot-Preflight-Receipt.json'
$receipt|ConvertTo-Json -Depth 6|Set-Content -LiteralPath $receiptPath -Encoding utf8NoBOM
Write-Host '[4/4] PASS - pilot tooling only; real reviewer assignment and evidence collection remain blocked.'
[pscustomobject]@{Status=$receipt.Status;Receipt=$receiptPath;ReceiptSHA256=(Hash $receiptPath);ManifestSHA256=$ExpectedManifestSHA256;PilotDrafts=5;SyntheticFixturesPassed=21;ActualReviewerAssignments=0;ActualSubmissionsReceived=0;ApprovalGatesClosed=0;NewCapacityCredited=0;MinimumTechnicalShortfallStillOpen=91;HistoricalFailures=2;Final7QCheckpointCreated=$false}|Format-List
exit 0
