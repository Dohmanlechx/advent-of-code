package aoc.runner

import com.github.ajalt.mordant.terminal.Terminal
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.system.exitProcess

/** A problem the user can fix; printed without a stack trace, exit code 2. */
class UsageError(message: String) : Exception(message)

data class Options(
    val year: Int? = null,
    val day: Int? = null,
    val all: Boolean = false,
    val timeoutSeconds: Long? = null,
    val accept: Boolean = false,
    val example: Int? = null,
    val output: Boolean = false,
) {
    /** A solution's own output is always shown for one day; for more days only on request, to keep the table readable. */
    val showOutput: Boolean get() = output || day != null
}

sealed interface Command {
    data object Interactive : Command
    data class Run(val options: Options) : Command
    data class New(val year: Int, val day: Int) : Command
}

const val USAGE = """usage:
  aoc                         interactive menu
  aoc <year> [<day>]          run a year or one day
  aoc --all                   run every year
  aoc new <year> <day>        scaffold a day (and the year, if new)
options:
  --timeout <seconds>         stop a day after this long (default 60, or the day's own limit)
  --accept                    save "new" answers as expected (year or day runs only)
  --example [<n>]             run a day on examples/<year>/<dd>[-n].txt
  --output                    show what solutions print (always shown for one day)"""

fun parseArgs(args: List<String>): Command {
    if (args.isEmpty()) return Command.Interactive
    if (args[0] == "new") {
        if (args.size != 3) throw UsageError("usage: aoc new <year> <day>")
        return Command.New(parseYear(args[1]), parseDay(args[2]))
    }
    var o = Options()
    val positional = mutableListOf<String>()
    var i = 0
    while (i < args.size) {
        when (val a = args[i]) {
            "--all" -> o = o.copy(all = true)
            "--accept" -> o = o.copy(accept = true)
            "--output" -> o = o.copy(output = true)
            "--timeout" -> {
                val v = args.getOrNull(++i)?.toLongOrNull()?.takeIf { it > 0 } ?: throw UsageError("--timeout needs a number of seconds")
                o = o.copy(timeoutSeconds = v)
            }
            "--example" -> {
                val n = args.getOrNull(i + 1)?.toIntOrNull()
                if (n != null) i++
                o = o.copy(example = n ?: 1)
            }
            "-h", "--help" -> throw UsageError(USAGE)
            else -> if (a.startsWith("-")) throw UsageError("unknown option $a\n$USAGE") else positional += a
        }
        i++
    }
    if (positional.size > 2) throw UsageError("too many arguments\n$USAGE")
    o = o.copy(year = positional.getOrNull(0)?.let(::parseYear), day = positional.getOrNull(1)?.let(::parseDay))
    if (o.all && o.year != null) throw UsageError("use either --all or a year, not both")
    if (o.accept && o.year == null) throw UsageError("--accept works on a year or day run, e.g. aoc 2025 1 --accept")
    if (o.example != null && o.day == null) throw UsageError("--example needs a day, e.g. aoc 2025 1 --example")
    if (o.example != null && o.accept) throw UsageError("--accept cannot be used with --example")
    if (!o.all && o.year == null) throw UsageError("nothing to run\n$USAGE")
    return Command.Run(o)
}

private fun parseYear(s: String) = s.toIntOrNull()?.takeIf { it in 1000..9999 } ?: throw UsageError("'$s' is not a year")
private fun parseDay(s: String) = s.toIntOrNull()?.takeIf { it in 1..25 } ?: throw UsageError("'$s' is not a day (1-25)")

fun main(args: Array<String>) {
    val root = Path.of(System.getProperty("aoc.root") ?: System.getenv("AOC_ROOT") ?: ".").toAbsolutePath().normalize()
    val terminal = Terminal()
    val app = App(Repo(root), terminal)
    val code = try {
        when (val command = parseArgs(args.toList())) {
            Command.Interactive -> Interactive(app, terminal).loop()
            is Command.Run -> app.run(command.options).exitCode
            is Command.New -> Scaffold(app.repo, app.inputs, terminal).newDay(command.year, command.day)
        }
    } catch (e: UsageError) {
        System.err.println(e.message)
        2
    } catch (e: AnswersFile.Malformed) {
        System.err.println(e.message)
        2
    }
    exitProcess(code)
}

/** Runs years and days and prints the results. */
class App(val repo: Repo, private val terminal: Terminal) {
    val inputs = Inputs(repo)
    private val runner = DayRunner()

