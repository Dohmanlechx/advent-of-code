package aoc.runner

import com.github.ajalt.mordant.rendering.TextStyles.bold
import com.github.ajalt.mordant.terminal.Terminal

/** `aoc` with no arguments: pick a year, then a day or all days, see the results, and back to the menu. */
class Interactive(private val app: App, private val terminal: Terminal) {
    private val stdin = System.`in`.bufferedReader()

    fun loop(): Int {
        while (true) {
            val years = app.repo.years()
            if (years.isEmpty()) throw UsageError("No years found in ${app.repo.root}")
            terminal.println(bold("Years"))
            years.forEachIndexed { i, y -> terminal.println("  ${i + 1}) ${y.number}  (${y.days.size} days, ${y.language.name.lowercase()})") }
            val yearPick = ask("Pick a year (q to quit): ") ?: return 0
            if (yearPick == "q") return 0
            val year = yearPick.toIntOrNull()?.let { years.getOrNull(it - 1) } ?: continue

            terminal.println(bold("Days of ${year.number}"))
            terminal.println("  0) all days")
            year.days.forEachIndexed { i, d -> terminal.println("  ${i + 1}) ${dd(d)}") }
            val dayPick = ask("Pick a day (Enter to go back, q to quit): ") ?: return 0
            if (dayPick == "q") return 0
            val index = dayPick.toIntOrNull() ?: continue
            val day = if (index == 0) null else year.days.getOrNull(index - 1) ?: continue

            val outcome = app.run(Options(year = year.number, day = day))
            val hasNew = outcome.reports.any { r -> r.parts.any { it.status == Status.New } }
            val prompt = if (hasNew) "a) accept new answers, Enter) back to menu, q) quit: " else "Enter) back to menu, q) quit: "
            when (ask(prompt)) {
                null, "q" -> return 0
                "a" -> if (hasNew) app.accept(outcome.reports)
            }
        }
    }

    private fun ask(prompt: String): String? {
        terminal.print(prompt)
        return stdin.readLine()?.trim()
    }
}
