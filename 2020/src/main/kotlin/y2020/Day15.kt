package y2020

import aoc.Day
import aoc.runHere
import aoc.rows

class Day15 : Day {
    override fun part1(input: String): Any? = Day15RambunctiousRecitation(input).solve(2020)
    override fun part2(input: String): Any? = Day15RambunctiousRecitation(input).solve(30_000_000)
}

private class Day15RambunctiousRecitation(private val text: String) {
    fun solve(untilTurn: Int): Int {
        val startingNumbers: List<Int> =
            text.rows(collapse = false)[0].split(",").map(String::toInt)

        val memory: HashMap<Int, Int> =
            HashMap<Int, Int>().also { startingNumbers.forEachIndexed { index, i -> it[i] = index + 1 } }

        var lastNumber = startingNumbers.last()

        for (turn in (startingNumbers.size + 1)..untilTurn) {
            val maybeIndexOfLastTurnSpoken = memory[lastNumber] ?: -1
            memory[lastNumber] = turn - 1
            lastNumber = if (maybeIndexOfLastTurnSpoken == -1) 0 else turn - maybeIndexOfLastTurnSpoken - 1
        }

        return lastNumber
    }
}

fun main() {
    Day15().runHere()
}
