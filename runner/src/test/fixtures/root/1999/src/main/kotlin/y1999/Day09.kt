package y1999

import aoc.Day

/** Prints far more debug output than the runner shows. */
class Day09 : Day {
    override fun part1(input: String): Any {
        for (i in 1..250) println("line $i")
        return "chatty"
    }
}
