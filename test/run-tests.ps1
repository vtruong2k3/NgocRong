$ErrorActionPreference = 'Stop'
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$qaRoot = Join-Path $projectRoot 'build\qa-tests'
$mainClasses = Join-Path $qaRoot 'classes'
$testClasses = Join-Path $qaRoot 'test-classes'
New-Item -ItemType Directory -Force -Path $mainClasses, $testClasses | Out-Null

$classpath = (Get-ChildItem (Join-Path $projectRoot 'lib') -Filter '*.jar' |
    ForEach-Object { $_.FullName }) -join ';'
$mainSourceArgs = Get-ChildItem (Join-Path $projectRoot 'src') -Recurse -Filter '*.java' |
    ForEach-Object { '"' + ($_.FullName -replace '\\', '/') + '"' }
$testSourceArgs = Get-ChildItem $PSScriptRoot -Recurse -Filter '*.java' |
    ForEach-Object { '"' + ($_.FullName -replace '\\', '/') + '"' }
$mainArgFile = Join-Path $qaRoot 'main-sources.txt'
$testArgFile = Join-Path $qaRoot 'test-sources.txt'
Set-Content -Path $mainArgFile -Value $mainSourceArgs -Encoding ascii
Set-Content -Path $testArgFile -Value $testSourceArgs -Encoding ascii

javac --release 17 -encoding UTF-8 -cp $classpath -processorpath $classpath -d $mainClasses "@$mainArgFile"
if ($LASTEXITCODE -ne 0) { throw "Production compilation failed with exit code $LASTEXITCODE" }
javac --release 17 -proc:none -encoding UTF-8 -cp "$mainClasses;$classpath" -d $testClasses "@$testArgFile"
if ($LASTEXITCODE -ne 0) { throw "Test compilation failed with exit code $LASTEXITCODE" }
java -ea -cp "$testClasses;$mainClasses;$classpath" TestSuite
if ($LASTEXITCODE -ne 0) { throw "Test suite failed with exit code $LASTEXITCODE" }
