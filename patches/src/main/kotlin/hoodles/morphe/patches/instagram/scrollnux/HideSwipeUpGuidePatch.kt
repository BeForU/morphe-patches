package hoodles.morphe.patches.instagram.scrollnux

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi.ARM64_V8A
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import hoodles.morphe.util.stringsContaining

private object DigestGuideFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = stringsContaining("android_purge_26_q3_ClipsViewerOnboardingNuxController_showOnboardingBounceNuxForDigestCover")
)

private fun Method.calls() = implementation?.instructions
    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.orEmpty()

private object AnimateBounceNuxFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "Z", "Z"),
    custom = { method, _ ->
        method.calls().any {
            it.definingClass == "Landroid/animation/ValueAnimator;" && it.name == "setFloatValues"
        }
    }
)

private object ClipsViewPagerFingerprint : Fingerprint(
    strings = stringsContaining("ClipsViewPagerImpl_getViewAtIndex")
)

private object ScrollForPeekBounceFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F"),
    custom = { method, _ ->
        val calls = method.calls()
        calls.any { it.definingClass == "Ljava/lang/Math;" && it.name == "round" } &&
            calls.any { it.definingClass == "Landroid/view/MotionEvent;" && it.name == "obtain" }
    }
)

@Suppress("unused")
val hideSwipeUpGuidePatch = patch(
    name = "Hide swipe up guide",
    description = "Hides the viewer's swipe-up onboarding guide and automatic peek/bounce movement, " +
        "while preserving manual swiping between posts and Reels.",
    default = false
) {
    compatibleWith(
        Compatibility(
            name = "Instagram",
            packageName = "com.instagram.android",
            apkFileType = ApkFileType.APKM,
            targets = listOf(
                AppTarget("452.1.0.53.64", versionCode = 385811006),
                AppTarget("458.0.0.58.163", versionCodes = mapOf(ARM64_V8A to 386421780), minSdk = 28)
            )
        )
    )

    execute {
        // Newer builds dropped the method-level diagnostic strings. The digest guide
        // still identifies the controller and calls the disabled gate before other checks.
        val digest = DigestGuideFingerprint.method
        val controller = DigestGuideFingerprint.classDef
        val gate = digest.calls().firstOrNull {
            it.definingClass == controller.type && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(controller.type)
        } ?: throw PatchException("Expected the disabled gate in the digest swipe guide.")
        val disabled = Fingerprint(
            name = gate.name,
            returnType = "Z",
            parameters = listOf(controller.type)
        ).match(controller).method
        val animate = AnimateBounceNuxFingerprint.matchAllOrNull(controller)?.singleOrNull()?.method
            ?: throw PatchException("Expected one swipe guide bounce animation.")
        val peek = ScrollForPeekBounceFingerprint.matchAllOrNull(ClipsViewPagerFingerprint.classDef)
            ?.singleOrNull()?.method ?: throw PatchException("Expected one fake-drag peek animation.")

        // Both the normal/digest guide and the delayed direct-share guide consult this
        // gate before enabling their overlays or recording an onboarding impression.
        disabled.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // Also stop the dedicated animation entry points. Do not change touch handling,
        // setUserInputEnabled, ordinary scrolling, or the end/cancel cleanup routines.
        animate.addInstructions(0, "return-void")
        peek.addInstructions(0, "return-void")
    }
}
