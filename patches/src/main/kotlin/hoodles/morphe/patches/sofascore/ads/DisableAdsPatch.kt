/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.sofascore.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import hoodles.morphe.compatibility.Compat

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Disables all ads contained within the UI."
) {
    compatibleWith(Compat.SOFASCORE)

    execute {
        GetForceAdsFingerprint.method.returnEarly(false)
        GetForceHideAdsFingerprint.method.returnEarly(true)
        GetHasServerAdsFingerprint.method.returnEarly(false)
    }
}