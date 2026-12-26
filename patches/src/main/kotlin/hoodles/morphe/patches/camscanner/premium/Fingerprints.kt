/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.camscanner.premium

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object GetStatusCodeFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/comm/account_data/AccountPreference;",
    returnType = "J",
    strings = stringsContaining("qp3sdjd79xhdas02sd")
)