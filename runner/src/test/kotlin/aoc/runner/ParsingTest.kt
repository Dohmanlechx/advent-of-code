package aoc.runner

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AnswersFileTest {
    @Test
    fun `parses one line per part and skips blanks and comments`() {
        val answers = AnswersFile.parse("# comment\n\n01.1 = 1195\n01.2 = 6770\n10.2 = a = b\n", "answers/2025.txt")
        assertEquals("1195", answers[PartKey(1, 1)])
        assertEquals("6770", answers[PartKey(1, 2)])
        assertEquals("a = b", answers[PartKey(10, 2)])
        assertNull(answers[PartKey(2, 1)])
    }

    @Test
    fun `unescapes newlines and backslashes`() {
        val answers = AnswersFile.parse("""10.2 = #.\n.#\\x""", "a.txt")
        assertEquals("#.\n.#\\x", answers[PartKey(10, 2)])
    }

    @Test
    fun `keeps trailing spaces of an answer such as the last row of a drawing`() {
        val answer = "* \n *  "
        val line = AnswersFile.formatLine(PartKey(14, 2), answer)
        assertEquals(answer, AnswersFile.parse("$line\n", "a.txt")[PartKey(14, 2)])
    }

    @Test
    fun `formats a line that parses back to the same answer`() {
        val answer = "#..#\n\\ok"
        val line = AnswersFile.formatLine(PartKey(6, 2), answer)
        assertEquals("""06.2 = #..#\n\\ok""", line)
        assertEquals(answer, AnswersFile.parse(line, "a.txt")[PartKey(6, 2)])
    }

    @Test
    fun `reports the line number of a malformed line`() {
        val e = assertFailsWith<AnswersFile.Malformed> { AnswersFile.parse("01.1 = 1\nnope\n", "answers/2025.txt") }
        assertEquals("answers/2025.txt line 2: expected 'DD.P = answer', got 'nope'", e.message)
    }

    @Test
    fun `rejects a duplicate part`() {
        val e = assertFailsWith<AnswersFile.Malformed> { AnswersFile.parse("01.1 = 1\n01.1 = 2\n", "a.txt") }
        assertEquals("a.txt line 2: 01.1 is listed twice", e.message)
    }
}

class ResultLineTest {
    @Test
    fun `parses an ok result`() {
        assertEquals(
            PartResult.Ok(1, "1195", 183200),
            ResultLine.parse("""AOC-RESULT {"part":1,"status":"ok","answer":"1195","nanos":183200}"""),
        )
    }

    @Test
    fun `parses not implemented and error results`() {
        assertEquals(PartResult.NotImplemented(2), ResultLine.parse("""AOC-RESULT {"part":2,"status":"not_implemented"}"""))
        assertEquals(
            PartResult.Error(2, "IndexOutOfBounds \"x\""),
            ResultLine.parse("""AOC-RESULT {"part":2,"status":"error","message":"IndexOutOfBounds \"x\""}"""),
        )
    }

    @Test
    fun `decodes escapes in answers`() {
        val r = ResultLine.parse("""AOC-RESULT {"part":2,"status":"ok","answer":"#.\n.#\\\t\u00e9","nanos":5}""")
        assertEquals(PartResult.Ok(2, "#.\n.#\\\t\u00e9", 5), r)
    }

    @Test
    fun `ignores lines without the prefix or with broken json`() {
        assertNull(ResultLine.parse("""{"part":1,"status":"ok","answer":"1","nanos":1}"""))
        assertNull(ResultLine.parse("AOC-RESULT {not json"))
        assertNull(ResultLine.parse("AOC-RESULT {\"part\":1}"))
    }

    @Test
    fun `round-trips through the encoder the Kotlin harness uses`() {
        val answer = "line1\nline2 \"quoted\" \\ tab\t"
        val line = aoc.harness.resultLine(1, "ok", answer = answer, nanos = 42)
        assertEquals(PartResult.Ok(1, answer, 42), ResultLine.parse(line))
    }
}

class ProtocolEncodingTest {
    @Test
    fun `result lines are pure ASCII so any console code page decodes them the same`() {
        val line = aoc.harness.resultLine(2, "ok", answer = "\u2588\u2591\n\u00e9", nanos = 1)
        kotlin.test.assertTrue(line.all { it.code < 128 }, line)
        assertEquals(PartResult.Ok(2, "\u2588\u2591\n\u00e9", 1), ResultLine.parse(line))
    }
}

class TimeLimitTest {
    @Test
    fun `an explicit timeout always wins`() {
        assertEquals(5, effectiveTimeout(explicit = 5, declared = 600, default = 60))
    }

    @Test
    fun `without an explicit timeout a day may ask for more than the default, never less`() {
        assertEquals(600, effectiveTimeout(explicit = null, declared = 600, default = 60))
        assertEquals(60, effectiveTimeout(explicit = null, declared = 10, default = 60))
        assertEquals(60, effectiveTimeout(explicit = null, declared = null, default = 60))
    }
}

class OutputCollectorTest {
    /** Feeds stdout lines as the harness would; "R" stands for a protocol line. */
    private fun collect(vararg lines: String, max: Int = 100) = OutputCollector(max).apply {
        lines.forEach { if (it == "R") protocolLine() else line(it) }
    }.result()

    @Test
    fun `drops the blank line a harness writes before each protocol line`() {
        assertEquals(listOf("a", "b"), collect("", "R", "a", "", "R", "b", "", "R").lines)
    }

    @Test
    fun `keeps blank lines the solution printed itself`() {
        assertEquals(listOf("a", "", "b", ""), collect("a", "", "b", "", "", "R").lines)
    }

    @Test
    fun `counts lines beyond the cap instead of keeping them`() {
        val out = collect("1", "2", "", "3", max = 2)
        assertEquals(listOf("1", "2"), out.lines)
        assertEquals(2, out.omitted)
    }
}

class DurationFormatTest {
    @Test
    fun `picks a readable unit`() {
        assertEquals("850us", formatDuration(850_000))
        assertEquals("12.3ms", formatDuration(12_340_000))
        assertEquals("1.50s", formatDuration(1_500_000_000))
        assertEquals("0us", formatDuration(0))
    }
}
