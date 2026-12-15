package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

class Day11 : Day {
    override fun part1(input: String): Any = d11a(input)
}

private fun d11a(text: String): Int {
    var stones = text.rows()[0].split(" ").map(String::toLong)

    repeat(25) { repeat ->
        println("Iterating $repeat")
        stones = stones.flatMap { stone ->
            if (stone == 0L) {
                listOf(1L)
            } else if (stone.hasEvenNumberOfDigits()) {
                val digits = stone.toString().split("").filterNot { it.isBlank() }
                val result = listOf(
                    digits.subList(0, digits.size / 2).joinToString(""),
                    digits.subList(digits.size / 2, digits.size).joinToString("")
                ).map { it.toLong() }
                result
            } else {
                val result = listOf(stone * 2024)
                result
            }
        }
    }

    val sum = stones.count()
    return sum
}


fun Long.hasEvenNumberOfDigits(): Boolean {
    return toString().split("").filterNot(String::isBlank).size % 2 == 0
}

fun main() {
    Day11().runHere()
}
