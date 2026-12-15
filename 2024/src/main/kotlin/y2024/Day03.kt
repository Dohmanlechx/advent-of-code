package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

const val DO = "do()"
const val DONT = "don't()"

class Day03 : Day {
    override fun part1(input: String): Any = d03a(input)
    override fun part2(input: String): Any = d03b(input)
}

private fun d03a(text: String): Int {
    val sum = text.rows(null)[0].mul()
    return sum
}

private fun d03b(text: String): Int {
    var line = text.rows(null)[0]
    var enabled = ""

    while (line.contains(DONT)) {
        enabled += line.substringBefore(DONT)
        line = line
            .substringAfter(DONT)
            .substringAfter(DO, missingDelimiterValue = "")
    }

    val sum = enabled.mul()
    return sum
}

private fun String.mul(): Int =
    let { Regex("""mul\(\d+,\d+\)""").findAll(it).map(MatchResult::value) }
        .sumOf {
            val (a, b) = it.substringAfter("(").substringBefore(")").split(",").map(String::toInt)
            a * b
        }

fun main() {
    Day03().runHere()
}
