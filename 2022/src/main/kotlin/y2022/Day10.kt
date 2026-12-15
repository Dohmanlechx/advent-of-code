package y2022

import aoc.Day
import aoc.runHere
import aoc.rows

class Day10 : Day {
    override fun part1(input: String): Any = load(input).let { p1p2().first }
    override fun part2(input: String): Any = load(input).let { p1p2().second }
}

private lateinit var input: List<String>

private fun load(text: String) {
    input = text.rows(collapse = false)
}

private fun p1p2(): Pair<Int, String> {
    var signalStrengths = 0
    var pixels = ""

    var register = 1
    var cycleCount = 0
    var spritePosition = 0..2

    fun updateSignalStrengths() {
        val sum = listOf(20, 60, 100, 140, 180, 220).find { it == cycleCount }?.let { it * register }
        signalStrengths += sum ?: 0
    }

    fun updatePixels() {
        pixels += if (pixels.length % 40 in spritePosition) "#" else " "
    }

    fun executeCycle() {
        cycleCount++
        updateSignalStrengths()
        updatePixels()
    }

    for (cycle in input) {
        executeCycle()

        if (cycle.startsWith("addx")) {
            executeCycle()
            register += cycle.substringAfter(" ").toInt()
            spritePosition = (register - 1)..(register + 1)
        }
    }

    // Part 1, and part 2: the letters drawn by the pixels
    return signalStrengths to pixels.chunked(40).joinToString("\n")

    // #### ###  #  # ###  #  # ####  ##  #  #
    // #    #  # #  # #  # #  #    # #  # #  #
    // ###  ###  #  # #  # ####   #  #    ####
    // #    #  # #  # ###  #  #  #   #    #  #
    // #    #  # #  # # #  #  # #    #  # #  #
    // #    ###   ##  #  # #  # ####  ##  #  #
}

fun main() {
    Day10().runHere()
}
