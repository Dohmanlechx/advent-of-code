package y2025

import aoc.Day
import aoc.runHere
import aoc.rows

class Day01 : Day {
    override fun part1(input: String) = solve(input, countZeroes = false)
    override fun part2(input: String) = solve(input, countZeroes = true)
}

private fun solve(input: String, countZeroes: Boolean): Int {
    val moves = input.rows()
    var dial = 50
    var password = 0

    for (move in moves) {
        val dir = move[0]
        val num = move.substring(1).toInt()

        repeat(num) {
            dial += (if (dir == 'L') -1 else 1)
            dial = dial.wrapped
            if (countZeroes && dial == 0) {
                password += 1
            }
        }
        if (!countZeroes && dial == 0) {
            password += 1
        }
    }

    return password
}


val Int.wrapped: Int
    get() {
        val range = 100
        var offset = this % range
        if (offset < 0) {
            offset += range
        }
        return offset
    }

fun main() {
    Day01().runHere()
}
