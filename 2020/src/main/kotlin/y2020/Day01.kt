package y2020

import aoc.Day
import aoc.runHere
import aoc.rows

class Day01 : Day {
    override fun part1(input: String): Any? = Day01ReportRepair(input).solveFirstPart()
    override fun part2(input: String): Any? = Day01ReportRepair(input).solveSecondPart()
}

private class Day01ReportRepair(private val text: String) {
    fun solveFirstPart(): Int {
        val numbers: List<Int> = text.rows(collapse = false).map(String::toInt)

        numbers.forEachIndexed { i, n1 ->
            val numbersWithoutCurrent = numbers.toMutableList().apply { removeAt(i) }

            numbersWithoutCurrent.forEach { n2 ->
                if (n1 + n2 == 2020) {
                    return n1 * n2
                }
            }
        }

        return -1
    }

    fun solveSecondPart(): Int {
        val numbers: List<Int> = text.rows(collapse = false).map(String::toInt)

        numbers.forEachIndexed { i, _ ->
            numbers.forEachIndexed { j, _ ->
                numbers.forEachIndexed { k, _ ->
                    if (numbers[i] + numbers[j] + numbers[k] == 2020) {
                        return numbers[i] * numbers[j] * numbers[k]
                    }
                }
            }
        }

        return -1
    }
}

fun main() {
    Day01().runHere()
}
