package y1999

import aoc.Day
import aoc.ints

/** Passes both parts: sum and product of the numbers. */
class Day01 : Day {
    override fun part1(input: String): Any = input.ints().sum()
    override fun part2(input: String): Any = input.ints().fold(1L) { acc, n -> acc * n }
}
