/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.snorelab.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import hoodles.morphe.compatibility.Compat

val enablePremiumPatch = patch(
    name = "Enable Premium",
    description = "Enables app features locked behind the subscription paywall."
) {
    compatibleWith(Compat.SNORELAB)

    execute {
        IsRemotePremiumActiveFingerprint.method.returnEarly(true)
        IsPremiumDateValidFingerprint.method.returnEarly(true)
    }
}