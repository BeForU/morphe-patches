/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.windy.premium

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object IsPremiumForWidgetFingerprint : Fingerprint(
    strings = stringsContaining("subscription", "", "premium"),
    returnType = "Z"
)

object ShouldInterceptRequestFingerprint : Fingerprint(
    definingClass = "/BridgeWebViewClient;",
    name = "shouldInterceptRequest"
)