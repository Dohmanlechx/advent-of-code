package y1999

import aoc.Day

/** Slow on purpose, and says so: it needs more time than a short --timeout gives. */
class Day08 : Day {
    override val timeoutSeconds = 10L

    override fun part1(input: String): Any {
        Thread.sleep(2500)
        return "slow"
    }
}
