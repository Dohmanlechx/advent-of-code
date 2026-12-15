plugins {
    application
}

val yearPattern = Regex("\\d{4}")

dependencies {
    implementation(project(":kotlin-common"))
    // Every Kotlin year lands on the runner's classpath, so the harness it spawns can load any day.
    rootDir.listFiles()!!
        .filter { it.isDirectory && it.name.matches(yearPattern) && !it.resolve("pubspec.yaml").exists() }
        .forEach { implementation(project(":${it.name}")) }
    implementation("com.github.ajalt.mordant:mordant:3.0.2")

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Fixture years used by the end-to-end tests are compiled into the test classpath.
sourceSets.test {
    kotlin.srcDir("src/test/fixtures/root/1999/src/main/kotlin")
    kotlin.srcDir("src/test/fixtures/root/2999/src/main/kotlin")
}

application {
    mainClass.set("aoc.runner.MainKt")
}

// The launchers start the runner with the toolchain JDK, never JAVA_HOME / PATH java.
val aocJava by tasks.registering {
    val launcher = javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(25)) }
    val javaPath = launcher.map { it.executablePath.asFile.absolutePath }
    val out = rootProject.layout.buildDirectory.file("aoc-java")
    inputs.property("java", javaPath)
    outputs.file(out)
    doLast { out.get().asFile.writeText(javaPath.get()) }
}

tasks.named("installDist") { dependsOn(aocJava) }

tasks.test {
    useJUnitPlatform()
    dependsOn(aocJava)
    systemProperty("aoc.fixtures", file("src/test/fixtures").absolutePath)
    // ./gradlew test -Paoc.dart=/nonexistent simulates a machine without Dart.
    providers.gradleProperty("aoc.dart").orNull?.let { environment("AOC_DART", it) }
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
