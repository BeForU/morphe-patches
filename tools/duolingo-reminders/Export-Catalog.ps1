<#
Export the public patch catalog from an already built Manager bundle.
Works on Windows and Linux with JDK 21 and Gradle 9.7.1's Kotlin 2.4.0 compiler.
Run :patches:preparePatcherTools first to resolve the project's Patcher runtime.
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$JdkHome,
    [Parameter(Mandatory)][string]$GradleHome,
    [Parameter(Mandatory)][string]$BundlePath,
    [Parameter(Mandatory)][string]$OutputPath,
    [Parameter(Mandatory)][string]$ExpectedVersion,
    [string]$RuntimeDirectory = (Join-Path $PSScriptRoot '../../patches/build/patcher-tools')
)
$ErrorActionPreference = 'Stop'
$executableSuffix = if ([Environment]::OSVersion.Platform -eq [PlatformID]::Win32NT) { '.exe' } else { '' }
$java = Join-Path $JdkHome "bin/java$executableSuffix"
if (-not (Test-Path -LiteralPath $java)) { throw "Missing prerequisite: $java" }
$bundle = (Resolve-Path -LiteralPath $BundlePath).Path
$compilerJars = @(Get-ChildItem -LiteralPath (Join-Path $GradleHome 'lib') -Filter '*.jar' | Select-Object -ExpandProperty FullName)
if (-not ($compilerJars | Where-Object { [IO.Path]::GetFileName($_) -eq 'kotlin-compiler-embeddable-2.4.0.jar' })) {
    throw 'GradleHome must contain the Kotlin 2.4.0 compiler (Gradle 9.7.1).'
}
$compilerClasspath = $compilerJars -join [IO.Path]::PathSeparator
$work = Join-Path ([IO.Path]::GetTempPath()) ('duolingo-catalog-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $work | Out-Null
function Invoke-Checked([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Executable exited with $LASTEXITCODE" }
}
try {
    $runtime = (& (Join-Path $PSScriptRoot '../Get-PatcherRuntime.ps1') $RuntimeDirectory).Classpath
    $catalogJar = Join-Path $work 'catalog.jar'
    Invoke-Checked $java @('-cp', $compilerClasspath, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-classpath', $runtime, '-d', $catalogJar, (Join-Path $PSScriptRoot 'Catalog.kt'))
    $catalogClasspath = @($runtime, $catalogJar) -join [IO.Path]::PathSeparator
    Invoke-Checked $java @('-cp', $catalogClasspath, 'CatalogKt', $bundle, [IO.Path]::GetFullPath($OutputPath), $ExpectedVersion)
}
finally {
    # The folder is a dedicated newly created temporary directory owned by this run.
    $resolvedWork = (Resolve-Path -LiteralPath $work).Path
    $resolvedTemp = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).Path.TrimEnd([IO.Path]::DirectorySeparatorChar)
    if ([IO.Path]::GetDirectoryName($resolvedWork) -ne $resolvedTemp -or [IO.Path]::GetFileName($resolvedWork) -notmatch '^duolingo-catalog-[0-9a-f-]{36}$') {
        throw "Refusing to clean up an unexpected path: $resolvedWork"
    }
    Remove-Item -LiteralPath $resolvedWork -Recurse -Force
}
