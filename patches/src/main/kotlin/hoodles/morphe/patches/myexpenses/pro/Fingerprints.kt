/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.myexpenses.pro

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object SetLicenseStatusFingerprint : Fingerprint(
    parameters = listOf("Lorg/totschnig/myexpenses/util/licence/LicenceStatus;"),
    strings = stringsContaining("null", "Licence")
)

object GetValidUntilFingerprint : Fingerprint(
    returnType = "J",
    strings = stringsContaining("licence_valid_until")
)