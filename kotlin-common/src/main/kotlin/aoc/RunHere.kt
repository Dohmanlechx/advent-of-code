package aoc

import aoc.harness.readInput
import java.nio.file.Path
import kotlin.io.path.exists

/**
 * Runs a day right here in this JVM, so the IDE's run/debug button on a day file works with breakpoints.
 * Each day file has `fun main() { DayNN().runHere() }`. Exceptions are not caught, so the debugger stops on them.
 * For the full check against expected answers, use `./aoc <year> <day>`.
 *
 * @param example run on an example instead of the input: `runHere(example = 1)` reads
 *   `examples/<year>/<dd>.txt`, `runHere(example = 2)` reads `examples/<year>/<dd>-2.txt`, and so on.
 *   Null (the default) reads `inputs/<year>/<dd>.txt`.
 * @param start where to look for the repo root (the folder with settings.gradle.kts); defaults to the
 *   working directory, which the IDE sets to the project or module folder.
 */
fun Day.runHere(example: Int? = null, start: Path = Path.of(System.getProperty("user.dir"))) {
    val (year, day) = yearAndDay()
    val root = findRepoRoot(start)
    val dd = "%02d".format(day)
    val file = if (example == null) {
        root.resolve("inputs/$year/$dd.txt")
    } else {
        root.resolve("examples/$year/$dd" + (if (example == 1) "" else "-$example") + ".txt")
    }
    check(file.exists()) {
        if (example == null) {
            "No input at $file - run ./aoc $year $day once to download it"
        } else {
            "No example at $file - paste the example from the puzzle there"
        }
    }
    val input = readInput(file)
    for ((part, solve) in listOf(1 to ::part1, 2 to ::part2)) {
        val started = System.nanoTime()
        val answer = solve(input)
        val ms = (System.nanoTime() - started) / 1e6
        val shown = if (answer === NotImplemented) "not implemented" else answer.toString()
        println("$year day $dd part $part: $shown (%.1f ms)".format(java.util.Locale.ROOT, ms))
    }
}

/** The nearest folder at or above [start] that holds settings.gradle.kts: the repo root. */
fun findRepoRoot(start: Path): Path = generateSequence(start.toAbsolutePath().normalize()) { it.parent }
    .firstOrNull { it.resolve("settings.gradle.kts").exists() }
    ?: error("Not inside the AdventOfCode repo: no settings.gradle.kts at or above $start")

/** Year and day from the class name, e.g. y2026.Day01 -> (2026, 1). */
private fun Day.yearAndDay(): Pair<Int, Int> {
    val m = Regex("""y(\d{4})\.Day(\d{2})""").matchEntire(this::class.java.name)
        ?: error("${this::class.java.name} is not named y<year>.Day<NN>")
    return m.groupValues[1].toInt() to m.groupValues[2].toInt()
}
