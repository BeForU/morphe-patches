# Bundle validation — 2026-12-26

## Duolingo 6.109.5 / 1.47.0-mod.13

- The full source bundle targets Morphe Patcher 2.9.1 and contains 81 patches.
  Its SHA-256 is
  `d4edcc21836884eec51c4c1d30152469f182b46518fe60d65904bec98c36a327`.
- The original 6.109.5 base APK matched the SHA-256 recorded below. All five
  Duolingo patches and MicroG applied together for SUPER and MAX. Each run
  passed the reminder hook and Firebase identity bytecode audits, and the
  loaded metadata matched the distribution catalog.
- Eight reminder coordinator scenarios passed during the full build.
  Installation and behavior on an Android device were not tested.

## Morphe Patcher 2.9.1 / temporary 6.108.3 build

This was a local experimental bundle labeled 1.47.0-mod.12, SHA-256
`3128f1412bc303c7b1b7fb124ab1a2396486590cb09dd9b28e8e64fdb2eb12be`.
The published 1.47.0-mod.12 bundle is the 6.109.5 release documented below.

- Patcher 2.9.1 loaded 81 public patches from the full Android bundle.
  Both the Maven build and the build from pinned public sources produced
  the same catalog. The eight coordinator regression scenarios passed.
- The original Duolingo 6.108.3 base APK matched the SHA-256 recorded below.
  All five Duolingo patches and MicroG applied together for SUPER and MAX.
  Each run produced 14 DEX files and a resource APK. Both passed the
  reminder hook and Firebase identity bytecode audits. The loaded metadata
  matched that temporary bundle’s catalog in both runs.
- Repeating SUPER with the JVM host extracted from the official
  [Manager 2.12.0 APK](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.12.0)
  produced 14 byte-for-byte identical DEX files.
