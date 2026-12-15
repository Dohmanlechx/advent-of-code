package y2025

import aoc.Day
import aoc.runHere
import aoc.rows

class Day02 : Day {
    override fun part1(input: String): Any? = solve(input, false)
    override fun part2(input: String): Any? = solve(input, true)
}

private fun solve(text: String, p2: Boolean): Long {
    val ranges = text.rows(",")
        .map { LongRange(it.substringBefore("-").toLong(), it.substringAfter("-").toLong()) }

    var res = 0L

    for (range in ranges) {
        for (number in range) {
            val numberAsString = number.toString()
            val numberLength = numberAsString.length

            for (i in 2..(if (p2) numberLength else 2)) {
                if ((numberLength / i.toDouble()) % 1 != 0.0) {
                    continue
                }

                val split = numberLength / i
                val ref = numberAsString.take(split)

                if (numberAsString.chunked(split).all { it == ref }) {
                    res += number
                    break
                }
            }
        }
    }

    return res
}

fun main() {
    Day02().runHere()
}
