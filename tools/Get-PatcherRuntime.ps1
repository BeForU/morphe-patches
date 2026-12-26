# Keep the tool classpath independent of the patches being inspected.
param([string]$RuntimeDirectory = (Join-Path $PSScriptRoot '../patches/build/patcher-tools'))
$ErrorActionPreference = 'Stop'
$catalog = Get-Content -LiteralPath (Join-Path $PSScriptRoot '../gradle/libs.versions.toml') -Raw
$version = [regex]::Match($catalog, '(?m)^morphe-patcher\s*=\s*"([^"]+)"').Groups[1].Value
$jars = @(Get-ChildItem -LiteralPath $RuntimeDirectory -Filter '*.jar' -File -ErrorAction SilentlyContinue)
$patcher = @($jars | Where-Object Name -Like 'morphe-patcher-*.jar')
if (-not $version -or $patcher.Count -ne 1 -or $patcher[0].Name -ne "morphe-patcher-$version.jar") {
    throw "Run :patches:preparePatcherTools to prepare Morphe Patcher $version in $RuntimeDirectory."
}
[pscustomobject]@{
    Version = $version
    Classpath = $jars.FullName -join [IO.Path]::PathSeparator
    D8Arguments = @($jars | ForEach-Object { '--classpath'; $_.FullName })
}
