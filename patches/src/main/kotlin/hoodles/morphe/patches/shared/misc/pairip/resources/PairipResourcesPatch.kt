/**
 * Copyright 2026 Hoo-dles
 * https://github.com/hoo-dles/morphe-patches
 */

package hoodles.morphe.patches.shared.misc.pairip.resources

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import java.util.function.Supplier

internal val mergeDexPatch = patch {
    dependsOn(extractDexPatch)

    extendWithAll { extractedDexStreams.map { Supplier { it } } }
}

internal val pairipResourcesPatch = patch {
    // extract then merge embedded DEX files from assets
    dependsOn(mergeDexPatch)

    execute {
        // An on-demand copy can be discarded without removing its original APK entry.
        for (asset in pairipAssets)
            deleteResource(asset)
    }
}
