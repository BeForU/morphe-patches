# Build the current checkout independently

`Build-Standalone.ps1` builds the complete local source tree and exports the
catalog from the resulting bundle. It does not fetch the Hoodles repository or
read an upstream patches release bundle. A failed full-source build or catalog
export stops the build instead of falling back to a release overlay. It also
runs the reminder coordinator tests and reports the temporary output paths.

Use JDK 21, a JDK 17 toolchain, Android SDK platform 36 and the Gradle 9.7.1
wrapper. The default build resolves the Morphe Gradle plugin 2.3.1 from the
Gradle Plugin Portal and Patcher 2.9.1 and the patch libraries 2.4.1 from
Maven Central. Add `-PublicSourceDependencies` to build those three projects
from pinned Git commits. Both paths also use Google Maven and JitPack.
Neither needs GitHub Packages credentials.

```powershell
./tools/upstream-sync/Build-Standalone.ps1 `
    -JdkHome 'C:/path/to/jdk-21' `
    -Java17Home 'C:/path/to/jdk-17' `
    -AndroidSdk 'C:/path/to/Android/Sdk'
```

The version comes from `gradle.properties`. The current working tree is built,
including uncommitted changes. The script stages a bundle and catalog only; it
does not publish them, update `patches-bundle.json`, or check an APK. Before a
distribution update, validate the actual bundle against an original APK and
verify that the bundle, catalog, source version, and Manager endpoint agree.
Code generation and bundle compilation run as separate Gradle invocations so
generated Pairip extension projects are discovered during configuration.
On Windows, `codegen` requests case-sensitive storage only if two stub names
in the same app differ solely by case.

The build runs `:patches:preparePatcherTools` to place Patcher and its runtime
dependencies in `patches/build/patcher-tools`. The catalog exporter loads the
finished bundle on this classpath and checks its declared Patcher version.
Use this same directory for the Instagram and Duolingo APK validators.
