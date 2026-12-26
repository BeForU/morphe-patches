package hoodles.morphe.util

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// Patcher 2 compares raw fingerprint strings by equality. These markers can be
// fragments of longer constants, including diagnostic and generated toString text.
internal fun stringsContaining(vararg fragments: String) =
    fragments.map { string(it, StringComparisonType.CONTAINS) }