- The [Instagram checks](../instagram-guide/README.md#validation) covered
  both supported versions. Installation and device behavior remain untested
  for this bundle.

## Duolingo 6.109.5 / 1.47.0-mod.12

- The supplied Duolingo 6.109.5 (2520) APKM SHA-256 is
  `c320b9513a36356ace766a85723a9e4678461ddf98e67ce6de69b3205e0a17eb`,
  matching APKMirror's published value. Its base APK SHA-256 is
  `15abfe30b4b055e491fc2800a959cf54c2591cfeec26f29d8c93bc72fbe18b10`.
  APK signature verification succeeded with certificate SHA-256
  `1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731`,
  the same certificate verified for the earlier original APK.
- `dist/patches-1.47.0-mod.12.mpp` SHA-256 is
  `2722a4204d932203b84ba311aed1e7aed5a4f80c2fd2804f949bb34412af6128`.
  The complete checkout was built using pinned public Morphe tooling sources,
  without an upstream Hoodles patch bundle. The resulting catalog contains
  81 patches, including the mod.11 Instagram patches. Eight reminder
  coordinator scenarios passed.
- Manager 2.0.0's JVM patcher applied all five Duolingo patches and
  MicroG together to the supplied base for SUPER and MAX. Each run serialized
  35 DEX files and rebuilt resources. Reminder hook and Firebase identity
  bytecode audits passed for both. Both loaded catalogs match the distribution
  metadata. Existing fingerprints worked on this APK, so the Duolingo source
  change updates its declared compatibility version.
- No Android device was connected. Actual app startup, login, server-side
  Premium/MAX functions and notification delivery were not tested. The previous
  local notification background-service limitation below remains.

## Duolingo 6.108.3 / 1.47.0-mod.10

- The supplied Duolingo 6.108.3 (2514) APKM has SHA-256
  `6d1a494db70b0da0a5bf92cb7db4294030f6be03be87f09d44c258805d91b1bb`.
  Its base APK has SHA-256 `2373d6145c3ecc93ea94616d490096f5492d6c5128450f66ff563a6bdac23959`.
  APK signature verification succeeded; its certificate SHA-256 is
  `1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731`,
  the same certificate verified on the earlier original APK.
- `dist/patches-1.47.0-mod.10.mpp` has SHA-256
  `2b924644387bc3fb19cc94de9d3c298f8fff4942d50a240937d1598a8da1db5a`.
  It was built from the complete checkout using pinned public Morphe build
  dependencies, without an upstream Hoodles patch bundle. The generated
  catalog contains 80 patches and eight reminder coordinator scenarios passed.
- Manager 2.0.0's JVM patcher applied all five Duolingo patches and
  MicroG together to the supplied base for SUPER and MAX. Each run serialized
  35 DEX files and rebuilt resources. Reminder hook and Firebase identity
  bytecode audits passed for both. Both loaded catalogs match the local
  distribution metadata. The existing fingerprints worked on this APK; the
  Duolingo source change only updates its declared compatibility version.
- No device was connected during this update. App startup, login, server-side
  Premium/MAX functions and actual notification delivery were not tested.
  The historical local notification background-service limitation below remains.

## Duolingo 6.106.7 / 1.47.0-mod.9

- The original APKMirror 6.106.7 (2508) APKM had SHA-256
  `5134a109a856a5aee554c5b1593bfdf5ee1a506c7572054acdbe30d779de5f65`.
  Its base APK SHA-256 was `abd5a39e194ab888716954ca0cb4bba2c8cab8b13e3602ffe21f13b58bb95d8b`;
  signature verification succeeded with certificate SHA-256
  `1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731`.
- `dist/patches-1.47.0-mod.9.mpp`, SHA-256
  `eeb1663a213f852ae6c2229fb7c5dab1280363d94638692d162939e4f9f820b8`,
  was built from this checkout's full source with pinned public Morphe build
  dependencies, without the Hoodles repository or its release bundle. The
  actual bundle loaded 80 public patches and included all five generated
  Pairip extensions. Eight reminder coordinator scenarios passed.
- The final full-source bundle applied the five Duolingo patches and
  MicroG together to the original base with both SUPER and MAX using Manager
  2.0.0's JVM patcher; each output serialized 35 DEX files and resources.
  Reminder and Firebase identity bytecode audits passed for both outputs.
- On the connected SM-F946N / Android 17, the final SUPER and MAX
  outputs were separately loaded with `dalvikvm -Xverify:all`. The changed
  reminder home and video feature classes were allocated without running
  constructors; neither class nor its app-defined superclasses had `<clinit>`.
  Firebase and login classes were loaded without initialization only. Device
  temporary files were removed; the installed 6.102.4 app and data were not
  changed. This probe is not a complete app startup or login test.
- Actual app startup, login, server-side Premium/MAX features, and real
  notification delivery have not been tested for 6.106.7. In particular the
  historical local notification background-service limitation below remains.

## Duolingo FIS identity fix 1.47.0-mod.6 — 2026-10-23

Artifact: `dist/patches-1.47.0-mod.6.mpp`.
SHA-256: `e9139273b2cce7cd7e87e75aa777527e02008d3bd2eaf6be2c80768cfbf2b756`.

- Connected MicroG RE 7.2.2 had device registration, cloud messaging, and
  Duolingo registration enabled. Its persistent process sent `register3` and
  received `Error=FIS_AUTH_ERROR`; the app saw generic `SERVICE_NOT_AVAILABLE`.
  RE already forwards the FIS auth extra, so no RE settings or global resets
  were needed. The failed upstream FIS request had no usable auth token.
- The original APK signer is `A00BB7D92E38909C2F6C04A80558890E52949CD9`;
  the installed Manager-signed APK uses a different certificate. The direct
  FIS HTTP client read that installed signer instead of MicroG's spoof metadata.
- A controlled FIS create request using the installed signer reproduced
  HTTP 403 / `API_KEY_ANDROID_APP_BLOCKED`. The same app configuration and
  original certificate returned HTTP 200 with an auth token. Private API
  values, installation credentials, and push tokens are not included here.
- The patch changes only the two identity header invocations in `Lx1f;` for
  Duolingo. Both literals come from metadata verified against the original
  APK; other apps are skipped. Missing FIS is a no-op; ambiguous layouts stop
  patching instead of guessing. Existing MicroG FCM registration is retained.
- Actual Manager/Patcher 2.0.0 applied all five Duolingo patches and MicroG to
  original 6.102.4 with both SUPER and MAX. `VerifyFirebaseIdentity.kt` confirmed
  the original signer, two changed invokes, unchanged registers, operands,
  branch offsets and exception ranges for both outputs. Nine header planner
  regressions passed. The reminder startup bytecode audit also passed.
- The real generated helpers passed `dalvikvm -Xverify:all` on the connected
  Android 17 phone and produced exactly the original package/certificate
  headers. This offline probe does not claim an installed-app FCM registration.
- Nineteen upstream synchronization tests cover preservation of the exact
  custom MicroG files as well as the reminder implementation. The public
  overlay now recompiles MicroG integration; distribution checks require the
  FIS class in both desktop and Manager DEX contents.

The earlier 01:00 local reminder test reached `PRACTICE_ALARM`, but Android
blocked `NotificationIntentService` from starting in the background. This FIS
fix addresses remote registration; it does not fix that separate local service
delivery issue or prove delivery of every server notification type.

## Automated full-source release 1.47.0-mod.5 — 2026-10-23

Artifact: `dist/patches-1.47.0-mod.5.mpp` (5,687,040 bytes).
SHA-256: `c7e5d8a41b4e99d57009f523268de0cd1958d98f7f9834306b20fba5329484bf`.

- The [GitHub Actions job](https://github.com/BeForU/morphe-patches/actions/runs/39800732706)
  completed the genuine full-source Gradle build, actual 79-patch catalog export,
  thirteen synchronization tests, eight coordinator scenarios, final checks,
  and automatic commit/push. No public binary fallback was needed.
- Bot commit `cf9904960ee5a940540f531d7f99c1a263d29a8b` published the versioned
  artifact and matching Manager metadata. The public download's hash matches
  state.json and the checked-out artifact. Only the artifact and four release
  metadata files changed; the latest startup fix from mod.4 was preserved.
- Exact Manager/Patcher 2.0.0 applied all five Duolingo patches plus MicroG
  together to the original 6.102.4 APK with SUPER, serialized 35 DEX files, and
  rebuilt resources. The bundle loaded with the required Modded display name.
- `VerifyReminderBytecode.kt` confirmed the early live-User binding, helper
  argument ordering and field accesses, original register count and operands,
  branch/switch destinations, and exception handlers. The historical unsafe
  result failed the same audit as expected.
- Device app startup and scheduled notification delivery were not repeated for
  this automated build. The earlier mod.4 ART verification remains documented below.

## Learning reminder startup fix 1.47.0-mod.4

Artifact: `dist/patches-1.47.0-mod.4.mpp` (5,930,794 bytes).
SHA-256: `8237fb9862b09a30ac92536b11baed3658702e87fe28435b259b434859ba3025`.

- The connected Samsung SM-F946N running Android 17 reported
  `java.lang.VerifyError` in `bej.accept(Object)` at bytecode offset `0xBB`:
  `copy-reference v5<-v5 type=Integer`. In this APK, `p1` aliases `v5`, which
  originally held the User but had been reused for an integer availability result.
- Binding now occurs immediately after the original local reminder manager load,
  while the original User is still live. A new static helper in the home field's
  declaring class loads the repository and language using its own two locals.
  The original method retains all six registers, its instructions, and live values.
- `VerifyReminderBytecode.kt` rejects the previous broken output and checks the
  new hook against the original APK: User lifetime, helper field access and argument
  order, original operands, branch/switch destinations, and exception handlers.
- The real Manager 2.0.0 JVM patcher applied all five Duolingo patches and MicroG
  together to the original 6.102.4 APK, for both SUPER and MAX, and serialized
  all 35 DEX files. Original APK SHA-256:
  `e8229cddcdfff44f77f2fcb6cd1b1463368104d4cc0f4fd7f4a495e09ad3281a`.
- An isolated `dalvikvm -Xverify:all` probe on the connected phone reproduced
  the exact old VerifyError. `Unsafe.allocateInstance` forced ART verification
  without executing app constructors or methods. The corrected `bej`, `jej`,
  and `aln` classes all passed. Test files were placed only in `/data/local/tmp`;
  no installed app or app data was changed.
- Eight reminder coordinator scenarios and thirteen upstream synchronization
  regressions passed. The complete 79-patch Manager catalog and distribution
  metadata were checked against the rebuilt bundle.

This confirms the reported ART verification failure is fixed. Full app startup,
the Manager UI, and delivery of a scheduled notification still require testing
with the newly patched installed app.

## Automatic upstream synchronization

- Thirteen regression tests cover real Git merges, protected workflow and
  reminder preservation, mod revisions, unchanged-source no-ops, conflicting
  code, Duolingo target changes, unreleased-source pins, catalog preservation,
  manifest normalization, stale outputs, and Manager timestamp formatting.
  The suite passed locally and on the Ubuntu Actions runner.
- An isolated clone exercised the actual upstream network fetch, unchanged
  no-op, forced preparation of 1.47.0-mod.3, release-overlay build, catalog
  export, all eight coordinator scenarios, and final distribution verification.
  All seven reminder implementation/test/build files retained their hashes.
- The scratch artifact was 5,918,648 bytes, SHA-256
  `974e29ab7220b71469515dd66c72a788d266f267e1538c9fe77042f061cb2f8c`.
  It was not published from the scratch clone. Runner builds can differ in
  compressed bytes; the recorded source revision and loaded catalog establish
  which code was built.
- Publication is performed only after build and final verification. Full-source
  compilation is required for upstream main commits without a matching public
  release; older release binaries are rejected for those commits.

## Display name update 1.47.0-mod.2

Artifact: `dist/patches-1.47.0-mod.2.mpp` (5,929,597 bytes).

SHA-256:
`96ff3de21f17c1cb2b39fc0f1bee60675a72aa51b712009c0d1786b5b317bfc0`

- The manifest Name is **Hoodles Morphe Patches (Modded)** and Version is
  **1.47.0-mod.2**. Both the standalone and normal Gradle build configurations
  use the requested bundle name, as do the add-source links.
- All 925 ZIP entry names match 1.47.0-mod.1. Only the manifest payload changed,
  with Name and Version the only differing attributes. All patch JVM classes,
  Manager DEX, extensions, and resources are byte-for-byte identical.
- The distribution verifier passed manifest/endpoint/catalog/version and ZIP
  integrity checks, including comparison with the previously loaded 79-patch
  catalog. Application tests were not repeated for this metadata-only change.
- Manager 2.0.0 adopts the manifest Name when updating a source, but preserves
  a saved custom display name. Existing aliases can be changed through
  **Sources → Rename** without removing the source.

## Upstream-based version 1.47.0-mod.1

Artifact: `dist/patches-1.47.0-mod.1.mpp` (5,929,591 bytes).

SHA-256:
`39f6bc4331044239e7cce24b37824e838c6aec4eb7d50f54583a8d0383693513`

- Rebuilt with the same pinned dependencies and sources as 1.49.0. All 925 ZIP
  entries have the same names, and all payloads except `META-INF/MANIFEST.MF`
  are byte-for-byte identical. The manifest's only changed attribute is Version.
- The upstream pin is now in `upstream.json`. Build and distribution checks
  require `<upstream-version>-mod.<positive-revision>` and matching Gradle,
  remote metadata, catalog, artifact filename, and manifest versions.
- The new bundle loaded all 79 public patches in the actual Manager/Patcher
  2.0.0 runtime. All five Duolingo patches and MicroG applied together with SUPER
  on the original 6.102.4 APK; all 35 DEX files and resources were serialized.
  Login, energy, premium, RampUp, debug, extension, and startup audits passed.
  The new loaded catalog also passed `verify_distribution.py`.
- Manager 2.0.0's remote source updater compares version strings and timestamps
  for equality, so updating the source from 1.49.0 to 1.47.0-mod.1 is supported.
  Use the source card's Update button during this numbering transition; the
  patched app's update badge may not appear for the lower numerical base.

This release changes the bundle version convention. The SUPER/MAX application
and bytecode audit results for the identical patch payloads remain recorded
below. Actual Android app startup and notification delivery remain unverified.

## Historical unified bundle 1.49.0

Artifact: `dist/patches-1.49.0.mpp` (5,929,587 bytes).

SHA-256:
`eaf872abafa595bc939193c414f0e11019afe6fdeb4af2535333a733ab630168`

This release combines the upstream Hoodles Morphe Patches 1.47.0 catalog with
the current repository's Duolingo 6.102.4 sources and reminder extension. It
includes the corrected `BasicLoginFingerprint` used by `Enable Premium`, the
Duolingo reminder fallback, and universal `MicroG integration` in one bundle.
The previous reminder-only distribution could not replace the Premium patch
selected from the old Hoodles 1.47.0 source.

- Two independent builds produced identical bytes and SHA-256 values. All four
  downloaded dependencies are pinned by version and SHA-256 in `Build.ps1`.
- Every upstream entry outside the replaced Duolingo/compatibility classes,
  root DEX, and manifest was preserved byte-for-byte, including all MicroG and
  shared extensions/resources. No duplicate ZIP entries or DEX class definitions
  remain. All JVM classes are represented in the regenerated Manager DEX.
- The actual JVM Patcher **2.0.0** shipped in the official Morphe Manager
  **2.0.0** APK loaded **79 public patches** from this bundle. Engine version and
  class origin were checked. Its embedded Android framework resources were
  supplied from the Manager APK on the classpath.
- On the supplied original Duolingo **6.102.4** base APK, all five Duolingo
  patches were selected together with **MicroG integration**: **Enable Premium**,
  **Enable debug mode**, **Disable dynamic app icon**, **Unlimited RampUp time**,
  and **Restore learning reminders**. Both **SUPER** and **MAX** runs completed
  without patch exceptions, serialized all **35 DEX files**, and compiled the
  modified resources. No older patch source was loaded.
- The original base APK SHA-256 was
  `e8229cddcdfff44f77f2fcb6cd1b1463368104d4cc0f4fd7f4a495e09ad3281a`.
- Output audits verified the obfuscated `Lgqn.B0` login method and the login
  constructor override, the energy constructor's trailing `Integer` parameter,
  SUPER/MAX user flags and subscriber tier, RampUp timer overrides, and debug
  configuration. Both runtime extensions were embedded. Startup initializes the
  shared context before checking MicroG, then continues the original code.
- The nine reminder bytecode checks passed with the combined selection:
  original manager/display methods unchanged; failure and logout hooks correct;
  notification preference checked before writes; existing alarm API and native
  executor retained; original branch destinations preserved; helper branches
  resolve to valid instruction boundaries.
- Output manifests for SUPER and MAX retained the MicroG package query and
  original-package/signature metadata and removed the dynamic icon aliases.
- `verify_distribution.py --loaded-catalog .../bundle-metadata.json` passed:
  all 79 loaded patches agree with the published catalog's names, descriptions,
  defaults, dependencies, app targets, and options. Manifest, endpoint version,
  extension DEX, and ZIP integrity checks also passed.

The official [Manager 2.0.0 release](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.0.0)
APK SHA-256 was
`22301ded7ad4cea7ad3ac2f1f9f15411cab0336ec0b67943570dec3a6bb73e21`.
Its extracted `assets/jvm/patcher-host.jar.xz` payload, decompressed as a JAR,
had SHA-256
`26e15233ce44350bf632636ec15a8b1c2d99103edec76edf571f93d6ae4a499c`.
The reusable application harness is [Validate.kt](Validate.kt).

No Android device or emulator has been tested for this release. Manager's
Android source-import UI, app startup on the device, and actual notification
delivery remain unverified. Other apps' patches retain the upstream binaries
and have not been reapplied to their APKs in this release.

## Historical reminder-only bundle 1.48.0

Artifact: `dist/duolingo-reminders-1.48.0.mpp` (65,297 bytes).

SHA-256:
`21ef3096dec7f4352208c4150fe76eb117ac906c426198a6a139903ae8e43975`

- Built twice from the repository sources, once with `Build.ps1 -BundleVersion
  1.48.0` and once using the default version read from `patches-bundle.json`;
  the SHA-256 values were identical.
- D8 9.4.34 release/minimum API 26 compiled the patch and extension without warnings.
- Bundle contains root `classes.dex`, desktop JVM classes, embedded
  `extensions/duolingo.mpe`, and standard manifest attributes including
  `Patcher-Version: 1.14.1`.
- Actual Morphe Desktop 1.17.0 engine `PatchBundleLoader.loadFlat` loaded exactly
  one patch: **Restore learning reminders**, disabled by default, version 1.48.0.
- The loaded patch's compatibility metadata was asserted to contain exactly
  `com.duolingo` / `6.102.4`. No compatibility overrides were used.
- Actual Patcher 1.14.1 applied that loaded patch and serialized modified DEX
  successfully against the supplied original Duolingo 6.102.4 base APK.
  Its SHA-256 is
  `e8229cddcdfff44f77f2fcb6cd1b1463368104d4cc0f4fd7f4a495e09ad3281a`.
  Twelve modified/new classes were written, and all 17 output DEX files were
  serialized successfully.
- Runtime classpath contained only the official desktop fat JAR and validation
  harness. The patches library was absent, confirming the bundle needs no
  runtime classes from that library or another patch source.
- Bytecode audit of the original-APK result passed all nine checks: original
  manager methods preserved; correct failure hook and logout hook; preference
  guard before writes; existing alarm scheduling and native executor retained;
  original branch destinations retained; generated branches valid.
- Recompiled and ran the eight dependency-free `FallbackCoordinatorTest`
  scenarios successfully, covering early registration failures, current account
  and language binding, repository identity, retries, reentrant state updates,
  logout/stale work suppression, and native default language handling.
- Ran `verify_distribution.py`: repository metadata, patch catalog, target APK
  version, bundle manifest, embedded DEX files and ZIP integrity all agree.

The reminder fingerprints and dynamically resolved manager references already
match 6.102.4. Updating the declared compatibility and bundle packaging was
sufficient; no version-specific obfuscated class names were hardcoded.

No Android device or emulator was connected. Android's DEX class loader and the
Manager import UI were not executed; actual notification delivery remains
unverified. Desktop loader/application checks and Android-format packaging are
verified separately and should not be described as a completed device test.
