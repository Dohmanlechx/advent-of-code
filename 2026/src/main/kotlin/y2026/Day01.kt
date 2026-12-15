package y2026

import aoc.Day
import aoc.runHere

class Day01 : Day {
    override fun part1(input: String): Any = solve(input, Part.ONE)

    override fun part2(input: String): Any = solve(input, Part.TWO)
}

private fun solve(input: String, part: Part): Any {
    val occurrences = mutableMapOf<Int, Int>()

    for (id in input.split("\n").map(String::toInt)) {
        occurrences.putIfAbsent(id, 1)
        occurrences[id] = occurrences.getValue(id) + 1
    }

    return occurrences.entries
        .sortedBy { (_, value) -> value }
        .let {
            when (part) {
                Part.ONE -> it.takeLast(3)
                Part.TWO -> it.take(3)
            }
        }
        .fold(1) { acc, i -> acc * i.key }
}

fun main() {
    Day01().runHere()
}
