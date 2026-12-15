package y2022

import aoc.Day
import aoc.runHere
import aoc.rows

class Day04 : Day {
    override fun part1(input: String): Any = load(input).let { p1() }
    override fun part2(input: String): Any = load(input).let { p2() }
}

private lateinit var pairs: List<Pair<IntRange, IntRange>>

private fun load(text: String) {
    pairs = text.rows(collapse = false).toPairList()
}

private fun p1(): Any {
    val res = pairs.count { pair ->
        pair.first.all { it in pair.second } || pair.second.all { it in pair.first }
    }

    return res
}

private fun p2(): Any {
    val res = pairs.count { pair ->
        pair.first.any { it in pair.second } || pair.second.any { it in pair.first }
    }

    return res
}

private fun List<String>.toPairList(): List<Pair<IntRange, IntRange>> =
    map {
        val a1 = it.substringBefore(',').substringBefore('-').toInt()
        val a2 = it.substringBefore(',').substringAfter('-').toInt()
        val b1 = it.substringAfter(',').substringBefore('-').toInt()
        val b2 = it.substringAfter(',').substringAfter('-').toInt()
        Pair(a1..a2, b1..b2)
    }

fun main() {
    Day04().runHere()
}
