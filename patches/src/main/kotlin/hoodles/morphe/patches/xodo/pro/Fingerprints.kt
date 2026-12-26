/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.xodo.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import hoodles.morphe.util.stringsContaining

object IsProFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = stringsContaining("Monthly", "Yearly"),
        parameters = listOf("I", "Ljava/lang/String;")
    ),
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        opcode(Opcode.INVOKE_VIRTUAL)
    )
)