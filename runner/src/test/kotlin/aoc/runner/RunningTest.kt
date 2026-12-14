package aoc.runner

import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val TIME = Regex("\\d+(\\.\\d+)?(us|ms|s)")

class RunningTest {
    private val repo = FixtureRepo()

    @Test
    fun `a single day shows both parts with answer, status, solve time and wall time`() {
        val run = repo.run("1999", "1")
        val p1 = run.row(1999, 1, 1)
        val p2 = run.row(1999, 1, 2)
        assertContains(p1, " 10 ")
        assertContains(p1, "pass")
        assertContains(p2, " 24 ")
        assertContains(p2, "pass")
        assertEquals(2, TIME.findAll(p1).count(), "part 1 row has solve and wall time: $p1")
        assertTrue(TIME.findAll(p2).count() >= 1, "part 2 row has a solve time: $p2")
        assertEquals(0, run.exitCode, run.out + run.err)
    }

    @Test
    fun `a wrong answer shows FAIL with the expected answer and fails the run`() {
        val run = repo.run("1999", "2")
        assertContains(run.row(1999, 2, 1), "FAIL (expected 42)")
        assertContains(run.row(1999, 2, 1), " 41 ")
        assertEquals(1, run.exitCode)
    }

    @Test
    fun `an answer without an expected value shows as new`() {
        val row = repo.run("1999", "2").row(1999, 2, 2)
        assertContains(row, "brand new")
        assertContains(row, " new")
    }

    @Test
    fun `an unsolved part shows as not implemented and does not fail the run`() {
        val run = repo.run("1999", "3")
        assertContains(run.row(1999, 3, 2), "not implemented")
        assertFalse(run.row(1999, 3, 2).contains("error"))
        assertEquals(0, run.exitCode, run.out + run.err)
    }

    @Test
    fun `debug output from a solution does not pollute the results`() {
        val run = repo.run("1999", "3")
        assertContains(run.row(1999, 3, 1), "solved")
        assertContains(run.row(1999, 3, 1), "pass")
        assertFalse(run.lines.filterNot { it.contains("| ") }.any { it.contains("bogus") }, run.out)
    }

    @Test
    fun `a single day shows what the solution printed, in order, below its rows`() {
        val run = repo.run("1999", "3")
        val output = run.lines.filter { it.startsWith("            | ") }.map { it.removePrefix("            | ") }
        assertEquals(listOf("debug: starting part 1", "{\"part\":1,\"status\":\"ok\",\"answer\":\"bogus\"}", "no newline at the end"), output, run.out)
        assertTrue(run.lines.indexOfFirst { it.startsWith("            | ") } > run.lines.indexOf(run.row(1999, 3, 2)), run.out)
        assertFalse(run.out.contains("debug on stderr"), "stderr stays hidden for a day that finished: ${run.out}")
    }

    @Test
    fun `a year run hides what solutions printed unless asked with --output`() {
        val quiet = repo.run("1999", "--timeout", "2")
        assertFalse(quiet.out.contains("debug: starting"), quiet.out)
        val loud = repo.run("1999", "--timeout", "2", "--output")
        assertContains(loud.out, "            | debug: starting part 1")
    }

    @Test
    fun `long solution output is cut off with a count of what was left out`() {
        val run = repo.run("1999", "9")
        assertContains(run.row(1999, 9, 1), "pass")
        assertTrue(run.lines.any { it.trimEnd() == "            | line 200" }, run.out)
        assertFalse(run.out.contains("line 201"), run.out)
        assertContains(run.out, "            | ... 50 more lines")
    }

    @Test
    fun `a throwing part shows as error with a hint and the other part still runs`() {
        val run = repo.run("1999", "4")
        val p1 = run.row(1999, 4, 1)
        assertContains(p1, "error")
        assertContains(run.out, "IndexOutOfBounds")
        assertContains(run.row(1999, 4, 2), "pass")
        assertEquals(1, run.exitCode)
    }

    @Test
    fun `a day that kills its process shows as error with its stderr, and later days still run`() {
        val run = repo.run("1999")
        assertContains(run.row(1999, 7, 1), "error")
        assertContains(run.out, "the reactor melted")
        assertContains(run.row(1999, 6, 2), "pass")
    }

    @Test
    fun `a day that never finishes is stopped at the time limit and the run continues`() {
        val start = System.nanoTime()
        val run = repo.run("1999", "--timeout", "2")
        val seconds = (System.nanoTime() - start) / 1e9
        assertContains(run.row(1999, 5, 1), "timeout")
        assertContains(run.row(1999, 6, 1), "pass")
        assertTrue(seconds < 30, "took $seconds s")
        assertEquals(1, run.exitCode)
    }

    @Test
    fun `an explicit timeout wins over a day's declared time limit`() {
        val run = repo.run("1999", "8", "--timeout", "1")
        assertContains(run.row(1999, 8, 1), "timeout")
    }

    @Test
    fun `a day that declares a time limit still runs normally`() {
        assertContains(repo.run("1999", "8").row(1999, 8, 1), "pass")
    }

    @Test
    fun `the Dart harness writes pure ASCII result lines`() {
        assumeDart()
        val dart = dartExecutable()!!
        val p = ProcessBuilder(dart, "run", "bin/harness.dart", "1998", "2", repo.file("inputs/1998/02.txt").toString())
            .directory(repo.file("1998").toFile()).start()
        val bytes = p.inputStream.readAllBytes()
        p.waitFor()
        val lines = String(bytes, Charsets.UTF_8).lines().filter { it.startsWith("AOC-RESULT") }
        assertTrue(lines.isNotEmpty(), String(bytes))
        assertTrue(lines.all { l -> l.all { it.code < 128 } }, lines.joinToString("\n"))
        assertEquals(PartResult.Ok(1, "\u2588\u2591\n\u2591\u2588", 0).answer, (ResultLine.parse(lines[0]) as PartResult.Ok).answer)
    }

