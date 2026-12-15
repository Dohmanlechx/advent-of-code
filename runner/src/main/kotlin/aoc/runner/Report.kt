package aoc.runner

import com.github.ajalt.mordant.rendering.TextColors.brightBlue
import com.github.ajalt.mordant.rendering.TextColors.gray
import com.github.ajalt.mordant.rendering.TextColors.green
import com.github.ajalt.mordant.rendering.TextColors.red
import com.github.ajalt.mordant.rendering.TextColors.yellow
import com.github.ajalt.mordant.rendering.TextStyle
import com.github.ajalt.mordant.rendering.TextStyles.bold
import com.github.ajalt.mordant.terminal.Terminal

/** The verdict for one part on one run. */
sealed class Status(val label: String, val failsRun: Boolean, val summaryName: String) {
    data object Pass : Status("pass", false, "pass")
    data class Fail(val expected: String) : Status("FAIL (expected ${oneLine(expected)})", true, "FAIL")
    data object New : Status("new", false, "new")
    data object NotImplemented : Status("not implemented", false, "not implemented")
    data class Error(val hint: String) : Status("error", true, "error")
    data object Timeout : Status("timeout", true, "timeout")
    data class Skipped(val reason: String) : Status("skipped ($reason)", false, "skipped")
    data object Example : Status("example", false, "example")
}

data class PartRow(val year: Int, val day: Int, val part: Int, val answer: String?, val status: Status, val solveNanos: Long?)

data class DayReport(
    val year: Int,
    val day: Int,
    val parts: List<PartRow>,
    val wallNanos: Long?,
    val notes: List<String>,
    val output: SolutionOutput = SolutionOutput(emptyList(), 0),
)

/** Prints rows as days finish, then totals and a summary line. */
class Table(private val terminal: Terminal) {
    private val summaryOrder = listOf("pass", "FAIL", "new", "not implemented", "error", "timeout", "skipped", "example")

    fun header() {
        terminal.println(bold(row("Year", "Day", "Part", "Answer", "Status", "Solve", "Wall")))
    }

    fun day(report: DayReport) {
        for (p in report.parts) {
            val wall = if (p.part == 1) report.wallNanos?.let(::formatDuration) ?: "" else ""
            val line = row(
                "${p.year}",
                dd(p.day),
                "${p.part}",
                oneLine(p.answer ?: ""),
                p.status.label,
                p.solveNanos?.let(::formatDuration) ?: "",
                wall,
            )
            terminal.println(styleFor(p.status)(line))
            if (p.answer != null && p.answer.contains('\n')) {
                p.answer.lines().forEach { terminal.println("            $it") }
            }
        }
        // Printed verbatim (no markup parsing), after a gray gutter that marks it as the solution's own output.
        report.output.lines.forEach { terminal.println(gray("            | ") + it) }
        if (report.output.omitted > 0) terminal.println(gray("            | ... ${report.output.omitted} more lines"))
        report.notes.forEach { terminal.println(gray("            ! $it")) }
    }

    fun yearTotal(year: Int, days: List<DayReport>) {
        val solve = days.flatMap { it.parts }.mapNotNull { it.solveNanos }.sum()
        val wall = days.mapNotNull { it.wallNanos }.sum()
        terminal.println(bold(row("Total $year", "", "", "", "", formatDuration(solve), formatDuration(wall))))
    }

    fun summary(days: List<DayReport>) {
        val counts = days.flatMap { it.parts }.groupingBy { it.status.summaryName }.eachCount()
        val text = summaryOrder
            .filter { it == "pass" || it == "FAIL" || (counts[it] ?: 0) > 0 }
            .joinToString(", ") { "${counts[it] ?: 0} $it" }
        terminal.println()
        terminal.println(bold(text))
    }

    private fun row(year: String, day: String, part: String, answer: String, status: String, solve: String, wall: String): String {
        val y = if (year.length > 4) year.padEnd(15) else year.padEnd(4) + "  " + day.padEnd(3) + "  " + part.padEnd(4)
        return "$y  ${answer.padEnd(20)}  ${status.padEnd(28)}  ${solve.padStart(9)}  ${wall.padStart(9)}"
    }

    private fun styleFor(status: Status): TextStyle = when (status) {
        Status.Pass -> green
        is Status.Fail, is Status.Error, Status.Timeout -> red
        Status.New -> yellow
        Status.Example -> brightBlue
        Status.NotImplemented, is Status.Skipped -> gray
    }
}

/** Shows a multi-line answer on one line in the table; the full drawing is printed below the row. */
fun oneLine(s: String) = if (s.contains('\n')) "(drawing, ${s.lines().size} lines)" else s

fun formatDuration(nanos: Long): String = when {
    nanos < 1_000_000 -> "${nanos / 1_000}us"
    nanos < 1_000_000_000 -> "%.1fms".format(java.util.Locale.ROOT, nanos / 1e6)
    else -> "%.2fs".format(java.util.Locale.ROOT, nanos / 1e9)
}
