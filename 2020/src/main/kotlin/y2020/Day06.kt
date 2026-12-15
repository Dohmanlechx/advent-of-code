package y2020

import aoc.Day
import aoc.runHere
import aoc.rows

class Day06 : Day {
    override fun part1(input: String): Any? = Day06CustomCustoms(input).solveFirstPart()
    override fun part2(input: String): Any? = Day06CustomCustoms(input).solveSecondPart()
}

private class Day06CustomCustoms(private val text: String) {
    fun solveFirstPart() =
        text.rows("\n\n", collapse = false)
            .map { it.toSet().filter(Char::isLetter).size }
            .sum()

    fun solveSecondPart() =
        text.rows("\n\n", collapse = false)
            .map { entry ->
                val amountPeople = entry.split("\n").size
                var count = 0
                for (char in entry.toSet()) {
                    if (entry.filter { it == char }.length == amountPeople) count++
                }
                count
            }
            .sum()

}

fun main() {
    Day06().runHere()
}
