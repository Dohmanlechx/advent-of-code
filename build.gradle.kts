import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    kotlin("jvm") version "2.3.0" apply false
}

val yearPattern = Regex("\\d{4}")

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    repositories { mavenCentral() }

    extensions.configure<KotlinJvmProjectExtension> { jvmToolchain(25) }

    val year = name
    if (year.matches(yearPattern)) {
        // Only y<year>/ is compiled; anything else under the year folder is not part of the build.
        extensions.configure<SourceSetContainer> {
            named("main") {
                extensions.getByName<org.gradle.api.file.SourceDirectorySet>("kotlin").apply {
                    setSrcDirs(listOf("src/main/kotlin"))
                    include("y$year/**")
                }
            }
        }
        dependencies { "implementation"(project(":kotlin-common")) }
    }
}
