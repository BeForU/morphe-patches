package hoodles.morphe.patches.superchinese.misc.upsell

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import hoodles.morphe.compatibility.Compat
import hoodles.morphe.patches.superchinese.shared.signature.spoofSignaturePatch

@Suppress("unused")
val blockLaunchUpsellPatch = patch(
    name = "Block launch upsell",
    description = "Prevents the premium upsell popup on app launch."
) {
    compatibleWith(Compat.SUPERCHINESE)

    dependsOn(spoofSignaturePatch)

    execute {
        UpsellFetchFingerprint.method.returnEarly()
    }
}