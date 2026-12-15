package aoc.harness

import aoc.Day
import aoc.NotImplemented
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.system.exitProcess

/**
 * Runs one day in this process and reports each part on stdout as an `AOC-RESULT` line.
 * Usage: `<year> <day> <inputPath>`. Started by the runner, one process per day.
 */
fun main(args: Array<String>) {
    if (args.size != 3) {
        System.err.println("usage: harness <year> <day> <inputPath>")
        exitProcess(2)
    }
    val year = args[0]
    val day = args[1].toInt()
    val input = readInput(Path.of(args[2]))
    val className = "y$year.Day%02d".format(day)

    val solution = try {
        Class.forName(className).getDeclaredConstructor().newInstance() as Day
    } catch (t: Throwable) {
        val reason = "cannot load $className: ${describe(t)}"
        for (part in 1..2) report(resultLine(part, "error", message = reason))
        return
    }

    solution.timeoutSeconds?.let { report("$LIMIT_PREFIX$it") }
    runPart(1) { solution.part1(input) }
    runPart(2) { solution.part2(input) }
}

/** The input as solutions see it: no `\r`, no trailing newlines, so CRLF checkouts and fresh downloads agree. */
fun readInput(path: Path): String = path.readText().replace("\r", "").trimEnd('\n')

private fun runPart(part: Int, solve: () -> Any?) {
    val start = System.nanoTime()
    val line = try {
        val answer = solve()
        val nanos = System.nanoTime() - start
        when (answer) {
            NotImplemented -> resultLine(part, "not_implemented")
            null, Unit -> resultLine(part, "error", message = "part returned no answer ($answer)")
            else -> resultLine(part, "ok", answer = answer.toString(), nanos = nanos)
        }
    } catch (t: Throwable) {
        resultLine(part, "error", message = describe(t))
    }
    report(line)
}

/** Exception type, message and the first stack frame inside a solution, e.g. `IndexOutOfBoundsException: ... (Day04.kt:9)`. */
private fun describe(t: Throwable): String {
    val root = generateSequence(t) { it.cause }.last()
    val frame = root.stackTrace.firstOrNull { it.className.matches(Regex("y\\d{4}\\..*")) }
    val where = frame?.let { " (${it.fileName}:${it.lineNumber})" } ?: ""
    return "${root::class.simpleName}: ${root.message}$where"
}

private fun report(line: String) {
    // Start on a fresh line in case the solution printed without a trailing newline.
    System.out.print("\n$line\n")
    System.out.flush()
}

/** Announces a day's own time limit (seconds) before its parts run; the runner then waits at least that long. */
const val LIMIT_PREFIX = "AOC-LIMIT "

/** One result line of the runner protocol. Answers are always JSON strings. */
fun resultLine(part: Int, status: String, answer: String? = null, nanos: Long? = null, message: String? = null): String {
    val fields = buildList {
        add("\"part\":$part")
        add("\"status\":${jsonString(status)}")
        if (answer != null) add("\"answer\":${jsonString(answer)}")
        if (nanos != null) add("\"nanos\":$nanos")
        if (message != null) add("\"message\":${jsonString(message)}")
    }
    return "AOC-RESULT {${fields.joinToString(",")}}"
}

private fun jsonString(s: String): String = buildString {
    append('"')
    for (c in s) {
        when (c) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            // Pure ASCII: the runner then reads the same answer whatever the console code page is (Windows).
            else -> if (c < ' ' || c.code > 0x7e) append("\\u%04x".format(c.code)) else append(c)
        }
    }
    append('"')
}
