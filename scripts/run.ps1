param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet('validate')]
    [string]$Action,

    [Parameter(Mandatory = $true, Position = 1)]
    [string]$DatasetPath
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
New-Item -ItemType Directory -Force -Path 'build/classes' | Out-Null
$sources = Get-ChildItem -LiteralPath (Join-Path $root 'src/main/java') -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }

& javac --release 17 -d 'build/classes' $sources
if ($LASTEXITCODE -ne 0) { Pop-Location; exit $LASTEXITCODE }
& java -cp 'build/classes' dev.voidstudio.nexo.Nexo $Action $DatasetPath
$result = $LASTEXITCODE
Pop-Location
exit $result
