$ErrorActionPreference = 'Stop'
$Downloads = Join-Path $env:USERPROFILE 'Downloads'
$Project = Join-Path $Downloads 'PREPVIA-Sunday-Dev-20261208-175609'
$Root = Join-Path $Downloads 'PREPVIA-Launch-Backups'
$Evidence = Join-Path $Root ('L10A4-Runtime-Inventory-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
$TestName = 'PrepviaRuntimeAcademicInventoryTest.kt'
$InputTest = Join-Path $PSScriptRoot $TestName
$Destination = Join-Path $Project ('app\src\test\java\com\example\' + $TestName)
$TestHash = 'B283C04356A733E335F1D1F984DA48971A7024277C3D47FB8A034C187E5B8382'
$Baseline = Join-Path $Root 'L02F-AcademicUpgrade-Baseline-20261213-152215'
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:GRADLE_USER_HOME = Join-Path $env:LOCALAPPDATA 'PREPVIA-C8-Restore-8d464dc4d86f\gradle-home'
foreach ($p in @($Project,$Baseline,$InputTest,$env:JAVA_HOME,$env:ANDROID_HOME,$env:GRADLE_USER_HOME)) {
    if (!(Test-Path -LiteralPath $p)) { throw "Missing prerequisite: $p" }
}
if ((Get-FileHash -LiteralPath $InputTest).Hash -ne $TestHash) { throw 'Diagnostic test hash mismatch.' }
if (Test-Path -LiteralPath $Destination) { throw 'Diagnostic test destination already exists. No overwrite.' }
$Anchors = @{
'app\src\main\java\com\example\data\repository\TeachingEngineRepository.kt' = 'D1FCAB6F87388507A3F71A15F8EB1B6507B51AF377F82BA5741803F850957D86'
'app\src\main\java\com\example\data\local\Daos.kt' = 'F423446B597B5670DB22087B61896C1DE8594D6BC4F67E40A4E4D6BF5CDC56AA'
'app\src\main\java\com\example\data\model\Models.kt' = 'DEA83A814031832E12F152149E90BE19AC3E40438B40ADC6F967ED3D3806C2E0'
'app\build.gradle.kts' = '62D6E17BE85ED9BE888AE14604AD3187CC5AE695331BA8F429819310B428715B'
}
foreach ($r in $Anchors.Keys) {
    if ((Get-FileHash -LiteralPath (Join-Path $Project $r)).Hash -ne $Anchors[$r]) { throw "Source baseline mismatch: $r" }
}
function Get-SourceInventory {
    Get-ChildItem -LiteralPath (Join-Path $Project 'app\src') -File -Recurse -Force | ForEach-Object {
        [pscustomobject]@{ Path = $_.FullName.Substring($Project.Length + 1); SHA256 = (Get-FileHash -LiteralPath $_.FullName).Hash }
    } | Sort-Object Path
}
$Before = @(Get-SourceInventory)
if (Test-Path -LiteralPath $Evidence) { throw 'Evidence directory already exists.' }
New-Item -ItemType Directory -Path $Evidence | Out-Null
$Before | Export-Csv -LiteralPath (Join-Path $Evidence 'Source-Before.csv') -NoTypeInformation
Copy-Item -LiteralPath $InputTest -Destination (Join-Path $Evidence $TestName)
$ExitCode = -1
$Owned = $false
$Clean = $false
$OldLocation = Get-Location
try {
    Copy-Item -LiteralPath $InputTest -Destination $Destination
    $Owned = $true
    if ((Get-FileHash -LiteralPath $Destination).Hash -ne $TestHash) { throw 'Copied test hash mismatch.' }
    Set-Location -LiteralPath $Project
    Write-Host 'L.10A.4: executing isolated in-memory inventory test' -ForegroundColor Cyan
    $ErrorActionPreference = 'Continue'
    & .\gradlew.bat :app:testDebugUnitTest --tests 'com.example.PrepviaRuntimeAcademicInventoryTest' --offline --console=plain -PPREPVIA_DEV_BUILD=true -PPREPVIA_GOOGLE_SIGN_IN_ENABLED=true -PPREPVIA_FIREBASE_PROJECT_ID=prepvia-9f238 '-PPREPVIA_COUPON_TEST_PUBLIC_KEY=' 2>&1 | Tee-Object -FilePath (Join-Path $Evidence 'Gradle-Inventory.log')
    $ExitCode = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    $XmlPath = Join-Path $Project 'app\build\test-results\testDebugUnitTest\TEST-com.example.PrepviaRuntimeAcademicInventoryTest.xml'
    if ($ExitCode -ne 0) { throw "Gradle failed ($ExitCode). See log." }
    if (!(Test-Path -LiteralPath $XmlPath)) { throw 'Inventory test XML missing.' }
    Copy-Item -LiteralPath $XmlPath -Destination (Join-Path $Evidence 'Inventory-Test.xml')
    [xml]$Xml = Get-Content -LiteralPath $XmlPath -Raw -Encoding UTF8
    $Suite = $Xml.testsuite
    if ([int]$Suite.tests -ne 1 -or [int]$Suite.failures -ne 0 -or [int]$Suite.errors -ne 0 -or [int]$Suite.skipped -ne 0) { throw 'Inventory test did not pass.' }
    $Stdout = $Suite.SelectSingleNode('system-out').InnerText
    $Rows = @($Stdout -split '\r?\n' | Where-Object { $_ -match '^(AUDIT_BEGIN|AUDIT_END|TOTAL|COURSE|SUBJECT(?:_HEADER|_STATUS|_TYPE|_DIFFICULTY)?|CHAPTER(?:_HEADER)?|CONCEPT(?:_HEADER)?|QUESTION_STRUCTURE_FLAG|DUPLICATE_PROMPT_CANDIDATE|ORPHAN)\t' })
    if (@($Rows | Where-Object { $_ -match '^AUDIT_END\tCOMPLETED$' }).Count -ne 1) { throw 'Inventory completion marker missing.' }
    $Rows | Set-Content -LiteralPath (Join-Path $Evidence 'Academic-Runtime-Inventory.tsv') -Encoding UTF8
    $Rows | Where-Object { $_ -match '^(TOTAL|SUBJECT|ORPHAN)\t' } | ForEach-Object { Write-Host $_ }
} finally {
    $ErrorActionPreference = 'Stop'
    Set-Location $OldLocation
    if ($Owned -and (Test-Path -LiteralPath $Destination)) {
        if ((Get-FileHash -LiteralPath $Destination).Hash -eq $TestHash) { Remove-Item -LiteralPath $Destination }
        else { Write-Warning 'Temporary test changed; retained for manual review.' }
    }
    $After = @(Get-SourceInventory)
    $After | Export-Csv -LiteralPath (Join-Path $Evidence 'Source-After.csv') -NoTypeInformation
    $Diff = @(Compare-Object $Before $After -Property Path,SHA256)
    $Clean = $Diff.Count -eq 0
    if (!$Clean) { $Diff | Format-Table; Write-Warning 'Source stability check failed.' }
    Write-Host "Source restored and stable: $Clean"
    Write-Host "Evidence: $Evidence"
}
if (!$Clean) { throw 'Source stability failed; do not proceed.' }
Write-Host 'L.10A.4 INVENTORY EXECUTION PASS - academic quality acceptance pending' -ForegroundColor Green
Write-Host 'Upload Academic-Runtime-Inventory.tsv and paste the final console output.'
