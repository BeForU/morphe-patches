import app.morphe.engine.patches.PatchBundleLoader
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkMerger
import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.collect

fun main(args: Array<String>) = runBlocking {
    require(args.size in 4..5) { "Usage: ValidateKt BUNDLE APK_OR_APKM INSTAGRAM_VERSION OUTPUT_DIR [PIKO_BUNDLE]" }
    val localNames = setOf("Hide swipe up guide", "Disable story tray follow button")
    val pikoNames = setOf("Add settings", "Hide follow button")
    val version = args[2]
    fun load(file: File, names: Set<String>) = PatchBundleLoader.loadFlat(listOf(file)).filter { patch ->
        patch.name in names && patch.compatibility.orEmpty().any {
            it.packageName == "com.instagram.android" && it.targets.any { target -> target.version == version }
        }
    }.also { check(it.map { patch -> patch.name }.toSet() == names) }

    val local = load(File(args[0]), localNames)
    check(local.none { it.default })
    val piko = args.getOrNull(4)?.let { load(File(it), pikoNames) }.orEmpty()
    val source = File(args[1])
    val output = File(args[3]).apply { mkdirs() }
    val apk = if (source.extension.equals("apkm", ignoreCase = true)) {
        ApkMerger().mergeBundle(source, output.resolve("merge")).apk
    } else source

    Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = output.resolve("patcher"))).use { patcher ->
        patcher += (local + piko).toSet()
        patcher().collect { result ->
            result.exception?.let { throw it }
            println("PATCH: ${result.patch.name}: OK")
        }
        patcher.writeApk(output.resolve("patched.apk"))
        println("APK rebuild succeeded: ${output.absolutePath}")
    }
}
