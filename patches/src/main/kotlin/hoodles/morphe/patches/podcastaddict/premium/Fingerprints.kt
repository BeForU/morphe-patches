/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.podcastaddict.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import hoodles.morphe.util.stringsContaining

object HasPremiumFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    strings = stringsContaining("pref_previousTimerUpdate")
)

object IsValidPackageSourceFingerprint : Fingerprint(
    strings = stringsContaining("PAA", "NULL/NULL - false")
)

object IsValidSignatureFingerprint : Fingerprint(
    strings = stringsContaining("Invalid Signature (",") - Donate: ")
)