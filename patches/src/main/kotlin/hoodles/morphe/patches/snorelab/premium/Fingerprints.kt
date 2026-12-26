/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.snorelab.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import hoodles.morphe.util.stringsContaining

object IsRemotePremiumActiveFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = stringsContaining("sharedPrefs", "jsonBridge", "remotePremiumActive")
    ),
    returnType = "Z",
    parameters = listOf()
)

object IsPremiumDateValidFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
        strings = stringsContaining("userDataSharedPrefs"),
        parameters = listOf("L")
    ),
    returnType = "Z",
    parameters = listOf("L")
)