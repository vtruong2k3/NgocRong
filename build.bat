@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"

echo ============================================
echo   Building NRO_BLACK_GOKU (Java 17 target)
echo ============================================

set "JAR_EXE="
for /f "delims=" %%i in ('where jar 2^>nul') do if not defined JAR_EXE set "JAR_EXE=%%i"
if not defined JAR_EXE if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jar.exe" set "JAR_EXE=%JAVA_HOME%\bin\jar.exe"
if not defined JAR_EXE if exist "C:\Program Files\Java\latest\jdk-21\bin\jar.exe" set "JAR_EXE=C:\Program Files\Java\latest\jdk-21\bin\jar.exe"
if not defined JAR_EXE if exist "D:\Java\bin\jar.exe" set "JAR_EXE=D:\Java\bin\jar.exe"

if not defined JAR_EXE (
    echo [ERROR] Khong tim thay jar.exe. Vui long cai JDK hoac dat JAVA_HOME.
    pause
    exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ErrorActionPreference = 'Stop';" ^
  "if (Test-Path 'build\classes') { Remove-Item 'build\classes\*' -Recurse -Force };" ^
  "New-Item -ItemType Directory -Force -Path 'build\classes', 'dist\lib', 'build\tmp' | Out-Null;" ^
  "$libs = (Get-ChildItem 'lib\*.jar' | ForEach-Object { $_.FullName -replace '\\','/' }) -join ';';" ^
  "$sources = Get-ChildItem 'src' -Recurse -Filter '*.java' | ForEach-Object { ($_.FullName -replace '\\','/') };" ^
  "$argFile = 'build\tmp\javac_args.txt';" ^
  "$lines = @('-encoding', 'UTF-8', '--release', '17', '-cp', \"`\"$libs`\"\", '-processorpath', \"`\"$libs`\"\", '-d', '\"build/classes\"') + ($sources | ForEach-Object { \"`\"$_`\"\" });" ^
  "[System.IO.File]::WriteAllLines($argFile, $lines, (New-Object System.Text.UTF8Encoding($false)));" ^
  "& javac \"@$argFile\";" ^
  "if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE };" ^
  "Copy-Item 'lib\*.jar' 'dist\lib\' -Force;" ^
  "$cpJars = Get-ChildItem 'dist\lib\*.jar' | ForEach-Object { 'lib/' + $_.Name };" ^
  "$raw = @('Manifest-Version: 1.0', 'Main-Class: server.ServerManager', ('Class-Path: ' + ($cpJars -join ' ')), '');" ^
  "$wrapped = [System.Collections.Generic.List[string]]::new();" ^
  "foreach ($l in $raw) { if ($l.Length -le 70) { $wrapped.Add($l) } else { $wrapped.Add($l.Substring(0,70)); $p=70; while ($p -lt $l.Length) { $n=[Math]::Min(69, $l.Length-$p); $wrapped.Add(' ' + $l.Substring($p,$n)); $p+=$n } } };" ^
  "$mf = 'build\tmp\MANIFEST.MF';" ^
  "[System.IO.File]::WriteAllLines($mf, $wrapped, (New-Object System.Text.UTF8Encoding($false)));" ^
  "& '%JAR_EXE%' cfm 'dist\NgocRongOnline.jar' $mf -C 'build\classes' .;" ^
  "if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE };" ^
  "Remove-Item 'build\tmp' -Recurse -Force;"

if errorlevel 1 (
    echo [ERROR] Build that bai!
    pause
    exit /b 1
)

echo [OK] Build thanh cong: dist\NgocRongOnline.jar
pause
