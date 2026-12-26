package hoodles.morphe.patches.instagram.storytray

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi.ARM64_V8A
import app.morphe.patcher.patch.patch
import hoodles.morphe.util.stringsContaining

private object StoryTrayFollowClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    strings = stringsContaining("story_tray", "suggested_reel_pog"),
    custom = { _, classDef -> "Landroid/view/View\$OnClickListener;" in classDef.interfaces }
)

@Suppress("unused")
val disableStoryTrayFollowButtonPatch = patch(
    name = "Disable story tray follow button",
    description = "Prevents accidental follows from the button on suggested stories in the home story tray.",
    default = false
) {
    compatibleWith(
        Compatibility(
            name = "Instagram",
            packageName = "com.instagram.android",
            apkFileType = ApkFileType.APKM,
            targets = listOf(
                AppTarget("452.1.0.53.64", versionCode = 385811006),
                AppTarget("458.0.0.58.163", minSdk = 28, versionCodes = mapOf(ARM64_V8A to 386421780))
            )
        )
    )

    execute {
        val click = StoryTrayFollowClickFingerprint.matchAllOrNull()?.singleOrNull()?.method
            ?: throw PatchException("Expected one click handler for the suggested story tray follow button.")

        // The story tray binder attaches this listener to the small follow overlay.
        click.addInstructions(0, "return-void")
    }
}
