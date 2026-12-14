package aoc.runner

import java.io.File
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.io.path.absolutePathString

/** What one harness process produced. */
data class ProcessOutcome(
    val results: Map<Int, PartResult>,
    val wallNanos: Long,
    val timedOut: Boolean,
    val exitCode: Int?,
    val stderrTail: List<String>,
    val limitSeconds: Long,
)

sealed interface Launch {
    data class Command(val command: List<String>, val workDir: Path) : Launch
    data class Unavailable(val reason: String) : Launch
}

/** Starts one harness process per day and reads its result lines. */
class DayRunner(private val env: Map<String, String> = System.getenv()) {

    fun launch(year: Year, day: Int, input: Path): Launch = when (year.language) {
        Language.KOTLIN -> {
            // The runner's own JVM and classpath: it depends on every Kotlin year, so all days are on it.
            val java = ProcessHandle.current().info().command().orElse("java")
            Launch.Command(
                listOf(java, "-cp", absoluteClasspath(), HARNESS_MAIN, "${year.number}", "$day", input.absolutePathString()),
                year.dir,
            )
        }
        Language.DART -> {
            val dart = findDart() ?: return Launch.Unavailable("dart not found")
            Launch.Command(listOf(dart, "run", "bin/harness.dart", "${year.number}", "$day", input.absolutePathString()), year.dir)
        }
    }

    fun run(launch: Launch.Command, explicitTimeout: Long?): ProcessOutcome {
        val start = System.nanoTime()
        val process = ProcessBuilder(launch.command).directory(launch.workDir.toFile()).start()
        process.outputStream.close()
        val results = java.util.concurrent.ConcurrentHashMap<Int, PartResult>()
        val limitSeconds = java.util.concurrent.atomic.AtomicLong(effectiveTimeout(explicitTimeout, null, DEFAULT_TIMEOUT))
        val stderr = java.util.concurrent.ConcurrentLinkedDeque<String>()
        val outReader = Thread {
            process.inputStream.bufferedReader().forEachLine { line ->
                ResultLine.parse(line)?.let { results[it.part] = it }
                ResultLine.parseLimit(line)?.let { s -> limitSeconds.set(effectiveTimeout(explicitTimeout, s, DEFAULT_TIMEOUT)) }
            }
        }.apply { isDaemon = true; start() }
        val errReader = Thread {
            process.errorStream.bufferedReader().forEachLine { line ->
                stderr.addLast(line)
                while (stderr.size > STDERR_TAIL) stderr.pollFirst()
            }
        }.apply { isDaemon = true; start() }

        var finished = false
        while (!finished) {
            val left = start + TimeUnit.SECONDS.toNanos(limitSeconds.get()) - System.nanoTime()
            if (left <= 0) break
            finished = process.waitFor(minOf(left, POLL_NANOS), TimeUnit.NANOSECONDS)
        }
        val wall = System.nanoTime() - start
        if (!finished) {
            process.descendants().forEach { it.destroyForcibly() }
            process.destroyForcibly()
            process.waitFor(5, TimeUnit.SECONDS)
        }
        outReader.join(2000)
        errReader.join(2000)
        return ProcessOutcome(results.toMap(), wall, !finished, if (finished) process.exitValue() else null, stderr.toList(), limitSeconds.get())
    }

    /** The harness starts in the year folder, so relative entries (the launchers pass a relative lib wildcard) are made absolute. */
    private fun absoluteClasspath(): String = System.getProperty("java.class.path")
        .split(File.pathSeparator)
        .joinToString(File.pathSeparator) { entry ->
            if (entry.endsWith("*")) File(entry.removeSuffix("*")).absolutePath + File.separator + "*" else File(entry).absolutePath
        }

    private fun findDart(): String? {
        env["AOC_DART"]?.let { return if (File(it).canExecute()) it else null }
        val windows = System.getProperty("os.name").lowercase().contains("win")
        val names = if (windows) listOf("dart.exe", "dart.bat") else listOf("dart")
        return (env["PATH"] ?: "").split(File.pathSeparator).asSequence()
            .flatMap { dir -> names.asSequence().map { File(dir, it) } }
            .firstOrNull { it.isFile && it.canExecute() }?.absolutePath
    }

    companion object {
        const val HARNESS_MAIN = "aoc.harness.HarnessKt"
        const val DEFAULT_TIMEOUT = 60L
        private const val STDERR_TAIL = 8
        private val POLL_NANOS = TimeUnit.MILLISECONDS.toNanos(200)
    }
}

/** The time limit for one day: an explicit --timeout always wins; otherwise a known-slow day may ask for more than the default. */
fun effectiveTimeout(explicit: Long?, declared: Long?, default: Long): Long = explicit ?: maxOf(default, declared ?: 0)
