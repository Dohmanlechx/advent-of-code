package y1999

import aoc.Day
import kotlin.system.exitProcess

/** Kills its own process before reporting anything. */
class Day07 : Day {
    override fun part1(input: String): Any {
        System.err.println("fatal: the reactor melted")
        exitProcess(3)
    }
}
