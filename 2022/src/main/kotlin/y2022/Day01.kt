package y2022

import aoc.Day
import aoc.runHere
import aoc.rows

class Day01 : Day {
    override fun part1(input: String): Any = p1(input)
    override fun part2(input: String): Any = p2(input)
}

private fun p1(text: String): Any {
    val res = scoreboard(text).first()
    return res
}

private fun p2(text: String): Any {
    val res = scoreboard(text).take(3).sum()
    return res
}

private fun scoreboard(text: String): List<Int> =
    text.rows(collapse = false)
        .joinToString(" ")
        .split("  ")
        .map { it.split(" ").map(String::toInt).sum() }
        .sortedDescending()

fun main() {
    Day01().runHere()
}
