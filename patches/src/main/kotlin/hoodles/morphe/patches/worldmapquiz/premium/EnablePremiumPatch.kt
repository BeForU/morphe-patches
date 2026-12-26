/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.worldmapquiz.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import hoodles.morphe.compatibility.Compat

@Suppress("unused")
val EnablePremiumPatch = patch(
    name = "Enable Premium",
    description = "Enables app features locked behind the subscription paywall."
) {
    compatibleWith(Compat.WORLD_MAP_QUIZ)

    execute {
        IsProductInCacheFingerprint.method.returnEarly(true)
    }
}