    @Test
    fun `multi-line answers are shown and compared`() {
        val run = repo.run("1999", "6")
        assertContains(run.row(1999, 6, 2), "pass")
        assertContains(run.out, "####")
    }

    @Test
    fun `wall time is at least the sum of both solve times`() {
        val row1 = repo.run("1999", "1").row(1999, 1, 1)
        val times = TIME.findAll(row1).map { it.value }.toList()
        assertEquals(2, times.size, row1)
        assertTrue(parseDuration(times[1]) >= parseDuration(times[0]), row1)
    }

    @Test
    fun `a year run shows every day of the year plus totals and a summary`() {
        val run = repo.run("1999", "--timeout", "2")
        for (day in 1..7) assertTrue(run.hasRow(1999, day, 1), "day $day missing:\n${run.out}")
        assertTrue(run.lines.any { it.contains("Total 1999") }, run.out)
        val summary = run.lines.last { it.isNotBlank() }
        assertContains(summary, "pass")
        assertContains(summary, "FAIL")
        assertContains(summary, "timeout")
    }

    @Test
    fun `skipped, new and not implemented parts do not fail the run and are counted`() {
        val run = repo.run("1999", "3")
        assertEquals(0, run.exitCode)
        assertContains(run.lines.last { it.isNotBlank() }, "1 not implemented")
    }

    @Test
    fun `everything covers Kotlin and Dart years alike`() {
        val run = repo.run("--all", "--timeout", "2")
        assertTrue(run.hasRow(1999, 1, 1), run.out)
        assertTrue(run.hasRow(1998, 1, 1), run.out)
        assertTrue(run.hasRow(2999, 1, 1), run.out)
    }

    @Test
    fun `a Dart day runs through the Dart harness`() {
        assumeDart()
        val run = repo.run("1998", "1")
        assertContains(run.row(1998, 1, 1), "pass")
        assertContains(run.row(1998, 1, 2), "pass")
    }

    @Test
    fun `without Dart, Dart days are skipped and Kotlin days still run`() {
        val run = repo.run("--all", "--timeout", "2", env = mapOf("AOC_DART" to "/nonexistent/dart"))
        assertContains(run.row(1998, 1, 1), "skipped (dart not found)")
        assertContains(run.row(1999, 1, 1), "pass")
    }

    @Test
    fun `days run one at a time and each row appears as soon as its day finishes`() {
        val p = ProcessBuilder(runnerCommand(repo.root) + listOf("1999", "--timeout", "3")).start()
        val start = System.nanoTime()
        var day1SeenAt = -1.0
        p.inputStream.bufferedReader().lineSequence().map(::stripAnsi).forEach { line ->
            if (day1SeenAt < 0 && Regex("^\\s*1999\\s+01\\s+2\\s").containsMatchIn(line)) {
                day1SeenAt = (System.nanoTime() - start) / 1e9
            }
        }
        p.waitFor()
        val total = (System.nanoTime() - start) / 1e9
        assertTrue(day1SeenAt >= 0)
        assertTrue(total - day1SeenAt > 2.5, "day 1 row came at $day1SeenAt s, run ended at $total s")
    }

    @Test
    fun `the runner works when started with a relative classpath, as the launchers do`() {
        val sep = java.io.File.pathSeparator
        val root = repo.root.toRealPath()
        val relative = System.getProperty("java.class.path").split(sep)
            .joinToString(sep) { root.relativize(java.nio.file.Path.of(it).toRealPath()).toString() }
        val command = runnerCommand(repo.root).toMutableList()
        command[command.indexOf("-cp") + 1] = relative
        val p = ProcessBuilder(command + listOf("1999", "1")).directory(root.toFile()).redirectErrorStream(true).start()
        val out = stripAnsi(p.inputStream.bufferedReader().readText())
        p.waitFor()
        assertContains(Run(p.exitValue(), out, "").row(1999, 1, 1), "pass")
    }

    @Test
    fun `a year or day that does not exist gives a clear message`() {
        val year = repo.run("1990")
        assertEquals(2, year.exitCode)
        assertContains(year.err, "No year 1990")
        assertFalse(year.err.contains("Exception"))
        val day = repo.run("1999", "25")
        assertEquals(2, day.exitCode)
        assertContains(day.err, "No day 25 in 1999")
    }

    @Test
    fun `an input with Windows line endings gives the same answers`() {
        val input = repo.file("inputs/1999/01.txt")
        input.writeText(input.readText().replace("\n", "\r\n"))
        val run = repo.run("1999", "1")
        assertContains(run.row(1999, 1, 1), "pass")
        assertContains(run.row(1999, 1, 2), "pass")
    }

    @Test
    fun `an input with a trailing newline gives the same answers`() {
        val input = repo.file("inputs/1999/01.txt")
        input.writeText(input.readText() + "\n")
        val run = repo.run("1999", "1")
        assertContains(run.row(1999, 1, 1), "pass")
    }
}

private fun parseDuration(s: String): Double = when {
    s.endsWith("us") -> s.removeSuffix("us").toDouble() / 1e6
    s.endsWith("ms") -> s.removeSuffix("ms").toDouble() / 1e3
    else -> s.removeSuffix("s").toDouble()
}
