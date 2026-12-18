$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
Remove-Item -LiteralPath 'build' -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path 'build/classes' | Out-Null

$mainSources = Get-ChildItem -LiteralPath (Join-Path $root 'src/main/java') -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }
$testSources = Get-ChildItem -LiteralPath (Join-Path $root 'src/test/java') -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }

& javac --release 17 -Xlint:all -Werror -d 'build/classes' $mainSources $testSources
if ($LASTEXITCODE -ne 0) { Pop-Location; exit $LASTEXITCODE }
& java -ea -cp 'build/classes' dev.voidstudio.nexo.NexoTest
if ($LASTEXITCODE -ne 0) { Pop-Location; exit $LASTEXITCODE }
Pop-Location
Write-Output 'Nexo checks passed.'
