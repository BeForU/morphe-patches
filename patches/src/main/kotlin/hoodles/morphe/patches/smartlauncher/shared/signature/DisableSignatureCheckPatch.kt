/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.smartlauncher.shared.signature

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableSignatureCheckPatch = patch {
    execute {
        // Let's just remove the System.exit call
        SignatureCheckFingerprint.apply {
            val exitIndex = this.instructionMatches.first().index
            this.method.removeInstruction(exitIndex)
        }
    }
}