# Instagram UI patches

Targets for `com.instagram.android`:

- **458.0.0.58.163**, ARM64 build **386421780**, Android 9 or newer.
  [Piko 3.13.0](https://github.com/crimera/piko/releases/tag/v3.13.0) uses this build.
- **452.1.0.53.64**, build **385811006**.

**Hide swipe up guide** stops the viewer's swipe guide and fake-drag animation.
**Disable story tray follow button** keeps the small button visible but makes
its follow action inert. If Instagram uses an entire suggested tile as a follow
action, tapping that tile also cannot follow. Standard story playback uses a
separate action. Both patches are off by default.

## Use

Use Morphe Patcher **2.9.1** or newer. In Morphe Manager, update the BeForU
remote source to **1.47.0-mod.13** or import the standalone
[`instagram-ui-patches-1.1.1.mpp`](../../dist/instagram-ui-patches-1.1.1.mpp) with
**Sources → + → Local**. Select the original `.apkm`, then select the two
optional patches alongside the desired Piko patches. Leave **Disable Reels
scrolling** off to keep manual swiping. To remove the button inside the story
viewer too, select Piko's **Hide follow button** patch and choose **Stories**
in its in-app settings.

## Implementation evidence

The 452 build uses the three viewer methods below. On 458 the method-level
diagnostic strings were removed, so the patch identifies the same controller
and pager with the surviving class markers and method signatures.

| Original method | Change |
| --- | --- |
| `X/02Yd.A09`: `ClipsViewerOnboardingNuxController_isNuxDisabledForOnBoarding` | Return true |
| `X/02Yd.A04`: `ClipsViewerOnboardingNuxController_animateBounceNux` | Return immediately |
| `X/04QD.GwE`: `ClipsViewPagerImpl_scrollForPeekBounce` | Return immediately |

On 458 these methods are `X/089i.A09`, `X/089i.A04`, and `X/09WN.H9d`.
The tray patch returns before the dedicated listener can follow. The listener
is `X/0AIa.onClick` on 452 and `X/0Fzw.onClick` on 458.

The ordinary guide, digest guide, and delayed direct-share guide consult the
disabled gate. The bounce routine also enables the swipe-guide overlay through
`maybeToggleNuxOverlay`; blocking it prevents that overlay path from starting.
The viewer supports different media item types, so the patch is not limited by
video playback. Other unrelated guide systems, including horizontal grid nudges,
are outside its scope. A report from a different photo viewer may require another
fingerprint after screen verification.

## Validation

Both app builds passed patch execution and APK rebuild on Morphe Patcher
2.9.1 with the full migration test bundle. The original 458 APKM passed from split merge through APK
rebuild with Piko 3.13.0 **Add settings** and **Hide follow button** enabled.
The DEX audit verified all four edited methods and the rest of their classes
against the original. Repeating the 458 test with Piko and Manager 2.12.0's
JVM host passed the same audit. The standalone 1.1.1 bundle also passed this check on
the 458 base APK. Screen behavior and installation have not been tested
on a device.

### Initial swipe guide release

- Kotlin compilation and Android bundle DEX generation passed.
- Morphe Desktop 1.18.1's bundle loader loaded the one opt-in patch and verified
  the supported package/version metadata.
- The real patch engine applied all three fingerprints to the supplied original
  APK and finished STRIP_SAFE DEX generation successfully.
- `VerifyDex.java` verified the emitted return instructions and byte-for-byte
  normalized equality of all other methods and class metadata in both touched
  classes, including the ordinary navigation implementation.
- No connected ADB device was available. App startup, actual Korean guide
  disappearance, photos/Reels, and manual swiping still need device testing.
- Piko **3.11.0-dev.3** targets the same Instagram version. Joint selection of
  `Add settings`, `Disable ads`, `Disable video autoplay`, and this guide patch
  passed patch execution, resource compilation and DEX generation using Morphe
  Desktop **1.20.0-dev.3**. The three guide return instructions and all other
  methods in its two classes passed the same DEX comparison after joint patching.
  This does not cover all optional Piko selections or device execution.
- The complete Hoodles bundle is published by the repository's verified remote
  source workflow. Its catalog must contain this opt-in patch before publication.

Local analysis and patch-engine logs are under ignored `work/instagram/`.

## Rebuild

Use JDK 21, Gradle 9.7.1, R8 9.4.34 and Android SDK platform 36.

```powershell
./gradlew.bat :patches:preparePatcherTools
./tools/instagram-guide/Build.ps1 -JdkHome $JdkHome -GradleHome $GradleHome `
  -R8Jar $R8Jar -AndroidJar "$AndroidSdk/platforms/android-36/android.jar"
```

Compile `Validate.kt` and `VerifyDex.java` against the JARs in
`patches/build/patcher-tools`. Run `ValidateKt BUNDLE APK_OR_APKM INSTAGRAM_VERSION OUTPUT_DIR [PIKO_BUNDLE]`
to rebuild the APK. Run `VerifyDex ORIGINAL_APK PATCHED_APK INSTAGRAM_VERSION`
on the output to check the four modified methods.
