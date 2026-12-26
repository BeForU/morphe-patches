/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.pandora.misc

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import hoodles.morphe.compatibility.Compat

@Suppress("unused")
val enableUnlimitedSkipsPatch = patch(
    name = "Unlimited skips",
    description = "Disables the limit for skipping songs during playback."
) {
    compatibleWith(Compat.PANDORA)

    execute {
        SkipLimitBehaviorFingerprint.method.returnEarly("unlimited")
    }
}
