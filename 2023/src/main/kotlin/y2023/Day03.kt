package y2023

import aoc.Day
import aoc.runHere
import aoc.rows
import kotlin.math.absoluteValue

class Day03 : Day {
    override fun part1(input: String): Any = d3a(adjacentToSymbols(input))
    override fun part2(input: String): Any = d3b(adjacentToSymbols(input))
}

private fun adjacentToSymbols(text: String): List<Number> {
    val lines = text.rows()
    val symbolCoordinates = mutableListOf<Point>()
    val numbers = lines.numbersAdjacentToSymbols { symbolCoordinates.add(it) }
    val adjacentToSymbols = numbers.filter { it.isAdjacent(symbolCoordinates) }

    return adjacentToSymbols
}

private fun d3a(adjacentToSymbols: List<Number>): Int {
    val sum = adjacentToSymbols.map(Number::value).sum()
    return sum
}

private fun d3b(adjacentToSymbols: List<Number>): Int {
    val numbersHavingSameGear =
        adjacentToSymbols.filter { number -> adjacentToSymbols.count { it.gear == number.gear } > 1 }
    val gears = numbersHavingSameGear.groupBy(Number::gear)

    var sum = 0
    for (v in gears.values) {
        val n = v.map { n -> n.value }
        sum += n.reduce { x, y -> x * y }
    }

    return sum
}

fun List<String>.numbersAdjacentToSymbols(onSymbolFound: (Point) -> Unit): List<Number> {
    val numbers = mutableListOf<Number>()

    forEachIndexed { y, line ->
        var numberStr = ""
        var number = Number()

        fun maybeAddNumber(x: Int) {
            if (numberStr.isNotBlank()) {
                numbers.add(number.copy(value = numberStr.toInt(), lastDigit = Point(x - 1, y)))
                numberStr = ""
                number = Number()
            }
        }

        line.forEachIndexed { x, sign ->
            if (sign.isDigit()) {
                numberStr += sign

                if (number.firstDigit == null) {
                    number = number.copy(firstDigit = Point(x, y))
                }
            } else {
                if (sign != '.') {
                    onSymbolFound(Point(x, y))
                }
                maybeAddNumber(x = x)
            }
        }
        maybeAddNumber(x = line.length - 1)
    }

    return numbers
}

data class Point(var x: Int = 0, var y: Int = 0)

data class Number(
    var value: Int = -1,
    var firstDigit: Point? = null,
    var lastDigit: Point? = null,
    var gear: Point? = null
) {
    fun isAdjacent(symbolCoordinate: List<Point>): Boolean {
        for (symbol in symbolCoordinate) {
            val adjacent =
                (symbol.x - firstDigit!!.x).absoluteValue <= 1 && (symbol.y - firstDigit!!.y).absoluteValue <= 1 ||
                        (symbol.x - lastDigit!!.x).absoluteValue <= 1 && (symbol.y - lastDigit!!.y).absoluteValue <= 1

            if (adjacent) {
                gear = symbol
                return true
            }

        }

        return false
    }
}

fun main() {
    Day03().runHere()
}
