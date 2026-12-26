/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.xodo.shared.signature

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

val disableSignatureCheckPatch = patch{
    execute {
        SignatureCheckFingerprint.method.returnEarly()
    }
}