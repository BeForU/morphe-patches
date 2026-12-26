<#
Historical release overlay for a matching Patcher API. Run :patches:preparePatcherTools first.
Requires JDK 21, Android SDK platform 36, and a Gradle 9.7.1
distribution (for its Kotlin 2.4.0 compiler). The pinned upstream
bundle supplies unchanged patches, shared libraries and embedded extensions.
All local Duolingo patches, MicroG integration, and compatibility data replace their upstream
classes before DEX is regenerated, so Manager loads one consistent source.
The normal full-project build remains .\gradlew.bat :patches:buildAndroid.
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$JdkHome,
    [Parameter(Mandatory)][string]$AndroidSdk,
    [Parameter(Mandatory)][string]$GradleHome,
    [string]$BundleVersion,
    [string]$OutputPath,
    [string]$RuntimeDirectory = (Join-Path $PSScriptRoot '../../patches/build/patcher-tools'),
    [string]$R8Jar,
    [string]$UpstreamBundle,
    [string]$CatalogPath
)
$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$upstream = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'upstream.json') -Raw | ConvertFrom-Json
if ($upstream.version -notmatch '^\d+\.\d+\.\d+$') { throw 'Invalid pinned upstream version.' }
if (-not $upstream.download_url -or -not $upstream.sha256) {
    throw 'This upstream main commit has no matching public release bundle. Use the full source Gradle build.'
}
if (-not $BundleVersion) {
    $BundleVersion = (Get-Content -LiteralPath (Join-Path $repo 'patches-bundle.json') -Raw | ConvertFrom-Json).version
}
if ($BundleVersion -notmatch ('^' + [regex]::Escape($upstream.version) + '-mod\.[1-9]\d*$')) {
    throw "Bundle version must be $($upstream.version)-mod.REVISION, with a positive revision."
}
$compatibilitySource = Get-Content -LiteralPath (Join-Path $repo 'patches/src/main/kotlin/hoodles/morphe/compatibility/Constants.kt') -Raw
$duolingoCompatibility = [regex]::Match($compatibilitySource, '(?sm)^\s*val\s+DUOLINGO\s*=\s*Compatibility\((.*?)(?=^\s*val\s+\w+\s*=|\z)')
$duolingoTargets = [regex]::Matches($duolingoCompatibility.Groups[1].Value, '\bAppTarget\(\s*(?:version\s*=\s*)?"([^"\r\n]+)"')
if (-not $duolingoCompatibility.Success -or $duolingoTargets.Count -eq 0) { throw 'Could not identify the Duolingo target versions.' }
$appVersion = ($duolingoTargets | ForEach-Object { $_.Groups[1].Value }) -join ', '
if (-not $OutputPath) { $OutputPath = Join-Path $repo "dist/patches-$BundleVersion.mpp" }
$work = Join-Path ([IO.Path]::GetTempPath()) ('duolingo-patches-build-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $work | Out-Null
function Invoke-Checked([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Executable exited with $LASTEXITCODE" }
}
function Get-Asset([string]$Existing, [string]$Name, [string]$Url, [string]$Sha256) {
    $target = if ($Existing) { (Resolve-Path -LiteralPath $Existing).Path } else { Join-Path $work $Name }
    if (-not $Existing) { Invoke-WebRequest -Uri $Url -OutFile $target }
    if ((Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash -ne $Sha256) {
        throw "Unexpected SHA256 for $Name. Refusing an unverified build dependency."
    }
    return $target
}
$executableSuffix = if ([Environment]::OSVersion.Platform -eq [PlatformID]::Win32NT) { '.exe' } else { '' }
$java = Join-Path $JdkHome "bin/java$executableSuffix"
$javac = Join-Path $JdkHome "bin/javac$executableSuffix"
$jar = Join-Path $JdkHome "bin/jar$executableSuffix"
$androidJar = Join-Path $AndroidSdk 'platforms/android-36/android.jar'
foreach ($required in @($java, $javac, $jar, $androidJar)) {
    if (-not (Test-Path -LiteralPath $required)) { throw "Missing prerequisite: $required" }
}
$runtime = & (Join-Path $PSScriptRoot '../Get-PatcherRuntime.ps1') $RuntimeDirectory
$d8 = Get-Asset $R8Jar 'r8-9.4.34.jar' 'https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.4.34/r8-9.4.34.jar' '3a358220d5d33623543080e9b34841d1d20f708683c1504926f8cf77e9884695'
$UpstreamBundle = Get-Asset $UpstreamBundle "patches-$($upstream.version).mpp" $upstream.download_url $upstream.sha256
# The manifest controls fingerprint and resource behavior for the entire bundle.
# Never relabel older compiled patches with the new API version.
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::OpenRead($UpstreamBundle)
try {
    $reader = [IO.StreamReader]::new($archive.GetEntry('META-INF/MANIFEST.MF').Open())
    try { $manifestText = $reader.ReadToEnd() } finally { $reader.Dispose() }
    $target = [regex]::Match($manifestText, '(?m)^Patcher-Version: (\S+)').Groups[1].Value
    if ($target -ne $runtime.Version) {
        throw "Upstream targets Patcher $target. Build from source for Patcher $($runtime.Version)."
    }
} finally { $archive.Dispose() }
# The compiler expects a .jar suffix for classpath entries.
$upstreamJar = Join-Path $work 'upstream.jar'
Copy-Item -LiteralPath $UpstreamBundle -Destination $upstreamJar
$compilerJars = @(Get-ChildItem -LiteralPath (Join-Path $GradleHome 'lib') -Filter '*.jar' | Select-Object -ExpandProperty FullName)
if (-not ($compilerJars | Where-Object { [IO.Path]::GetFileName($_) -eq 'kotlin-compiler-embeddable-2.4.0.jar' })) {
    throw 'GradleHome must contain the Kotlin 2.4.0 compiler (Gradle 9.7.1).'
}
$compilerClasspath = $compilerJars -join [IO.Path]::PathSeparator
$extensionClasses = Join-Path $work 'extension-classes'
$extensionDex = Join-Path $work 'extension-dex'
$resources = Join-Path $work 'resources'
$patchDex = Join-Path $work 'patch-dex'
New-Item -ItemType Directory -Path $extensionClasses, $extensionDex, "$resources/extensions", $patchDex | Out-Null
$extensionSources = @(Get-ChildItem (Join-Path $repo 'extensions/duolingo/src/main/java') -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName)
Invoke-Checked $javac (@('--release', '17', '-classpath', $androidJar, '-d', $extensionClasses) + $extensionSources)
$extensionJar = Join-Path $work 'extension.jar'
Invoke-Checked $jar @('--create', '--file', $extensionJar, '--date=2026-10-22T00:00:00Z', '-C', $extensionClasses, '.')
Invoke-Checked $java @('-cp', $d8, 'com.android.tools.r8.D8', '--release', '--min-api', '26', '--lib', $androidJar, '--output', $extensionDex, $extensionJar)
Copy-Item -LiteralPath "$extensionDex/classes.dex" -Destination "$resources/extensions/duolingo.mpe"
$kotlinSources = @(Get-ChildItem (Join-Path $repo 'patches/src/main/kotlin/hoodles/morphe/patches/duolingo') -Recurse -Filter '*.kt' | Sort-Object FullName | Select-Object -ExpandProperty FullName)
$kotlinSources += @(Get-ChildItem (Join-Path $repo 'patches/src/main/kotlin/hoodles/morphe/patches/all/microg') -Recurse -Filter '*.kt' | Sort-Object FullName | Select-Object -ExpandProperty FullName)
$kotlinSources += @(Get-ChildItem (Join-Path $repo 'patches/src/main/kotlin/hoodles/morphe/patches/instagram') -Recurse -File -Filter '*.kt' | Sort-Object FullName | Select-Object -ExpandProperty FullName)
$kotlinSources += Join-Path $repo 'patches/src/main/kotlin/hoodles/morphe/compatibility/Constants.kt'
$kotlinSources += Join-Path $repo 'patches/src/main/kotlin/hoodles/morphe/util/FingerprintUtils.kt'
$overlayJar = Join-Path $work 'duolingo-overlay.jar'
$compileClasspath = @($upstreamJar, $runtime.Classpath) -join [IO.Path]::PathSeparator
Invoke-Checked $java (@('-cp', $compilerClasspath, 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect', '-jvm-target', '17', '-module-name', 'duolingo_overlay', "-Xfriend-paths=$upstreamJar", '-classpath', $compileClasspath, '-d', $overlayJar) + $kotlinSources)
# Copy the official JVM classes/resources while dropping every superseded class
# and the old root DEX. Never merge two DEX files containing the same classes.
$patchJar = Join-Path $work 'patch.jar'
$merged = [IO.Compression.ZipFile]::Open($patchJar, [IO.Compression.ZipArchiveMode]::Create)
try {
    foreach ($inputArchive in @($upstreamJar, $overlayJar)) {
        $archive = [IO.Compression.ZipFile]::OpenRead($inputArchive)
        try {
            foreach ($entry in $archive.Entries) {
                $name = $entry.FullName
                if ($name.EndsWith('/') -or $name -in @('META-INF/MANIFEST.MF', 'META-INF/morphe/patch-classes')) { continue }
                if ($inputArchive -eq $upstreamJar -and (
                    $name -match '^classes[0-9]*\.dex$' -or
                    $name.StartsWith('hoodles/morphe/patches/duolingo/') -or
                    $name.StartsWith('hoodles/morphe/patches/all/microg/') -or
                    $name.StartsWith('hoodles/morphe/patches/instagram/') -or
                    $name -eq 'hoodles/morphe/util/FingerprintUtilsKt.class' -or
                    $name.StartsWith('hoodles/morphe/compatibility/') -or
                    $name -match '^META-INF/[^/]+\.(SF|RSA|DSA)$'
                )) { continue }
                $copy = $merged.CreateEntry($name, [IO.Compression.CompressionLevel]::Optimal)
                $copy.LastWriteTime = [DateTimeOffset]::Parse('2026-10-22T00:00:00Z')
                $sourceStream = $entry.Open()
                $targetStream = $copy.Open()
                try { $sourceStream.CopyTo($targetStream) }
                finally { $sourceStream.Dispose(); $targetStream.Dispose() }
            }
        }
        finally { $archive.Dispose() }
    }
}
finally { $merged.Dispose() }
Invoke-Checked $jar @('--update', '--file', $patchJar, '--date=2026-10-22T00:00:00Z', '-C', $resources, '.')
# The original libraries and extensions are included; Patcher, SMALI and Kotlin
# are supplied by Manager, as in the upstream bundle.
# Embedded extensions may themselves contain .dex resources. Give D8 only JVM
# classes, retaining those resources unchanged in the final bundle.
$classesJar = Join-Path $work 'classes.jar'
$classOutput = [IO.Compression.ZipFile]::Open($classesJar, [IO.Compression.ZipArchiveMode]::Create)
$classInput = [IO.Compression.ZipFile]::OpenRead($patchJar)
try {
    foreach ($entry in $classInput.Entries) {
        if (-not $entry.FullName.EndsWith('.class')) { continue }
        $copy = $classOutput.CreateEntry($entry.FullName, [IO.Compression.CompressionLevel]::Optimal)
        $copy.LastWriteTime = [DateTimeOffset]::Parse('2026-10-22T00:00:00Z')
        $sourceStream = $entry.Open()
        $targetStream = $copy.Open()
        try { $sourceStream.CopyTo($targetStream) }
        finally { $sourceStream.Dispose(); $targetStream.Dispose() }
    }
}
finally { $classInput.Dispose(); $classOutput.Dispose() }
Invoke-Checked $java (@('-cp', $d8, 'com.android.tools.r8.D8', '--release', '--min-api', '26', '--lib', $androidJar, '--output', $patchDex) + $runtime.D8Arguments + $classesJar)
$manifest = Join-Path $work 'MANIFEST.MF'
@"
Name: Hoodles Morphe Patches (Modded)
Description: Hoodles $($upstream.version) patches with updated Duolingo $appVersion and local reminder fallback
Version: $BundleVersion
Timestamp: 1792627200000
Source: https://github.com/BeForU/morphe-patches
Author: Hoo-dles, BeForU
Contact: https://github.com/BeForU/morphe-patches/issues
Website: https://github.com/BeForU/morphe-patches
License: GPLv3
Patcher-Version: $($runtime.Version)

"@ | Set-Content -LiteralPath $manifest -Encoding ascii
Invoke-Checked $jar @('--update', '--file', $patchJar, '--manifest', $manifest, '--date=2026-10-22T00:00:00Z', '-C', $patchDex, '.')
# Normalize compiler-created ZIP timestamps as well as resources for reproducibility.
$normalized = Join-Path $work 'normalized'
New-Item -ItemType Directory -Path $normalized | Out-Null
Push-Location $normalized
try { Invoke-Checked $jar @('--extract', '--file', $patchJar) }
finally { Pop-Location }
$finalJar = Join-Path $work 'bundle.mpp'
Invoke-Checked $jar @('--create', '--file', $finalJar, '--manifest', "$normalized/META-INF/MANIFEST.MF", '--date=2026-10-22T00:00:00Z', '-C', $normalized, '.')
New-Item -ItemType Directory -Path ([IO.Path]::GetDirectoryName([IO.Path]::GetFullPath($OutputPath))) -Force | Out-Null
Copy-Item -LiteralPath $finalJar -Destination $OutputPath
if ($CatalogPath) {
    # Describe the classes actually loaded from this bundle. Reusing a previous
    # release's catalog would silently omit newly added upstream patches.
    & (Join-Path $PSScriptRoot 'Export-Catalog.ps1') -JdkHome $JdkHome -GradleHome $GradleHome -BundlePath $OutputPath -OutputPath $CatalogPath -ExpectedVersion $BundleVersion -RuntimeDirectory $RuntimeDirectory
}
Get-FileHash -LiteralPath $OutputPath -Algorithm SHA256
Write-Output "Bundle: $OutputPath"
Write-Output "Build intermediates: $work"
