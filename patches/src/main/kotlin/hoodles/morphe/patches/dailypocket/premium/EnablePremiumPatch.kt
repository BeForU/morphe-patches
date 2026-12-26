/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.dailypocket.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21t
import hoodles.morphe.compatibility.Compat

private val premiumWidgetPatch = patch {
    execute {
        WidgetConfigOnCreateFingerprint.apply {
            val ifIndex = instructionMatches.last().index
            val ifRegister = method.getInstruction<Instruction21t>(ifIndex).registerA
            method.addInstruction(
                ifIndex,
                "const/4 v$ifRegister, 0x0")
        }
    }
}

@Suppress("unused")
val enablePremiumPatch = patch(
    name = "Enable Premium",
    description = "Enables app features locked behind the subscription paywall."
) {
    compatibleWith(Compat.DAILY_POCKET)

    dependsOn(premiumWidgetPatch)

    execute {
        val indexPath = listDecodableFiles("assets/www/assets/index*.js").first()
        val indexFile = resourceFile(indexPath)

        var patchedCode = indexFile.readText().replace(
            Regex("""await [a-zA-Z]+\.asyncNativeStorageGetItem\("isPayment"\)==="true""""),
            "true"
        )

        indexFile.writeText(patchedCode)
    }
}
