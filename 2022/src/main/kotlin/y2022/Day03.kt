package y2022

import aoc.Day
import aoc.runHere
import aoc.rows

class Day03 : Day {
    override fun part1(input: String): Any = load(input).let { p1() }
    override fun part2(input: String): Any = load(input).let { p2() }
}

private lateinit var rucksacks: List<String>

private fun load(text: String) {
    rucksacks = text.rows(collapse = false)
}

private val priorities =
    ('a'..'z').associateWith { it.code - 96 } + ('A'..'Z').associateWith { it.code - 38 }

private fun p1(): Any {
    val res =
        rucksacks.fold(0) { acc, rucksack ->
            val compartments = rucksack.chunked(rucksack.length / 2)
            val commonItem = compartments[0].find { it in compartments[1] }
            acc + (priorities[commonItem] ?: 0)
        }

    return res
}

private fun p2(): Any {
    var res = 0

    for (group in rucksacks.chunked(3)) {
        for (item in group[0]) {
            if (item in group[1] && item in group[2]) {
                res += priorities[item] ?: 0
                break
            }
        }
    }

    return res
}

fun main() {
    Day03().runHere()
}
