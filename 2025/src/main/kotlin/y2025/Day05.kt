package y2025

import aoc.Day
import aoc.runHere
import aoc.rows

class Day05 : Day {
    override fun part1(input: String): Any? = solveP1(input)
    override fun part2(input: String): Any? = solveP2(input)
}

private fun solveP1(text: String): Int {
    val input = text.rows("\n\n")
    val pairs = input[0].toPairs()
    val ids = input[1].split("\n").map(String::toLong)
    return ids.count { id -> pairs.any { id >= it.first && id <= it.second } }
}

private fun solveP2(text: String): Long {
    val input = text.rows("\n\n")
    val pairs = input[0].toPairs().sortedBy { it.first }
    var res = 0L
    var checked = 0L

    for (pair in pairs) {
        if (pair.second > checked) {
            res += pair.second - maxOf(pair.first, checked + 1) + 1
            checked = pair.second
        }
    }

    return res
}

private fun String.toPairs() =
    split("\n").map { Pair(it.substringBefore("-").toLong(), it.substringAfter("-").toLong()) }

fun main() {
    Day05().runHere()
}
