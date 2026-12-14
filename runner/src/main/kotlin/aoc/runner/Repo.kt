package aoc.runner

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

enum class Language { KOTLIN, DART }

data class Year(val number: Int, val language: Language, val dir: Path, val days: List<Int>)

/** The repo on disk. Years and days are discovered from files; there is no registry to keep in sync. */
class Repo(val root: Path) {
    fun years(): List<Year> = root.listDirectoryEntries()
        .filter { it.isDirectory() && it.name.matches(Regex("\\d{4}")) }
        .map { dir ->
            val dart = dir.resolve("pubspec.yaml").exists()
            Year(dir.name.toInt(), if (dart) Language.DART else Language.KOTLIN, dir, if (dart) dartDays(dir) else kotlinDays(dir))
        }
        .filter { it.days.isNotEmpty() }
        .sortedBy { it.number }

    fun year(number: Int): Year? = years().firstOrNull { it.number == number }

    fun input(year: Int, day: Int): Path = root.resolve("inputs").resolve("$year").resolve(dd(day) + ".txt")

    fun example(year: Int, day: Int, n: Int): Path =
        root.resolve("examples").resolve("$year").resolve(dd(day) + (if (n == 1) "" else "-$n") + ".txt")

    fun answers(year: Int): Path = root.resolve("answers").resolve("$year.txt")

    fun answersName(year: Int) = "answers/$year.txt"

    private fun kotlinDays(dir: Path): List<Int> {
        val src = dir.resolve("src").resolve("main").resolve("kotlin")
        if (!src.exists()) return emptyList()
        return Files.walk(src).use { paths ->
            paths.map { DAY_KT.matchEntire(it.name)?.groupValues?.get(1)?.toInt() }.toList().filterNotNull().distinct().sorted()
        }
    }

    private fun dartDays(dir: Path): List<Int> {
        val lib = dir.resolve("lib")
        if (!lib.exists()) return emptyList()
        return lib.listDirectoryEntries().mapNotNull { DAY_DART.matchEntire(it.name)?.groupValues?.get(1)?.toInt() }.sorted()
    }

    companion object {
        private val DAY_KT = Regex("Day(\\d{2})\\.kt")
        private val DAY_DART = Regex("day_(\\d{2})\\.dart")
    }
}

fun dd(day: Int) = "%02d".format(day)
