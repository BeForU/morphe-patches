/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.nomone.misc.telemetry

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

object SendTelemetryEventFingerprint : Fingerprint(
    strings = stringsContaining("aHR0cHM6Ly8", "bm9tb25lLmNvbS9WUkRlc2t0b3Avdg")
)