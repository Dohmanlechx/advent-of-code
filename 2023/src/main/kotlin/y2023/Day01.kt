package y2023

import aoc.Day
import aoc.runHere
import aoc.rows

class Day01 : Day {
    override fun part1(input: String): Any = d1a(input)
    override fun part2(input: String): Any = d1b(input)
}

private fun d1a(text: String): Any {
    val lines = text.rows()
    var sum = 0

    lines.forEach { line ->
        val digits = line.filter(Char::isDigit)
        val number = digits.convertFirstLastToNumber()
        sum += number
    }

    return sum
}

private fun d1b(text: String): Any {
    val map = mapOf(
        "one" to "1",
        "two" to "2",
        "three" to "3",
        "four" to "4",
        "five" to "5",
        "six" to "6",
        "seven" to "7",
        "eight" to "8",
        "nine" to "9",
    )

    val lines = text.rows()
    var sum = 0

    lines.forEach { line ->
        var stringOfNumbers = ""

        for (i in line.indices) {
            val segment = line.substring(i)

            if (segment.first().isDigit()) {
                stringOfNumbers += segment.first()
            } else {
                for ((k, v) in map) {
                    if (segment.startsWith(k)) {
                        stringOfNumbers += v
                        break
                    }
                }
            }
        }

        val number = stringOfNumbers.convertFirstLastToNumber()
        sum += number
    }

    return sum
}

fun String.convertFirstLastToNumber() = "${first()}${last()}".toInt()

fun main() {
    Day01().runHere()
}
