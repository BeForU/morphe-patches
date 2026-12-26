rootProject.name = "morphe-patches"

pluginManagement {
    // Optional source build in place of the Gradle Plugin Portal artifact.
    providers.environmentVariable("MORPHE_PUBLIC_BUILD_SOURCES").orNull?.let {
        includeBuild("$it/gradle-plugin")
    }
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
}

settings {
    extensions {
        defaultNamespace = "hoodles.morphe.extension"

        // Must resolve to an absolute path (not relative),
        // otherwise the extensions in subfolders will fail to find the proguard config.
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}

include(":patches:stub")

providers.environmentVariable("MORPHE_PUBLIC_BUILD_SOURCES").orNull?.let { sourceRoot ->
    val directory = file(sourceRoot)
    includeBuild(directory.resolve("patcher")) {
        dependencySubstitution {
            substitute(module("io.github.morpheapp:morphe-patcher")).using(project(":"))
        }
    }
    includeBuild(directory.resolve("patches-library")) {
        dependencySubstitution {
            substitute(module("io.github.morpheapp:morphe-patches-library")).using(project(":patch-library"))
            substitute(module("io.github.morpheapp:morphe-extensions-library")).using(project(":extension-library"))
        }
    }
}
