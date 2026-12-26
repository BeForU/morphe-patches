/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.busuu.premium

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object IsPremiumFingerprint : Fingerprint(
    name = "isPremium"
)

// ApiUser
object ApiUserToStringFingerprint : Fingerprint(
    strings = stringsContaining("ApiUser(legacyUid=")
)

// ApiUserAccess
object ApiUserAccessToStringFingerprint : Fingerprint(
    strings = stringsContaining("ApiUserAccess(tier=")
)
object GetTierFingerprint : Fingerprint(
    name = "getTier"
)

// PremiumUser
object PremiumUserCtorFingerprint : Fingerprint(
    strings = stringsContaining("legacyId", "name", "avatar", "accessTier")
)
object GetHasActiveSubscriptionFingerprint : Fingerprint(
    name = "getHasActiveSubscription"
)

