package y2020

import aoc.Day
import aoc.runHere
import aoc.rows

class Day10 : Day {
    override fun part1(input: String): Any? = Day10AdapterArray(input).solveFirstPart()
}

private class Day10AdapterArray(private val text: String) {
    private val adapters = text.rows(collapse = false).map(String::toInt).sorted()

    fun solveFirstPart(): Int {
        var oneStepDiffs = 1
        var threeStepsDiffs = 1

        for (i in adapters.indices) {
            if (i == adapters.size - 1) break

            when (adapters[i + 1] - adapters[i]) {
                1 -> oneStepDiffs++
                3 -> threeStepsDiffs++
            }
        }

        return oneStepDiffs * threeStepsDiffs
    }
}

fun main() {
    Day10().runHere()
}
