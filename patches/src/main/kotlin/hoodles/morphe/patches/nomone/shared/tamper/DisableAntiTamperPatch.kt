/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.nomone.shared.tamper

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

val disableAntiTamperPatch = patch {

    execute {
        IsValidSignatureFingerprint.method.returnEarly(true)
        IsCrackedFingerprint.method.returnEarly(false)
    }
}