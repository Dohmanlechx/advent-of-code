package y2025

import aoc.Day
import aoc.runHere
import aoc.rows

data class Battery(
    val value: Int,
    val index: Int
)

class Day03 : Day {
    override fun part1(input: String): Any? = solve(input, 2)
    override fun part2(input: String): Any? = solve(input, 12)
}

private fun solve(text: String, count: Int): Long {
    return text.rows()
        .fold(0L) { acc, bank ->
            val batteries = bank.toBatteries().withIndex().map { Battery(it.value, it.index) }
            var joltage = ""
            var desiredValue = 9
            var batteriesToDrop = 0

            while (joltage.count() < count) {
                val batteriesToCheck =
                    batteries
                        .drop(batteriesToDrop)
                        .dropLast(count - 1 - joltage.count())

                for (battery in batteriesToCheck) {
                    if (desiredValue == battery.value) {
                        joltage += battery.value.toString()
                        batteriesToDrop = battery.index + 1
                        desiredValue = 10
                        break
                    }
                }

                desiredValue--
            }

            acc + joltage.toLong()
        }
}

private fun String.toBatteries(): List<Int> =
    split("").filter(String::isNotEmpty).map(String::toInt)

fun main() {
    Day03().runHere()
}
