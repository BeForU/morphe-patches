package hoodles.morphe.patches.superchinese.misc.upsell

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object UpsellFetchFingerprint : Fingerprint(
    definingClass = "/MainActivity;",
    strings = stringsContaining("/v2/publicity/index")
)