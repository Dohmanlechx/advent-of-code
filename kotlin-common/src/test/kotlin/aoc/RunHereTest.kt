package aoc

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RunHereTest {
    private val root = Files.createTempDirectory("aoc-root").also { r ->
        r.resolve("settings.gradle.kts").writeText("")
        r.resolve("inputs/1999").createDirectories().resolve("01.txt").writeText("1\r\n2\r\n3\n")
        r.resolve("examples/1999").createDirectories().resolve("01-2.txt").writeText("10\n20")
    }

    private fun capture(block: () -> Unit): String {
        val out = ByteArrayOutputStream()
        val old = System.out
        System.setOut(PrintStream(out, true))
        try {
            block()
        } finally {
            System.setOut(old)
        }
        return out.toString()
    }

    @Test
    fun `runs both parts in this process on the day's input`() {
        val out = capture { y1999.Day01().runHere(start = root.resolve("1999")) }
        assertContains(out, "1999 day 01 part 1: 6")
        assertContains(out, "1999 day 01 part 2: 3")
    }

    @Test
    fun `can run on a numbered example`() {
        val out = capture { y1999.Day01().runHere(example = 2, start = root) }
        assertContains(out, "1999 day 01 part 1: 30")
    }

    @Test
    fun `a missing input says how to get it`() {
        root.resolve("inputs/1999/01.txt").toFile().delete()
        val e = assertFailsWith<IllegalStateException> { y1999.Day01().runHere(start = root) }
        assertContains(e.message!!, "./aoc 1999 1")
    }

    @Test
    fun `finds the repo root from a folder inside it`() {
        assertEquals(root.toRealPath(), findRepoRoot(root.resolve("1999").createDirectories()).toRealPath())
    }
}
