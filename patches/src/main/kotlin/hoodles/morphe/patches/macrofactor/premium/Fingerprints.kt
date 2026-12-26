/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.macrofactor.premium

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object BuildCustomerInfoFingerprint : Fingerprint(
    name = "buildCustomerInfo",
    definingClass = "/CustomerInfoFactory;",
    strings = stringsContaining("subscriptions")
)