package y2024

import aoc.Day
import aoc.runHere
import aoc.rows

class Day13 : Day {
    override fun part1(input: String): Any = d13a(input)
}

private fun d13a(text: String): Int {
    val tokens = text.rows("\n\n").fold(0) { acc, it ->
        acc + tokensNeededToWinP1(it.split("\n"))
    }
    return tokens
}


fun tokensNeededToWinP1(machine: List<String>): Int {
    val a = machine[0].parseButton()
    val b = machine[1].parseButton()
    val p = machine[2].parsePrize()
    var o = Vector2(0, 0)
    var aPress = 0
    var bPress = 0
    while (bPress <= 100 && p.x > o.x && p.y > o.y) {
        bPress++
        o = o.offset(b)
    }
    if (o == p) {
        return bPress * 1
    }
    while (aPress <= 100 && (p.x > o.x || p.y > o.y)) {
        aPress++
        o = o.offset(a)
        while (o.x > p.x || o.y > p.y) {
            bPress--
            o = o.offset(Vector2(-b.x, -b.y))
        }

    }
    if (o == p) {
        return (bPress * 1) + (aPress * 3)
    }
    return 0
}

private fun String.parseButton() = Vector2(
    substringAfter("X+").substringBefore(",").toInt(),
    substringAfter("Y+").substringBefore("\r").toInt()
)

private fun String.parsePrize() = Vector2(
    substringAfter("X=").substringBefore(",").toInt(),
    substringAfter("Y=").toInt()
)

fun main() {
    Day13().runHere()
}
