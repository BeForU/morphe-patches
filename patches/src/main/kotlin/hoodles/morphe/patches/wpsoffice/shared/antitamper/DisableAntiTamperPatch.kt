/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.wpsoffice.shared.antitamper

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

val disableAntiTamperPatch = patch {
    execute {
        SecurityCheck1Fingerprint.method.returnEarly()
        SecurityCheck2Fingerprint.method.returnEarly()
    }
}