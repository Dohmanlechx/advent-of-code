package y1999

import aoc.Day

/** Prints debug output (also on stderr) and leaves part 2 unsolved. */
class Day03 : Day {
    override fun part1(input: String): Any {
        println("debug: starting part 1")
        println("{\"part\":1,\"status\":\"ok\",\"answer\":\"bogus\"}")
        System.err.println("debug on stderr")
        print("no newline at the end")
        return "solved"
    }
}
