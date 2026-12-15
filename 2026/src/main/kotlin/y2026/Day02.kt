package y2026

import aoc.Day
import aoc.runHere

val colors = listOf('r', 'o', 'y', 'g', 'b', 'v')

class Day02 : Day {
    override fun part1(input: String): Any {
        return distance(input)
    }

    override fun part2(input: String): Any {
        val rearrangedProgram = buildString {
            repeat(input.count { it == 'r' }) { append('r') }
            for (c in colors.drop(1).reversed()) {
                repeat(input.count { it == c }) { append(c) }
            }
        }

        return distance(rearrangedProgram)
    }
}

private fun distance(program: String): Int {
    val size = colors.size
    val waypoints = buildMap { repeat(program.length) { put(it, colors[it % size]) } }
    var traveled = 0

    for (instruction in program) {
        for (i in 1..size) {
            if (waypoints.getValue((traveled % size) + i) == instruction) {
                traveled += i
                break
            }
        }
    }

    return traveled
}

fun main() {
    Day02().runHere()
}
