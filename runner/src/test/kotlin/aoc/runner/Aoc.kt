package aoc.runner

import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.io.path.copyToRecursively
import kotlin.io.path.createDirectories
import kotlin.io.path.exists

/** Output of one runner process, as a user would see it in the terminal. */
data class Run(val exitCode: Int, val out: String, val err: String) {
    val lines: List<String> get() = out.lines()

    /** The table row for one part, e.g. row(1999, 1, 1). */
    fun row(year: Int, day: Int, part: Int): String =
        lines.firstOrNull { Regex("^\\s*$year\\s+${"%02d".format(day)}\\s+$part\\s").containsMatchIn(it) }
            ?: error("no row for $year day $day part $part in:\n$out\n--- stderr ---\n$err")

    fun hasRow(year: Int, day: Int, part: Int): Boolean =
        lines.any { Regex("^\\s*$year\\s+${"%02d".format(day)}\\s+$part\\s").containsMatchIn(it) }
}

/**
 * A throwaway copy of the fixture repo root, plus a way to run the real runner against it as a separate process.
 * The runner gets the test JVM's classpath, which contains the compiled fixture days.
 */
class FixtureRepo {
    val root: Path = Files.createTempDirectory("aoc-fixture")

    init {
        val fixtures = Path.of(System.getProperty("aoc.fixtures"))
        @OptIn(kotlin.io.path.ExperimentalPathApi::class)
        fixtures.resolve("root").copyToRecursively(root, followLinks = false, overwrite = false)
        val dartCommon = fixtures.resolve("../../../../dart-common").normalize()
        if (dartCommon.exists()) {
            @OptIn(kotlin.io.path.ExperimentalPathApi::class)
            dartCommon.copyToRecursively(root.resolve("dart-common").also { it.createDirectories() }, followLinks = false, overwrite = true)
        }
    }

    fun file(relative: String): Path = root.resolve(relative)

    fun run(vararg args: String, env: Map<String, String> = emptyMap(), stdin: String = "", timeoutSeconds: Long = 120): Run {
        val command = runnerCommand(root) + args
        val pb = ProcessBuilder(command)
        pb.environment().remove("AOC_SESSION")
        pb.environment()["AOC_BASE_URL"] = "http://127.0.0.1:1" // never the real site
        pb.environment().putAll(env)
        val p = pb.start()
        p.outputStream.use { it.write(stdin.toByteArray()) }
        val out = StringBuilder()
        val err = StringBuilder()
        val tOut = Thread { out.append(p.inputStream.bufferedReader().readText()) }.apply { start() }
        val tErr = Thread { err.append(p.errorStream.bufferedReader().readText()) }.apply { start() }
        if (!p.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
            p.destroyForcibly()
            error("runner did not finish within $timeoutSeconds s")
        }
        tOut.join(); tErr.join()
        return Run(p.exitValue(), stripAnsi(out.toString()), stripAnsi(err.toString()))
    }
}

private val ANSI = Regex("\u001B\\[[0-9;]*m")

fun stripAnsi(s: String) = ANSI.replace(s, "")

/** How the launchers start the runner, pointed at [root]. */
fun runnerCommand(root: Path): List<String> = listOf(
    ProcessHandle.current().info().command().get(),
    "--enable-native-access=ALL-UNNAMED",
    "-cp", System.getProperty("java.class.path"),
    "-Daoc.root=$root",
    "aoc.runner.MainKt",
)

/** The Dart SDK the runner would use: AOC_DART if set, else `dart` on PATH. Null when there is none. */
fun dartExecutable(): String? {
    System.getenv("AOC_DART")?.let { return if (java.io.File(it).canExecute()) it else null }
    val names = if (System.getProperty("os.name").lowercase().contains("win")) listOf("dart.exe", "dart.bat") else listOf("dart")
    return (System.getenv("PATH") ?: "").split(java.io.File.pathSeparator)
        .flatMap { dir -> names.map { java.io.File(dir, it) } }
        .firstOrNull { it.isFile && it.canExecute() }?.absolutePath
}

/** Dart is optional: tests that need it are skipped, not failed, on a machine without it. */
fun assumeDart() = org.junit.jupiter.api.Assumptions.assumeTrue(dartExecutable() != null, "Dart SDK not installed")
