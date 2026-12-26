package hoodles.morphe.patches.protonvpn.shared.misc.unlockfeatures

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import hoodles.morphe.compatibility.Compat

val unlockFeaturesPatch = patch {
    compatibleWith(Compat.PROTON_VPN)

    execute {
        IsPlusMemberFingerprint.method.returnEarly(true)
    }
}