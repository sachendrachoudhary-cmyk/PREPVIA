& {
$ErrorActionPreference='Stop'
$Kit=(Get-Location).Path
$Root='D:\PREPVIA\02_Engineering_Checkpoints'
$Seal=Join-Path $Root 'ENG-RESUME-1S-20261219-223451-807e8d52\PREPVIA-ENG-1R1-Verified-SourceOnly-20261219-223451-807e8d52.zip'
$SealHash='5B2DB4C37DB9B71754B65E57F197B3128FB1B619840BF5F3D1829A37CA133C78'
function Hash([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
if((Hash $Seal)-ne$SealHash){throw 'Accepted seal mismatch'}
$inventory=@(Import-Csv -LiteralPath (Join-Path $Kit 'Artifact-Inventory-SHA256.csv'))
if($inventory.Count-ne200){throw 'Kit inventory count mismatch'}
$seen=@{}
foreach($r in $inventory){
    if($r.Path-notmatch'^[A-Za-z0-9._/-]+$' -or $r.Path.StartsWith('/') -or $r.Path-match'(^|/)(\.|\.\.)(/|$)' -or $seen.ContainsKey($r.Path)){throw 'Unsafe or duplicate inventory path'}
    $seen[$r.Path]=$true;$p=Join-Path $Kit $r.Path
    if((Get-Item -LiteralPath $p).Length-ne[long]$r.Bytes -or (Hash $p)-ne$r.SHA256){throw "Artifact mismatch: $($r.Path)"}
}
$stamp=(Get-Date -Format 'yyyyMMdd-HHmmss')+'-'+([guid]::NewGuid().ToString('N').Substring(0,8))
$work=Join-Path $Root "ENG-JEE-SUNDAY-3D7B-HOST-$stamp"
$classes=Join-Path $work 'Classes';$scratch=Join-Path $work 'SyntheticScratch'
if(Test-Path -LiteralPath $work){throw 'Unique directory already exists'}
New-Item -ItemType Directory -Path $classes,$scratch|Out-Null
$jbr='C:\Program Files\Android\Android Studio\jbr\bin'
$src=Join-Path $Kit 'Candidate-Delta\app\src'
$main=@(Get-ChildItem -LiteralPath (Join-Path $src 'main\java') -Filter '*.java' -Recurse -File | ForEach-Object FullName)
$checks=@(Get-ChildItem -LiteralPath (Join-Path $src 'test\java') -Filter '*Checks.java' -Recurse -File | ForEach-Object FullName)
$row=@(Import-Csv -LiteralPath (Join-Path $Kit 'Accepted-Source-Expected-Inventory.csv')|Where-Object Path -like '*/SundayExamSchedule.java')
if($row.Count-ne1){throw 'Accepted schedule ID missing'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip=[IO.Compression.ZipFile]::OpenRead($Seal)
try{
    $entry=@($zip.Entries|Where-Object {$_.FullName.Replace('\','/')-ceq$row[0].Path})
    if($entry.Count-ne1){throw 'Sealed schedule missing'}
    $f=Join-Path $work 'SundayExamSchedule.java';$reader=$entry[0].Open()
    try{$writer=[IO.File]::Open($f,[IO.FileMode]::CreateNew,[IO.FileAccess]::Write);try{$reader.CopyTo($writer)}finally{$writer.Dispose()}}finally{$reader.Dispose()}
}finally{$zip.Dispose()}
if((Hash $f)-ne$row[0].ExpectedSHA256){throw 'Sealed schedule hash mismatch'}
$main+=@($f)
& (Join-Path $jbr 'javac.exe') --release 17 -encoding UTF-8 -d $classes @main @checks
if($LASTEXITCODE-ne0){throw 'Host compile failed'}
$log=Join-Path $work 'Host-Cumulative-3D7B-Run.txt'
$suites=@(Get-Content -LiteralPath (Join-Path $Kit 'Verification\Host-Cumulative-3D7A-Run.txt')|Where-Object {$_-match'^SUITE '}|ForEach-Object{$_.Substring(6)})
$suites+=@('com.example.data.repository.JeeSundayStagedReceiptJournalChecks')
$blob=Join-Path $Kit 'Verification\SYNTHETIC-Main-Paper-V2.bin'
$blobHash=(Hash $blob).ToLowerInvariant();if($blobHash-ne'995deaecaab9340cf0fa5268821dd8b4d2518f4f019dce5f27ff97488282ef95'){throw 'Synthetic paper hash mismatch'}
$total=0
$results=@()
foreach($suite in $suites){
    "SUITE $suite"|Tee-Object -FilePath $log -Append
    $extra=@();if($suite-eq'com.example.data.repository.JeeTypedResponseChecks'){$extra=@($blob,$blobHash)}
    $out=@(& (Join-Path $jbr 'java.exe') "-Djava.io.tmpdir=$scratch" -cp $classes $suite @extra)
    $exit=$LASTEXITCODE;$out|Add-Content -LiteralPath $log
    if($exit-ne0){throw "Host suite failed: $suite"}
    $line=@($out|Where-Object{$_-match'^TOTAL (\d+)/(\d+) PASS$'})
    if($line.Count-ne1 -or $line[0]-notmatch'^TOTAL (\d+)/(\d+) PASS$' -or $Matches[1]-ne$Matches[2]){throw "Invalid total: $suite"}
    $n=[int]$Matches[1];$total+=$n
    $results+=[pscustomobject]@{Suite=$suite;Passed=$n}
    $line[0]
}
if($total-ne401){throw "Unexpected host total $total"}
$reference=@(Get-Content -LiteralPath (Join-Path $Kit 'Verification\Host-Cumulative-3D7B-Run.txt')|Where-Object {$_-match'^SUITE |^PASS |^TOTAL '})
$actual=@(Get-Content -LiteralPath $log|Where-Object {$_-match'^SUITE |^PASS |^TOTAL '})
if($actual.Count-ne$reference.Count -or (Compare-Object $reference $actual -SyncWindow 0)){throw 'Host exact evidence mismatch'}
$dir=Join-Path $scratch 'synthetic_restart_boundary';New-Item -ItemType Directory -Path $dir|Out-Null
$suite='com.example.data.repository.JeeSundayStagedReceiptJournalChecks'
$write=@(& (Join-Path $jbr 'java.exe') "-Djava.io.tmpdir=$scratch" -cp $classes $suite restart-write $dir)
if($LASTEXITCODE-ne0){throw 'Restart writer failed'}
$key=@($write|Where-Object{$_-like'PUBLIC_KEY=*'})[0].Substring(11)
$digest=@($write|Where-Object{$_-like'DIGEST=*'})[0].Substring(7)
$out=@(& (Join-Path $jbr 'java.exe') "-Djava.io.tmpdir=$scratch" -cp $classes $suite restart-read $dir $key $digest)
if($LASTEXITCODE-ne0 -or $out-notcontains'PROCESS_RESTART_READ_PASS'){throw 'Restart reader failed'}
if((Hash $Seal)-ne$SealHash -or (Hash $blob).ToLowerInvariant()-ne$blobHash){throw 'Accepted input changed'}
foreach($r in $inventory){if((Hash (Join-Path $Kit $r.Path))-ne$r.SHA256){throw 'Kit changed during run'}}
$receipt=Join-Path $work "PREPVIA-ENG-JEE-SUNDAY-3D7B-Host-Receipt-$stamp.json"
[ordered]@{Checkpoint='ENG-JEE-SUNDAY.3D.7B';Status='HOST_PASS';Expected=401;Passed=401;ExactHostIDsVerified=$true;ProcessRestartWriterExitReaderPass=$true;Suites=$results;AcceptedSourceSealSHA256=$SealHash;SealUnchanged=$true;KitUnchanged=$true;NoProductionPromotion=$true}|ConvertTo-Json -Depth 5|Set-Content -LiteralPath $receipt -Encoding UTF8
Write-Host "HOST 401/401 PASS; separate process restart PASS" -ForegroundColor Green
Write-Host "Host receipt: $receipt"
}