    data class Outcome(val exitCode: Int, val reports: List<DayReport>)

    /** Runs what [o] selects; the exit code is nonzero if any part failed, errored or timed out. */
    fun run(o: Options): Outcome {
        val targets = select(o)
        val answers = targets.associate { (year, _) -> year.number to AnswersFile.read(repo.answers(year.number), repo.answersName(year.number)) }
        if (o.example != null) {
            val path = repo.example(targets.single().first.number, targets.single().second.single(), o.example)
            if (!path.exists()) throw UsageError("No example file ${repo.root.relativize(path)} - paste the example from the puzzle text there")
        }
        val table = Table(terminal)
        table.header()
        val all = mutableListOf<DayReport>()
        for ((year, days) in targets) {
            val reports = days.map { day -> runDay(year, day, answers.getValue(year.number), o).also(table::day) }
            if (days.size > 1) table.yearTotal(year.number, reports)
            all += reports
            if (o.accept) accept(reports)
        }
        table.summary(all)
        return Outcome(if (all.flatMap { it.parts }.any { it.status.failsRun }) 1 else 0, all)
    }

    private fun select(o: Options): List<Pair<Year, List<Int>>> {
        val years = repo.years()
        if (o.all) return years.map { it to it.days }
        val year = years.firstOrNull { it.number == o.year }
            ?: throw UsageError("No year ${o.year}. Years: ${years.joinToString(", ") { "${it.number}" }}")
        if (o.day == null) return listOf(year to year.days)
        if (o.day !in year.days) throw UsageError("No day ${o.day} in ${year.number}. Days: ${year.days.joinToString(", ") { dd(it) }}")
        return listOf(year to listOf(o.day))
    }

    private fun runDay(year: Year, day: Int, expected: Map<PartKey, String>, o: Options): DayReport {
        fun skipped(reason: String, notes: List<String> = emptyList()) = DayReport(year.number, day, (1..2).map { PartRow(year.number, day, it, null, Status.Skipped(reason), null) }, null, notes)

        val input = if (o.example != null) {
            repo.example(year.number, day, o.example)
        } else {
            when (val outcome = inputs.ensure(year.number, day)) {
                is InputOutcome.Ready -> outcome.path
                is InputOutcome.Unavailable -> return skipped(outcome.reason, listOfNotNull(outcome.hint))
            }
        }
        val launch = when (val l = runner.launch(year, day, input)) {
            is Launch.Command -> l
            is Launch.Unavailable -> return skipped(l.reason)
        }
        val outcome = runner.run(launch, o.timeoutSeconds)
        val notes = mutableListOf<String>()
        val parts = (1..2).map { part ->
            val key = PartKey(day, part)
            when (val r = outcome.results[part]) {
                is PartResult.Ok -> {
                    val exp = expected[key]
                    val status = when {
                        o.example != null -> Status.Example
                        exp == null -> Status.New
                        exp == r.answer -> Status.Pass
                        else -> Status.Fail(exp)
                    }
                    PartRow(year.number, day, part, r.answer, status, r.nanos)
                }
                is PartResult.NotImplemented -> PartRow(year.number, day, part, null, Status.NotImplemented, null)
                is PartResult.Error -> {
                    notes += "part $part: ${r.message}"
                    PartRow(year.number, day, part, null, Status.Error(r.message), null)
                }
                null -> PartRow(year.number, day, part, null, if (outcome.timedOut) Status.Timeout else Status.Error("crashed"), null)
            }
        }
        if (outcome.timedOut) {
            notes += "stopped after ${outcome.limitSeconds}s (change with --timeout)"
        } else if (outcome.results.size < 2) {
            notes += "process exited with code ${outcome.exitCode} before reporting every part"
            notes += outcome.stderrTail
        }
        val output = if (o.showOutput) outcome.output else SolutionOutput(emptyList(), 0)
        return DayReport(year.number, day, parts, outcome.wallNanos, notes, output)
    }

    /** Adds every `new` answer in [reports] to its year's answers file; existing lines are never changed. */
    fun accept(reports: List<DayReport>) {
        val byYear = reports.flatMap { it.parts }.filter { it.status == Status.New && it.answer != null }.groupBy { it.year }
        if (byYear.isEmpty()) terminal.println("No new answers to accept.")
        for ((year, rows) in byYear) {
            val added = AnswersFile.append(repo.answers(year), rows.associate { PartKey(it.day, it.part) to it.answer!! })
            added.forEach { terminal.println("Accepted ${repo.answersName(year)}: $it") }
        }
    }
}
