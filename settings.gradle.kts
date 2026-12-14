plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "AdventOfCode"

include("kotlin-common", "runner")

// Every Kotlin year folder (20XX/ without a pubspec.yaml) is a subproject. A new year needs no edit here.
rootDir.listFiles()!!
    .filter { it.isDirectory && it.name.matches(Regex("\\d{4}")) && !it.resolve("pubspec.yaml").exists() }
    .sortedBy { it.name }
    .forEach { include(it.name) }
