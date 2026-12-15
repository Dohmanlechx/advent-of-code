package aoc.runner

import com.github.ajalt.mordant.terminal.Terminal
import kotlin.io.path.createDirectories
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.writeText

/** `aoc new <year> <day>`: creates the day (and the year when it is new). Only Kotlin is scaffolded. */
class Scaffold(private val repo: Repo, private val inputs: Inputs, private val terminal: Terminal) {

    fun newDay(year: Int, day: Int): Int {
        val yearDir = repo.root.resolve("$year")
        if (yearDir.resolve("pubspec.yaml").exists()) throw UsageError("$year is a Dart year; add the day by hand")
        val file = yearDir.resolve("src/main/kotlin/y$year/Day${dd(day)}.kt")
        if (file.exists()) throw UsageError("${repo.root.relativize(file)} already exists; not overwriting it")

        if (!yearDir.exists()) {
            yearDir.createDirectories()
            created(yearDir)
        }
        val answers = repo.answers(year)
        if (!answers.exists()) {
            answers.createParentDirectories()
            answers.writeText("")
            created(answers)
        }
        file.createParentDirectories()
        file.writeText(template(year, day))
        created(file)
        val example = repo.example(year, day, 1)
        if (!example.exists()) {
            example.createParentDirectories()
            example.writeText("")
            created(example)
        }
        when (val input = inputs.ensure(year, day)) {
            is InputOutcome.Ready -> created(input.path)
            is InputOutcome.Unavailable -> terminal.println("Input not fetched: ${input.reason}" + (input.hint?.let { " - $it" } ?: ""))
        }
        terminal.println("Next: paste the example into ${repo.root.relativize(example)}, then run: aoc $year $day --example")
        return 0
    }

    private fun created(path: java.nio.file.Path) = terminal.println("Created ${repo.root.relativize(path)}")

    private fun template(year: Int, day: Int) = """
        |package y$year
        |
        |import aoc.Day
        |import aoc.NotImplemented
        |import aoc.runHere
        |
        |class Day${dd(day)} : Day {
        |    override fun part1(input: String): Any? = NotImplemented
        |
        |    override fun part2(input: String): Any? = NotImplemented
        |}
        |
        |fun main() {
        |    Day${dd(day)}().runHere()
        |}
        |
    """.trimMargin()
}
