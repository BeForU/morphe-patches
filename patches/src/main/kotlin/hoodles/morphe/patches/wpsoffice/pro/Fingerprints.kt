/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.wpsoffice.pro

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object HasPrivilegeFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Z",
    strings = stringsContaining("ads_free_cn", "ads_free_i18n")
)
