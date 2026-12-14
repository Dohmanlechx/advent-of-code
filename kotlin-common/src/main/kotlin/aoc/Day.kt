package aoc

/** One day of Advent of Code. Gets the whole input as text, returns the answer per part. */
interface Day {
    fun part1(input: String): Any?
    fun part2(input: String): Any? = NotImplemented
}

/** Returned by a part that is not solved yet; shown as "not implemented", never as an error. */
object NotImplemented
