package aoc.runner

import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExamplesTest {
    private val repo = FixtureRepo()

    @Test
    fun `the example flag runs example 1 and compares nothing`() {
        val run = repo.run("1999", "1", "--example")
        assertContains(run.row(1999, 1, 1), " 6 ")
        assertContains(run.row(1999, 1, 1), "example")
        assertFalse(run.out.contains("FAIL ("))
        assertEquals(0, run.exitCode)
    }

    @Test
    fun `the example flag takes the number of the example`() {
        val run = repo.run("1999", "1", "--example", "2")
        assertContains(run.row(1999, 1, 1), " 30 ")
        assertContains(run.row(1999, 1, 2), " 200 ")
    }

    @Test
    fun `a missing example file gives a clear message`() {
        val run = repo.run("1999", "1", "--example", "3")
        assertEquals(2, run.exitCode)
        assertContains(run.err, "01-3.txt")
        assertFalse(run.err.contains("Exception"))
    }
}

class AnswersTest {
    private val repo = FixtureRepo()

    @Test
    fun `accepting saves new answers and leaves existing expected answers untouched`() {
        val run = repo.run("1999", "2", "--accept")
        assertContains(run.out, "02.2 = brand new")
        val file = repo.file("answers/1999.txt").readText()
        assertContains(file, "02.1 = 42")
        assertFalse(file.contains("02.1 = 41"))
        assertContains(file, "02.2 = brand new")
        assertContains(repo.run("1999", "2").row(1999, 2, 2), "pass")
    }

    @Test
    fun `accepting works on a year run`() {
        repo.run("1999", "--accept", "--timeout", "2")
        assertContains(repo.file("answers/1999.txt").readText(), "02.2 = brand new")
    }

    @Test
    fun `accepting is refused for a run of everything or without a target`() {
        val before = repo.file("answers/1999.txt").readText()
        val all = repo.run("--all", "--accept")
        assertEquals(2, all.exitCode)
        assertContains(all.err, "--accept")
        assertEquals(2, repo.run("--accept").exitCode)
        assertEquals(before, repo.file("answers/1999.txt").readText())
    }

    @Test
    fun `a drawn answer round-trips through accepting and then passes`() {
        val answers = repo.file("answers/1999.txt")
        answers.writeText(answers.readText().lines().filterNot { it.startsWith("06.2") }.joinToString("\n"))
        assertContains(repo.run("1999", "6").row(1999, 6, 2), "new")
        repo.run("1999", "6", "--accept")
        assertTrue(answers.readText().lines().contains("06.2 = #..#\\n####\\n#..#"), answers.readText())
        assertContains(repo.run("1999", "6").row(1999, 6, 2), "pass")
    }

    @Test
    fun `an answers file with a malformed line reports which line is wrong`() {
        val answers = repo.file("answers/1999.txt")
        answers.writeText("01.1 = 10\n01.2 = 24\nthis is not an answer\n")
        val run = repo.run("1999", "1")
        assertEquals(2, run.exitCode)
        assertContains(run.err, "answers/1999.txt line 3")
    }
}

class InteractiveTest {
    private val repo = FixtureRepo()

    @Test
    fun `no arguments shows a menu to pick a year then a day, and the menu comes back until quit`() {
        // pick 1999 (2nd year), day 01, back to menu, quit
        val run = repo.run(stdin = "2\n1\n\nq\n")
        assertContains(run.out, "1999")
        assertContains(run.row(1999, 1, 1), "pass")
        assertTrue(run.out.split("Pick a year").size >= 3, "year menu shown twice:\n${run.out}")
        assertEquals(0, run.exitCode, run.out + run.err)
    }

    @Test
    fun `the results screen can accept new answers`() {
        // 1999, day 02 (has a new part 2), accept, quit
        val run = repo.run(stdin = "2\n2\na\nq\n")
        assertContains(run.out, "Accepted answers/1999.txt: 02.2 = brand new")
        assertContains(repo.file("answers/1999.txt").readText(), "02.2 = brand new")
        assertContains(repo.file("answers/1999.txt").readText(), "02.1 = 42")
    }

    @Test
    fun `the menu offers all days of a year`() {
        assumeDart()
        val run = repo.run(stdin = "1\n0\n\nq\n")
        assertContains(run.row(1998, 1, 1), "pass")
    }
}

class ScaffoldTest {
    private val repo = FixtureRepo()
    private val aoc = FakeAoc()

    @AfterTest
    fun stop() = aoc.stop()

    @Test
    fun `scaffolding a day creates an unsolved stub, an empty example and fetches the input`() {
        val run = repo.run("new", "1999", "10", env = mapOf("AOC_BASE_URL" to aoc.url, "AOC_SESSION" to "t"))
        assertEquals(0, run.exitCode, run.out + run.err)
        val stub = repo.file("1999/src/main/kotlin/y1999/Day10.kt").readText()
        assertContains(stub, "package y1999")
        assertContains(stub, "class Day10 : Day")
        assertContains(stub, "override fun part1(input: String): Any = NotImplemented")
        assertFalse(stub.contains("Any?"), stub)
        assertContains(stub, "fun main() {\n    Day10().runHere()\n}")
        assertEquals(2, Regex("NotImplemented").findAll(stub).count() - 1, stub) // import + two parts
        assertEquals("", repo.file("examples/1999/10.txt").readText())
        assertEquals("1\n2\n3\n4\n", repo.file("inputs/1999/10.txt").readText())
        assertEquals(listOf("/1999/day/10/input"), aoc.requests.map { it.path })
    }

    @Test
    fun `scaffolding a day in a new year also creates the year and an empty answers file`() {
        val run = repo.run("new", "2001", "1")
        assertEquals(0, run.exitCode, run.out + run.err)
        assertTrue(repo.file("2001/src/main/kotlin/y2001/Day01.kt").exists())
        assertEquals("", repo.file("answers/2001.txt").readText())
        assertTrue(repo.file("examples/2001/01.txt").exists())
    }

    @Test
    fun `scaffolding never overwrites an existing day`() {
        val day = repo.file("1999/src/main/kotlin/y1999/Day01.kt")
        val before = day.readText()
        val run = repo.run("new", "1999", "1")
        assertEquals(2, run.exitCode)
        assertContains(run.err, "already exists")
        assertEquals(before, day.readText())
    }

    @Test
    fun `a day file added by hand is picked up automatically`() {
        val dir = repo.file("1999/src/main/kotlin/y1999").also { it.createDirectories() }
        dir.resolve("Day09.kt").writeText("package y1999\n")
        repo.file("inputs/1999/09.txt").writeText("x")
        val run = repo.run("1999", "9")
        assertTrue(run.hasRow(1999, 9, 1), run.out + run.err)
    }
}
