package hoodles.morphe.patches.aslbloom.premium

import app.morphe.patcher.patch.patch
import hoodles.morphe.compatibility.Compat
import hoodles.morphe.patches.shared.revenuecat.getAddProductPatch

val enablePremiumPatch = patch(
    name = "Enable Premium",
    description = "Enables app features locked behind the subscription paywall."
) {
    compatibleWith(Compat.ASL_BLOOM)

    dependsOn(getAddProductPatch("premium"))
}