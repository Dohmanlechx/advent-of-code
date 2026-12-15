package y2022

import aoc.Day
import aoc.runHere
import aoc.rows

class Day06 : Day {
    override fun part1(input: String): Any = load(input).let { p1() }
    override fun part2(input: String): Any = load(input).let { p2() }
}

private lateinit var data: String

private fun load(text: String) {
    data = text.rows(collapse = false).joinToString()
}

private fun p1(): Any {
    val res = data.marker(len = 4)
    return res
}

private fun p2(): Any {
    val res = data.marker(len = 14)
    return res
}

private fun String.marker(len: Int): Int {
    for (i in len - 1 until count()) {
        if (List(len) { this[i - it] }.distinct().count() == len) {
            return i + 1
        }
    }

    return -1
}

fun main() {
    Day06().runHere()
}
