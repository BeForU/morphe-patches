group = "hoodles.morphe"

patches {
    about {
        name = "Hoodles Morphe Patches (Modded)"
        description = "Various patches for use with Morphe, including Duolingo 6.109.5"
        source = "https://github.com/BeForU/morphe-patches"
        author = "hoodles"
        contact = "na"
        website = "https://morphe.software"
        license = "GPLv3"
    }
}

// Run the catalog exporter and APK checks against the same Patcher as the bundle.
// Keep the project classes off this classpath so the loader reads the finished .mpp.
val patcherTools = configurations.create("patcherTools") {
    isCanBeConsumed = false
    extendsFrom(configurations["patcherProvided"])
    attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
}

dependencies {
    patcherTools(kotlin("reflect"))
    patcherTools(libs.kotlinx.serialization.json)

    // Used by JsonGenerator.
    implementation(libs.gson)
    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)
    implementation(libs.morphe.patches.library)

    // Used to read exported symbol from ELF libraries
    implementation(libs.jelf)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.native.lib.loader) {
        // bundled version clashes with newer runtime dependency
        exclude(group = "org.slf4j", module = "slf4j-api")
    }

    compileOnly(project(":patches:stub"))
    compileOnly(libs.android.all)
    compileOnly(libs.slf4j.api)
}

tasks {
    register<Sync>("preparePatcherTools") {
        from(patcherTools)
        into(layout.buildDirectory.dir("patcher-tools"))
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }
    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }

    jvmToolchain(17)
}

java {
    targetCompatibility = JavaVersion.VERSION_17
    sourceCompatibility = JavaVersion.VERSION_17
}

plugins {
    kotlin("plugin.serialization") version "2.4.21"
}
