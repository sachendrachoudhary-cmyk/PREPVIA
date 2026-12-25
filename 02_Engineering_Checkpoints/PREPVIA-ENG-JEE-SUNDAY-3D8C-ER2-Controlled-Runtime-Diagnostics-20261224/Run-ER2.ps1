[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$ExpectedManifestSHA256,
    [string]$PythonExe="$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe",
    [string]$GradleHome,
    [string]$JavaHome,
    [string]$Sdk,
    [string]$RobolectricDependencyRoot
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$manifest=Join-Path $PSScriptRoot 'Artifact-Inventory-SHA256.csv'
if ((Get-FileHash -LiteralPath $manifest -Algorithm SHA256).Hash -cne $ExpectedManifestSHA256) { throw 'Pinned ER2 manifest mismatch' }
$rows=@(Import-Csv -LiteralPath $manifest)
if (@($rows|Group-Object RelativePath|Where-Object Count -ne 1).Count -ne 0) { throw 'Duplicate paths' }
$all=@(Get-ChildItem -LiteralPath $PSScriptRoot -Force -Recurse)
if (@($all|Where-Object { $_.Attributes -band [IO.FileAttributes]::ReparsePoint }).Count -ne 0 -or @($all|Where-Object {!$_.PSIsContainer}).Count -ne ($rows.Count+1)) { throw 'Package file count / reparse point' }
foreach($r in $rows){
    if ($r.RelativePath -notmatch '^[A-Za-z0-9._/-]+$' -or $r.RelativePath -match '(^/|(^|/)\.\.?(/|$)|//)') { throw 'Unsafe manifest path' }
    $p=Join-Path $PSScriptRoot $r.RelativePath
    if ((Get-Item -LiteralPath $p).Length -ne [long]$r.Bytes -or (Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash -cne $r.SHA256) { throw "ER2 artifact mismatch: $($r.RelativePath)" }
}
if (!(Test-Path -LiteralPath $PythonExe -PathType Leaf)) { throw 'Trusted Python runtime unavailable; specify -PythonExe' }
$argsER2=@('-B',(Join-Path $PSScriptRoot 'ER2.py'),'--expected-manifest',$ExpectedManifestSHA256)
if ($GradleHome) {$argsER2+=@('--gradle-home',$GradleHome)}
if ($JavaHome) {$argsER2+=@('--java-home',$JavaHome)}
if ($Sdk) {$argsER2+=@('--sdk',$Sdk)}
if ($RobolectricDependencyRoot) {$argsER2+=@('--robolectric-dependency-root',$RobolectricDependencyRoot)}
& $PythonExe @argsER2
$code=$LASTEXITCODE
exit $code
