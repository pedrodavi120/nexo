param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet('dictionary')]
    [string]$Command,

    [Parameter(Mandatory = $true, Position = 1)]
    [ValidateSet('diff')]
    [string]$Action,

    [Parameter(Mandatory = $true, Position = 2)]
    [string]$Current,

    [Parameter(Mandatory = $true, Position = 3)]
    [string]$Proposed,

    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$Options
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
New-Item -ItemType Directory -Force -Path 'build/classes' | Out-Null
$sources = Get-ChildItem -LiteralPath (Join-Path $root 'src/main/java') -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }

& javac --release 17 -Xlint:all -Werror -d 'build/classes' $sources
if ($LASTEXITCODE -ne 0) { Pop-Location; exit $LASTEXITCODE }
& java -cp 'build/classes' dev.voidstudio.nexo.Nexo $Command $Action $Current $Proposed @Options
$result = $LASTEXITCODE
Pop-Location
exit $result
