/*
 * Compile and run ValidateKt with Morphe Patcher and its runtime dependencies.
 * Pass the bundle as an argument and keep it off the Java classpath.
 *   <bundle.mpp> <original-base.apk> <temporary-work-dir> <output-dir> [SUPER|MAX]
 *   [expected-bundle-version=1.47.0-mod.12] [expected-app-version=6.108.3]
 * The temporary work directory is replaced by Patcher; choose an expendable path.
 * Output contains the public bundle metadata snapshot and serialized patched DEX.
 * The resource APK remains under <temporary-work-dir>/patched/resources.apk.
 * This validates patch application and serialization, not Android runtime behavior.
 */
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.currentPatcherVersion
import app.morphe.patcher.patch.PatchBundleManifest
import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.runBlocking


fun json(v: Any?): String = when(v) {
    null -> "null"
    is String -> "\""+v.replace("\\", "\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t")+"\""
    is Boolean, is Number -> v.toString()
    is Map<*,*> -> v.entries.joinToString(",", "{", "}") { json(it.key.toString())+":"+json(it.value) }
    is Iterable<*> -> v.joinToString(",", "[", "]") { json(it) }
    else -> json(v.toString())
}
// Manager's host keeps runBlocking but strips the default-argument overload.
fun main(args: Array<String>) = runBlocking(EmptyCoroutineContext) {
    require(args.size >= 4) { "Expected bundle, original APK, temporary work directory, and output directory" }
    val expectedBundleVersion = args.getOrElse(5) { "1.47.0-mod.12" }
    val expectedAppVersion = args.getOrElse(6) { "6.108.3" }
    val patchJar = File(args[0])
    println("ENGINE: $currentPatcherVersion")
    println("ENGINE CLASS: "+Patcher::class.java.protectionDomain.codeSource.location)
    val manifest = checkNotNull(PatchBundleManifest.of(patchJar)) { "Missing manifest in $patchJar" }
    check(manifest.version == expectedBundleVersion) { "Expected $expectedBundleVersion, got ${manifest.version}" }
    check(!manifest.requiresNewerPatcher()) { "Bundle requires Morphe Patcher ${manifest.patcherVersion}" }
    val patches = loadPatchesFromJar(setOf(patchJar))
    println("BUNDLE LOADED: ${manifest.name}, ${manifest.version}, ${patches.size} public patches")
    val snapshot = patches.sortedBy {it.name}.map { p -> linkedMapOf(
        "name" to p.name, "description" to p.description, "default" to p.default,
        "dependencies" to p.dependencies.map {it.name ?: it.javaClass.simpleName},
        "compatibility" to p.compatibility?.map { c -> linkedMapOf("packageName" to c.packageName, "name" to c.name, "targets" to c.targets.map {it.version}) },
        "options" to p.options.values.map { o -> linkedMapOf("key" to o.key, "default" to o.default, "values" to o.values, "required" to o.required) }
    ) }
    File(args[3]).mkdirs()
    File(args[3], "bundle-metadata.json").writeText(json(snapshot))
    val duo = patches.filter {p -> p.compatibility?.any { it.packageName=="com.duolingo"} == true }
    val expectedDuolingoPatches = setOf("Enable Premium", "Enable debug mode", "Disable dynamic app icon", "Unlimited RampUp time", "Restore learning reminders")
    check(duo.map { it.name }.toSet() == expectedDuolingoPatches) { "Unexpected Duolingo patches: ${duo.map{it.name}}" }
    duo.forEach {p -> check(p.compatibility!!.single {it.packageName=="com.duolingo"}.targets.map{it.version}==listOf(expectedAppVersion))}
    val microg = patches.single {it.name=="MicroG integration"}
    check(microg.compatibility.isNullOrEmpty()) { "MicroG integration must remain universal" }
    val selected = duo.toMutableSet().apply { add(microg) }
    val variant = args.getOrElse(4){"SUPER"}
    selected.single {it.name=="Enable Premium"}.options.set("premiumVariant", variant)
    println("SELECTION: ${selected.map{it.name}}, premiumVariant=$variant")
    Patcher(PatcherConfig(apkFile = File(args[1]), temporaryFilesPath = File(args[2]))).use { patcher ->
        patcher += selected
        patcher().collect { result ->
            println("PATCH: ${result.patch.name ?: result.patch.javaClass.simpleName}: ${result.exception ?: "OK"}")
            result.exception?.let { throw it }
        }
        val result=patcher.get()
        result.dexFiles.forEach { dex ->
            val target = File(args[3],dex.name)
            dex.stream.use { input -> target.outputStream().use { input.copyTo(it) } }
            println("DEX: ${target.name} ${target.length()}")
        }
        println("RESOURCES: ${result.resources.resourcesApk}")
    }
    println("PASS: All five Duolingo patches and MicroG integration applied together on Morphe Patcher $currentPatcherVersion ($variant)")
}
